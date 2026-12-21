package com.sikap.reviewer.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.sikap.reviewer.domain.AccountFailure
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AccountSessionStore(private val preferences: SharedPreferences) {
    @Inject constructor(@ApplicationContext context: Context) :
        this(context.getSharedPreferences("account_session", Context.MODE_PRIVATE))

    suspend fun read(origin: String): String? = withContext(Dispatchers.IO) {
        val value = preferences.getString("session", null) ?: return@withContext null
        try {
            val encoded = Base64.decode(value, Base64.NO_WRAP)
            require(encoded.size > 28)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, encoded.copyOfRange(0, 12)))
            cipher.updateAAD(origin.encodeToByteArray())
            cipher.doFinal(encoded, 12, encoded.size - 12).decodeToString()
        } catch (_: GeneralSecurityException) {
            remove()
            null
        } catch (_: IllegalArgumentException) {
            remove()
            null
        }
    }

    suspend fun write(origin: String, session: String) = withContext(Dispatchers.IO) {
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key())
            cipher.updateAAD(origin.encodeToByteArray())
            val data = cipher.iv + cipher.doFinal(session.encodeToByteArray())
            if (!preferences.edit().putString("session", Base64.encodeToString(data, Base64.NO_WRAP)).commit()) {
                throw AccountFailure(AccountFailure.Reason.Storage)
            }
        } catch (_: GeneralSecurityException) {
            throw AccountFailure(AccountFailure.Reason.Storage)
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) { remove() }

    private fun remove() {
        if (!preferences.edit().remove("session").commit()) throw AccountFailure(AccountFailure.Reason.Storage)
    }

    private fun key(): SecretKey {
        val alias = "com.sikap.reviewer.account.session"
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return keyStore.getKey(alias, null) as? SecretKey
            ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
                init(
                    KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build(),
                )
            }.generateKey()
    }
}
