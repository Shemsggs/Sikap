package com.sikap.reviewer.data

import com.sikap.reviewer.BuildConfig
import com.sikap.reviewer.domain.AccountFailure
import com.sikap.reviewer.domain.AccountFailure.Reason
import com.sikap.reviewer.domain.Accounts
import com.sikap.reviewer.domain.ExamProfile
import com.sikap.reviewer.domain.StudyAccount
import com.sikap.reviewer.domain.StudyProfile
import com.sikap.reviewer.domain.Tutor
import com.sikap.reviewer.domain.TutorRequest
import com.sikap.reviewer.domain.parseStudyDate
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private class Session(
    val access: String,
    val refresh: String,
    val email: String,
    val expiresAt: Long,
) {
    fun encode() = json("access" to access, "refresh" to refresh, "email" to email, "expiry" to expiresAt)

    companion object {
        fun stored(value: JSONObject) = Session(
            value.getString("access"), value.getString("refresh"), value.getString("email"), value.getLong("expiry"),
        )

        fun remote(value: JSONObject): Session = Session(
            value.getString("access_token"),
            value.getString("refresh_token"),
            value.getJSONObject("user").getString("email"),
            value.optLong("expires_at").takeIf { it > 0 } ?: (now() + value.getLong("expires_in")),
        )
    }
}

private class RecoverySession(val code: String, val session: Session, val retryUntil: Long)

private fun now() = System.currentTimeMillis() / 1000
private fun json(vararg pairs: Pair<String, Any?>) = JSONObject().apply {
    pairs.forEach { (name, value) -> put(name, value ?: JSONObject.NULL) }
}

internal fun supabaseOrigin(input: String): String? {
    val uri = runCatching { URI(input) }.getOrNull() ?: return null
    if (uri.host == null || uri.userInfo != null || uri.rawQuery != null || uri.rawFragment != null ||
        uri.rawPath !in listOf("", "/")) return null
    if (uri.scheme != "https") return null
    return input.trimEnd('/')
}

private const val tutorPath = "/functions/v1/ai-chat"

internal fun parseTutorReply(value: JSONObject): String {
    val reply = (value.opt("reply") as? String)?.trim()
    if (reply.isNullOrEmpty() || reply.length > TutorRequest.MAX_REPLY ||
        value.optJSONArray("citations")?.length() != 0) throw AccountFailure(Reason.Rejected)
    return reply
}

