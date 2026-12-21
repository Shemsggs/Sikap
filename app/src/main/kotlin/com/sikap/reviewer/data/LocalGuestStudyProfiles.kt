package com.sikap.reviewer.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sikap.reviewer.domain.ExamProfile
import com.sikap.reviewer.domain.GuestStudyProfiles
import com.sikap.reviewer.domain.StudyProfile
import com.sikap.reviewer.domain.parseStudyDate
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

private val examKey = stringPreferencesKey("guest_exam_profile")
private val versionKey = stringPreferencesKey("guest_exam_profile_version")
private val dateKey = stringPreferencesKey("guest_target_date")
private val minutesKey = intPreferencesKey("guest_daily_minutes")

class LocalGuestStudyProfiles @Inject constructor(
    @ApplicationContext context: Context,
) : GuestStudyProfiles {
    private val store = context.preferences
    override val profile = store.data.map { settings ->
        val exam = ExamProfile.fromKey(settings[examKey])
        val minutes = settings[minutesKey]
        if (settings[versionKey] == ExamProfile.VERSION_KEY && exam != null && minutes != null && minutes in 5..240) {
            StudyProfile(exam, settings[dateKey]?.let(::parseStudyDate), minutes)
        } else {
            null
        }
    }

    override suspend fun save(profile: StudyProfile) {
        store.edit { settings ->
            settings[examKey] = profile.exam.key
            settings[versionKey] = ExamProfile.VERSION_KEY
            settings[minutesKey] = profile.dailyMinutes
            val targetDate = profile.targetDate
            if (targetDate == null) settings.remove(dateKey)
            else settings[dateKey] = targetDate.toString()
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class GuestStudyModule {
    @Binds
    @Singleton
    abstract fun bindGuestStudyProfiles(implementation: LocalGuestStudyProfiles): GuestStudyProfiles
}
