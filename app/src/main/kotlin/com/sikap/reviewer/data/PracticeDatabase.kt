package com.sikap.reviewer.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.sikap.reviewer.domain.PracticeSummary
import com.sikap.reviewer.domain.ClassroomRound
import com.sikap.reviewer.domain.RoundProgress
import com.sikap.reviewer.domain.ReviewAnswer
import com.sikap.reviewer.domain.SampleItem
import com.sikap.reviewer.domain.SampleAttempt
import com.sikap.reviewer.domain.SamplePracticeHistory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "sample_attempts", primaryKeys = ["runId", "itemKey"])
data class SampleAttemptRow(
    val runId: String,
    val itemKey: String,
    val chosenOption: Int,
    val correct: Boolean,
    val answeredAtMillis: Long,
)

@Dao
interface SampleAttemptDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(attempt: SampleAttemptRow)

    @Query("SELECT chosenOption FROM sample_attempts WHERE runId = :runId AND itemKey = :itemKey")
    suspend fun chosenOption(runId: String, itemKey: String): Int

    @Transaction
    suspend fun record(attempt: SampleAttemptRow): Int {
        insert(attempt)
        return chosenOption(attempt.runId, attempt.itemKey)
    }

    @Query("SELECT COUNT(*) AS answered, COALESCE(SUM(correct), 0) AS correct FROM sample_attempts")
    fun summary(): Flow<PracticeSummary>

    // Insertion order also distinguishes submissions with the same device timestamp.
    @Query("""
        SELECT * FROM sample_attempts
        WHERE rowid IN (SELECT MAX(rowid) FROM sample_attempts GROUP BY itemKey)
        ORDER BY rowid DESC
    """)
    fun latestAnswers(): Flow<List<SampleAttemptRow>>

    @Query("""
        SELECT * FROM sample_attempts WHERE runId = (
            SELECT runId FROM sample_attempts WHERE runId GLOB :pattern ORDER BY rowid DESC LIMIT 1
        ) ORDER BY rowid
    """)
    fun latestRound(pattern: String): Flow<List<SampleAttemptRow>>
}

@Database(entities = [SampleAttemptRow::class], version = 1, exportSchema = true)
abstract class PracticeDatabase : RoomDatabase() {
    abstract fun sampleAttempts(): SampleAttemptDao
}

class RoomSamplePracticeHistory @Inject constructor(
    database: PracticeDatabase,
) : SamplePracticeHistory {
    private val attempts = database.sampleAttempts()
    override val summary = attempts.summary()
    override fun roundProgress(round: ClassroomRound) =
        attempts.latestRound(round.prefix + "*").map { rows ->
            val questions = round.questions
            if (rows.indices.any { rows[it].itemKey != questions.getOrNull(it)?.key || rows[it].chosenOption !in 0..3 }) {
                throw android.database.SQLException("Invalid saved round")
            }
            RoundProgress(round, rows.firstOrNull()?.runId, rows.map { it.chosenOption })
        }
    override val latestAnswers = attempts.latestAnswers().map { rows ->
        rows.mapNotNull { row ->
            val item = SampleItem.find(row.itemKey) ?: return@mapNotNull null
            if (row.chosenOption in 0..3) ReviewAnswer(item, row.chosenOption) else null
        }
    }

    override suspend fun record(attempt: SampleAttempt): Int =
        attempts.record(
            SampleAttemptRow(
                runId = attempt.runId,
                itemKey = attempt.item.key,
                chosenOption = attempt.option,
                correct = attempt.item.isCorrect(attempt.option),
                answeredAtMillis = attempt.answeredAtMillis,
            ),
        )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PracticeModule {
    @Binds
    abstract fun bindPracticeHistory(implementation: RoomSamplePracticeHistory): SamplePracticeHistory

    companion object {
        @Provides
        @Singleton
        fun providePracticeDatabase(@ApplicationContext context: Context): PracticeDatabase =
            Room.databaseBuilder(context, PracticeDatabase::class.java, "practice.db").build()
    }
}
