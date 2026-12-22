package com.sikap.reviewer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeActionOpensStudy() {
        compose.onNodeWithText(compose.activity.getString(R.string.open_study)).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.sample_practice)).assertIsDisplayed()
    }

    @Test
    fun reviewGuideShowsBothSectionsAndReturnsToStudy() {
        val resources = compose.activity.resources
        compose.onNodeWithText(resources.getString(R.string.open_study)).performClick()
        compose.onNodeWithText(resources.getString(R.string.guide_title)).performScrollTo().performClick()
        listOf(
            R.string.guide_general, R.string.summary_link, R.string.history_link,
            R.string.wind_link, R.string.fraction_link, R.string.guide_professional,
            R.string.plan_link, R.string.assess_link,
        ).forEach {
            compose.onNodeWithText(resources.getString(it)).performScrollTo().assertIsDisplayed()
        }
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText(resources.getString(R.string.start_practice)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun workedScenariosRevealAndResetIndependently() {
        val res = compose.activity.resources
        compose.onNodeWithText(res.getString(R.string.open_study)).performClick()
        compose.onNodeWithText(res.getString(R.string.guide_title)).performScrollTo().performClick()
        val answers = listOf(
            R.string.guided_audience_answer, R.string.guided_inquiry_answer,
            R.string.guided_matheval_answer, R.string.guided_paired_answer,
        )
        answers.forEachIndexed { index, answer ->
            val explanation = compose.onNodeWithText(res.getString(answer))
            explanation.assertDoesNotExist()
            compose.onAllNodesWithText(res.getString(R.string.guided_show))[index].performScrollTo().performClick()
            explanation.performScrollTo().assertIsDisplayed()
            compose.onNodeWithText(res.getString(R.string.guided_hide)).performScrollTo().performClick()
            explanation.assertDoesNotExist()
        }
    }

    @Test
    fun lessonOffersOfflineExampleAndEditableTutorDraft() {
        val res = compose.activity.resources
        fun click(id: Int) = compose.onNodeWithText(res.getString(id)).performScrollTo().performClick()
        click(R.string.open_study)
        click(R.string.study_by_subject)
        click(R.string.subject_self)
        click(R.string.tutor_ask_topic)
        val topic = res.getStringArray(R.array.tos_10_1)
        click(R.string.tutor_sample)
        compose.onNodeWithText(topic[3]).performScrollTo().assertIsDisplayed()
        click(R.string.tutor_close)
        click(R.string.tutor_use)
        compose.onNodeWithText(res.getString(R.string.tutor_example, topic[0])).performScrollTo().assertIsDisplayed()
        click(R.string.tutor_fil)
        click(R.string.tutor_clear)
        compose.onNodeWithText(res.getString(R.string.tutor_send)).assertDoesNotExist()
        compose.onNodeWithText(res.getString(R.string.documents)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun discussionsSwitchTopicsAndHidePreviousAnswer() {
        val res = compose.activity.resources
        fun click(id: Int) = compose.onNodeWithText(res.getString(id)).performScrollTo().performClick()
        click(R.string.open_study)
        click(R.string.study_by_subject)
        click(R.string.subject_self)
        val first = res.getStringArray(R.array.tos_10_1)
        val second = res.getStringArray(R.array.tos_10_2)
        compose.onNodeWithText(first[1]).performScrollTo().assertIsDisplayed()
        click(R.string.tos_show)
        compose.onNodeWithText(first[3]).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.tos_topic, "10.2", second[0])).performScrollTo().performClick()
        compose.onNodeWithText(second[2]).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(first[3]).assertDoesNotExist()
        compose.onNodeWithText(second[3]).assertDoesNotExist()
    }

    @Test
    fun practiceBankShowsSourceAfterCheckingAnAnswer() {
        val res = compose.activity.resources
        fun click(id: Int) = compose.onNodeWithText(res.getString(id)).performScrollTo().performClick()
        click(R.string.open_study)
        click(R.string.study_by_subject)
        click(R.string.subject_english)
        compose.onNodeWithText(res.getString(R.string.lesson_clauses)).performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText(res.getString(R.string.study_lesson, 20), substring = true)[0].performScrollTo().performClick()
        compose.onNodeWithText(res.getString(R.string.question_position, 1, 20)).assertIsDisplayed()
        compose.onNodeWithText(res.getStringArray(R.array.choices_clauses)[0]).performScrollTo().performClick()
        click(R.string.check_answer)
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(res.getString(R.string.ref_purdue)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(res.getString(R.string.ref_purdue)).performScrollTo().assertIsDisplayed()
        click(R.string.next_question)
        compose.onNodeWithText(res.getString(R.string.question_position, 2, 20)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun wholeSubjectAndMistakeReview() {
        val res = compose.activity.resources
        fun click(id: Int) = compose.onNodeWithText(res.getString(id)).performScrollTo().performClick()
        click(R.string.open_study)
        click(R.string.study_by_subject)
        click(R.string.subject_math)
        compose.onNodeWithText(res.getString(R.string.study_whole, 100)).performScrollTo().performClick()
        compose.onNodeWithText(res.getString(R.string.question_position, 1, 100)).assertIsDisplayed()
        click(R.string.exit_practice)
        click(R.string.study_by_subject)
        click(R.string.back_to_study)
        click(R.string.start_practice)
        compose.onNodeWithText(res.getStringArray(R.array.options_fraction)[0]).performScrollTo().performClick()
        click(R.string.check_answer)
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(res.getString(R.string.rationale_fraction)).fetchSemanticsNodes().isNotEmpty()
        }
        click(R.string.exit_practice)
        click(R.string.study_review)
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(res.getString(R.string.rationale_fraction)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(res.getString(R.string.answer_incorrect)).performScrollTo().assertIsDisplayed()
        val prefix = res.getString(R.string.study_retry, 1).substringBefore("(")
        compose.onNodeWithText(prefix, substring = true).performScrollTo().performClick()
        compose.onNodeWithText(res.getString(R.string.question_fraction)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun historyLessonScoresOnlyItsTwoQuestions() {
        val res = compose.activity.resources
        fun click(id: Int) = compose.onNodeWithText(res.getString(id)).performScrollTo().performClick()
        fun answer(options: Int, index: Int, next: Int) {
            compose.onNodeWithText(res.getStringArray(options)[index]).performScrollTo().performClick()
            click(R.string.check_answer)
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText(res.getString(next)).fetchSemanticsNodes().isNotEmpty()
            }
            click(next)
        }
        click(R.string.open_study)
        click(R.string.guide_title)
        compose.onAllNodesWithText(res.getString(R.string.practice_topic, 2))[1].performScrollTo().performClick()
        compose.onNodeWithText(res.getString(R.string.question_position, 1, 2)).assertIsDisplayed()
        answer(R.array.options_departure, 1, R.string.next_question)
        answer(R.array.options_witness, 2, R.string.view_result)
        compose.onNodeWithText(res.getString(R.string.practice_result, 2, 2)).performScrollTo().assertIsDisplayed()
        click(R.string.study_again)
        compose.onNodeWithText(res.getString(R.string.question_position, 1, 2)).assertIsDisplayed()
        click(R.string.exit_practice)
        click(R.string.start_practice)
        compose.onNodeWithText(res.getString(R.string.question_position, 1, 12)).assertIsDisplayed()
    }

    @Test
    fun sampleAnswerShowsRationaleAndUpdatesLocalProgress() {
        val resources = compose.activity.resources
        compose.onNodeWithText(resources.getString(R.string.open_study)).performClick()
        compose.onNodeWithText(resources.getString(R.string.start_practice)).performScrollTo().performClick()
        compose.onNodeWithText(resources.getStringArray(R.array.options_fraction)[1]).performScrollTo().performClick()
        compose.onNodeWithText(resources.getString(R.string.check_answer)).performScrollTo().performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(resources.getString(R.string.rationale_fraction)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(resources.getString(R.string.rationale_fraction)).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(resources.getString(R.string.nav_progress)).performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText(resources.getString(R.string.sample_practice_history)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(resources.getString(R.string.sample_practice_history)).assertIsDisplayed()
    }
}
