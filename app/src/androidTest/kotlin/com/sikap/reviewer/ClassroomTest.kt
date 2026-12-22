package com.sikap.reviewer

import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.sikap.reviewer.data.PracticeDatabase
import com.sikap.reviewer.data.RoomSamplePracticeHistory
import com.sikap.reviewer.domain.ClassroomCase
import com.sikap.reviewer.domain.ClassroomRound
import com.sikap.reviewer.domain.SampleAttempt
import com.sikap.reviewer.ui.SamplePracticeViewModel
import com.sikap.reviewer.ui.StudyPage
import com.sikap.reviewer.ui.questionCopy
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ClassroomTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun allCasesRenderInBothLanguages() {
        for (language in listOf("en", "fil")) {
            val config = Configuration(context.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(language))
            }
            val resources = context.createConfigurationContext(config).resources
            val copies = ClassroomCase.entries.map { resources.questionCopy(it) }
            assertEquals(20, copies.map { it.prompt }.distinct().size)
            copies.forEach {
                assertEquals(4, it.options.filter(String::isNotBlank).distinct().size)
                assertTrue(it.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun resumeCompleteReviewAndRepeatWithoutMixingRounds() {
        val database = Room.inMemoryDatabaseBuilder(context, PracticeDatabase::class.java).build()
        val history = RoomSamplePracticeHistory(database)
        val round = ClassroomRound.Assessment
        val res = context.resources
        fun click(text: String) {
            compose.waitUntil(15_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText(text).performScrollTo().performClick()
        }
        try {
            runBlocking {
                round.questions.take(9).forEach {
                    history.record(SampleAttempt(round.prefix + "run", it, it.correctOption, 1L))
                }
            }
            compose.setContent {
                val practice = viewModel { SamplePracticeViewModel(history, SavedStateHandle()) }
                StudyPage(practice, openFlashcards = {}, openGuide = {}, openTutor = {})
            }
            click(res.getString(R.string.cases_title))
            click(res.getString(R.string.cases_continue, 10))
            val last = round.questions.last()
            click(res.questionCopy(last).options[last.correctOption])
            click(res.getString(R.string.check_answer))
            click(res.getString(R.string.view_result))
            compose.onNodeWithText(res.getString(R.string.practice_result, 10, 10)).performScrollTo().assertIsDisplayed()
            click(res.getString(R.string.cases_review))
            compose.onNodeWithText(res.questionCopy(last).explanation).performScrollTo().assertIsDisplayed()
            click(res.getString(R.string.cases_hide))
            click(res.getString(R.string.study_again))
            compose.onNodeWithText(res.getString(R.string.question_position, 1, 10)).performScrollTo().assertIsDisplayed()
            runBlocking {
                assertTrue(history.roundProgress(round).first().complete)
                assertTrue(history.roundProgress(ClassroomRound.Inclusion).first().answers.isEmpty())
                assertEquals(10, history.summary.first().answered)
            }
        } finally {
            database.close()
        }
    }
}