@Singleton
internal class SupabaseAccounts @Inject constructor(private val store: AccountSessionStore) : Accounts, Tutor {
    private val origin = supabaseOrigin(BuildConfig.SUPABASE_URL)
    private val key = BuildConfig.SUPABASE_PUBLISHABLE_KEY
    override val configured = origin != null && key.startsWith("sb_publishable_")
    private val client by lazy {
        HttpClient(Android) {
            followRedirects = false
            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
                connectTimeoutMillis = 8_000
                socketTimeoutMillis = 12_000
            }
        }
    }
    private var session: Session? = null
    private var recovery: RecoverySession? = null

    override suspend fun restore(): StudyAccount? {
        if (!configured) return null
        val saved = store.read(checkNotNull(origin)) ?: return null
        session = try {
            Session.stored(JSONObject(saved))
        } catch (_: JSONException) {
            store.clear()
            return null
        }
        return try {
            StudyAccount(activeSession().email)
        } catch (failure: AccountFailure) {
            if (failure.reason == Reason.Expired) null else throw failure
        }
    }

    override suspend fun signIn(email: String, password: String): StudyAccount {
        recovery = null
        return remember(authSession("/token?grant_type=password", json("email" to email, "password" to password)))
    }

    override suspend fun signUp(email: String, password: String): StudyAccount? {
        recovery = null
        val result = objectBody(call("/auth/v1/signup", json("email" to email, "password" to password)))
        return if (result.has("access_token")) remember(parseSession(result)) else null
    }

    override suspend fun confirm(email: String, code: String): StudyAccount {
        recovery = null
        return remember(verify(email, code, "email"))
    }

    override suspend fun resendConfirmation(email: String) {
        call("/auth/v1/resend", json("email" to email, "type" to "signup"))
    }

    override suspend fun sendRecovery(email: String) {
        recovery = null
        call("/auth/v1/recover", json("email" to email))
    }

    override suspend fun resetPassword(email: String, code: String, password: String) {
        val verified = recovery?.takeIf {
            it.code == code && it.session.email.equals(email, ignoreCase = true) && it.retryUntil > now()
        }?.session ?: verify(email, code, "recovery").also {
            recovery = RecoverySession(code, it, minOf(it.expiresAt, now() + 300))
        }
        call("/auth/v1/user", json("password" to password), verified.access, HttpMethod.Put)
        recovery = null
        revoke(verified)
    }

    override suspend fun ask(request: TutorRequest): String {
        val payload = json(
            "requestId" to request.requestId,
            "language" to request.language.code,
            "prompt" to request.prompt,
        )
        return parseTutorReply(objectBody(signedRequest(tutorPath, payload)))
    }

    override suspend fun loadProfile(): StudyProfile? {
        val response = signedRequest("/rest/v1/rpc/get_my_study_profile", json())
        try {
            val rows = JSONArray(response)
            if (rows.length() == 0) return null
            val row = rows.getJSONObject(0)
            val exam = ExamProfile.fromKey(row.getString("profile_key"))
            val target = if (row.isNull("target_date")) null else parseStudyDate(row.getString("target_date"))
            if (row.getString("version_key") != ExamProfile.VERSION_KEY || exam == null ||
                (!row.isNull("target_date") && target == null)) throw AccountFailure(Reason.Rejected)
            return StudyProfile(exam, target, row.getInt("daily_minutes"))
        } catch (_: JSONException) {
            throw AccountFailure(Reason.Rejected)
        } catch (_: IllegalArgumentException) {
            throw AccountFailure(Reason.Rejected)
        }
    }

    override suspend fun saveProfile(profile: StudyProfile) {
        signedRequest(
            "/rest/v1/rpc/save_my_study_profile",
            json(
                "p_profile_key" to profile.exam.key, "p_version_key" to ExamProfile.VERSION_KEY,
                "p_target_date" to profile.targetDate?.toString(), "p_daily_minutes" to profile.dailyMinutes,
            ),
        )
    }

    override suspend fun signOut(): Boolean {
        val previous = session
        store.clear()
        session = null
        recovery = null
        return previous == null || revoke(previous)
    }

    private suspend fun revoke(previous: Session): Boolean = try {
        call("/auth/v1/logout?scope=local", null, previous.access)
        true
    } catch (_: AccountFailure) {
        false
    }

    private suspend fun verify(email: String, code: String, type: String): Session =
        authSession("/verify", json("email" to email, "token" to code, "type" to type))

    private suspend fun remember(value: Session): StudyAccount {
        store.write(checkNotNull(origin), value.encode().toString())
        session = value
        return StudyAccount(value.email)
    }

    private suspend fun activeSession(forceRefresh: Boolean = false): Session {
        val current = session ?: throw AccountFailure(Reason.Expired)
        if (!forceRefresh && current.expiresAt > now() + 60) return current
        val refreshed = try {
            authSession("/token?grant_type=refresh_token", json("refresh_token" to current.refresh))
        } catch (failure: AccountFailure) {
            if (failure.reason in listOf(Reason.Expired, Reason.IncorrectCredentials, Reason.Rejected)) {
                store.clear()
                session = null
                throw AccountFailure(Reason.Expired)
            }
            throw failure
        }
        remember(refreshed)
        return refreshed
    }

    private suspend fun signedRequest(path: String, body: JSONObject): String {
        val current = activeSession()
        return try {
            call(path, body, current.access)
        } catch (failure: AccountFailure) {
            if (failure.reason != Reason.Expired) throw failure
            val refreshed = activeSession(forceRefresh = true)
            try {
                call(path, body, refreshed.access)
            } catch (retryFailure: AccountFailure) {
                if (retryFailure.reason == Reason.Expired) {
                    store.clear()
                    session = null
                }
                throw retryFailure
            }
        }
    }

    private suspend fun authSession(path: String, body: JSONObject): Session =
        parseSession(objectBody(call("/auth/v1$path", body)))

    private fun objectBody(raw: String): JSONObject = try {
        JSONObject(raw)
    } catch (_: JSONException) {
        throw AccountFailure(Reason.Rejected)
    }

    private fun parseSession(value: JSONObject): Session = try {
        Session.remote(value)
    } catch (_: JSONException) {
        throw AccountFailure(Reason.Rejected)
    }

    private suspend fun call(
        path: String, payload: JSONObject?, token: String? = null, verb: HttpMethod = HttpMethod.Post,
    ): String {
        if (!configured) throw AccountFailure(Reason.Unavailable)
        val (status, text) = try {
            val response = client.request("${checkNotNull(origin)}$path") {
                method = verb
                if (path == tutorPath) timeout {
                    requestTimeoutMillis = 65_000
                    socketTimeoutMillis = 60_000
                }
                header("apikey", key)
                if (token != null) header("Authorization", "Bearer $token")
                if (payload != null) {
                    contentType(ContentType.Application.Json)
                    setBody(payload.toString())
                }
            }
            response.status.value to response.bodyAsText()
        } catch (canceled: CancellationException) {
            throw canceled
        } catch (_: Exception) {
            throw AccountFailure(Reason.Unavailable)
        }
        if (status in 200..299) return text
        val code = runCatching { JSONObject(text).optString("error_code") }.getOrDefault("")
        throw AccountFailure(
            when {
                status in 500..599 -> Reason.Unavailable
                status == 429 -> Reason.RateLimited
                code == "weak_password" -> Reason.WeakPassword
                code == "email_not_confirmed" -> Reason.Unconfirmed
                code == "otp_expired" || (path.endsWith("/verify") && status in 400..499) -> Reason.InvalidCode
                code == "invalid_credentials" -> Reason.IncorrectCredentials
                status == 401 -> Reason.Expired
                else -> Reason.Rejected
            },
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AccountsModule {
    @Binds
    abstract fun accounts(implementation: SupabaseAccounts): Accounts

    @Binds
    abstract fun tutor(implementation: SupabaseAccounts): Tutor
}
