package com.sikap.reviewer.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sikap.reviewer.domain.FlashcardRating
import com.sikap.reviewer.domain.FlashcardSchedule
import com.sikap.reviewer.domain.SampleFlashcards
import com.sikap.reviewer.domain.SampleItem
import com.sikap.reviewer.domain.parseStudyDate
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.map

class LocalFlashcards @Inject constructor(@ApplicationContext context: Context) : SampleFlashcards {
    private val store = context.preferences

    override val schedule = store.data.map { preferences ->
        SampleItem.entries.mapNotNull { item -> preferences.scheduleFor(item)?.let { item to it } }.toMap()
    }

    override suspend fun review(item: SampleItem, rating: FlashcardRating, today: LocalDate) {
        store.edit { preferences ->
            val current = preferences.scheduleFor(item)
            if (current != null && current.due.isAfter(today)) return@edit
            val next = FlashcardSchedule.afterReview(current, rating, today)
            preferences[intervalKey(item)] = next.intervalDays
            preferences[dueKey(item)] = next.due.toString()
        }
    }

    private fun Preferences.scheduleFor(item: SampleItem): FlashcardSchedule? {
        val interval = get(intervalKey(item)) ?: return null
        val due = get(dueKey(item))?.let(::parseStudyDate) ?: return null
        return if (interval in 1..365) FlashcardSchedule(interval, due) else null
    }

    private fun intervalKey(item: SampleItem) = intPreferencesKey("card_interval_${item.key}")
    private fun dueKey(item: SampleItem) = stringPreferencesKey("card_due_${item.key}")
}

@Module
@InstallIn(SingletonComponent::class)
abstract class FlashcardModule {
    @Binds
    abstract fun bindFlashcards(implementation: LocalFlashcards): SampleFlashcards
}
