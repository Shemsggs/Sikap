package com.sikap.reviewer.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.PracticeTopic
import com.sikap.reviewer.domain.SampleItem

@Composable
internal fun ReviewGuide(onPractice: (PracticeTopic) -> Unit) {
    Text(stringResource(R.string.guide_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
    SourceLink(R.string.guide_tos, "https://www.prc.gov.ph/sites/default/files/2025-11%20published%20PROFESSIONAL%20TEACHERS.pdf")
    GuideHeading(R.string.guide_general)
    Lesson(PracticeTopic.Summary, onPractice, R.string.summary_title, R.string.summary_body, R.string.summary_link,
        "https://lrmds.deped.gov.ph/detail/22766")
    Lesson(PracticeTopic.History, onPractice, R.string.history_title, R.string.history_body, R.string.history_link,
        "https://philhistoricsites.nhcp.gov.ph/registry_database/dr-jose-rizal-1861-1896-2/")
    Lesson(PracticeTopic.Wind, onPractice, R.string.wind_title, R.string.wind_body, R.string.wind_link,
        "https://www.pagasa.dost.gov.ph/learning-tools/tropical-cyclone-wind-signal")
    Lesson(PracticeTopic.Fraction, onPractice, R.string.fraction_title, R.string.fraction_body, R.string.fraction_link,
        "https://lrmds.deped.gov.ph/detail/2168")
    GuideHeading(R.string.guide_professional)
    Lesson(PracticeTopic.Plan, onPractice, R.string.plan_title, R.string.plan_body, R.string.plan_link,
        "https://www.deped.gov.ph/wp-content/uploads/2016/06/DO_s2016_042.pdf")
    Lesson(PracticeTopic.Assess, onPractice, R.string.assess_title, R.string.assess_body, R.string.assess_link,
        "https://www.deped.gov.ph/wp-content/uploads/2015/04/DO_s2015_08.pdf")
    GuideHeading(R.string.guided_examples)
    Text(stringResource(R.string.guided_note))
    WorkedScenario(
        R.string.guided_audience_title, R.string.guided_audience_prompt,
        R.string.guided_audience_answer, R.string.guided_audience_reading,
        "https://owl.purdue.edu/owl/subject_specific_writing/professional_technical_writing/business_writing_for_administrative_and_clerical_staff/general_guidelines.html",
    )
    WorkedScenario(
        R.string.guided_inquiry_title, R.string.guided_inquiry_prompt,
        R.string.guided_inquiry_answer, R.string.guided_inquiry_reading,
        "https://www.deped.gov.ph/wp-content/uploads/2018/10/DO_s2017_016.pdf#page=23",
    )
    WorkedScenario(
        R.string.guided_matheval_title, R.string.guided_matheval_prompt,
        R.string.guided_matheval_answer, R.string.guided_matheval_reading,
        "https://www.deped.gov.ph/wp-content/uploads/2015/04/DO_s2015_08.pdf",
    )
    WorkedScenario(
        R.string.guided_paired_title, R.string.guided_paired_prompt,
        R.string.guided_paired_answer, R.string.guided_paired_reading,
        "https://openstax.org/books/introductory-statistics-2e/pages/10-4-matched-or-paired-samples",
    )
}

@Composable
private fun WorkedScenario(
    @StringRes title: Int,
    @StringRes prompt: Int,
    @StringRes explanation: Int,
    @StringRes reading: Int,
    url: String,
) {
    var revealed by rememberSaveable { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(prompt))
            TextButton(onClick = { revealed = !revealed }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(if (revealed) R.string.guided_hide else R.string.guided_show))
            }
            if (revealed) {
                Text(stringResource(explanation))
                SourceLink(reading, url)
            }
        }
    }
}

@Composable
private fun GuideHeading(@StringRes title: Int) {
    Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun Lesson(
    topic: PracticeTopic,
    onPractice: (PracticeTopic) -> Unit,
    @StringRes title: Int,
    @StringRes body: Int,
    @StringRes label: Int,
    url: String,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(body))
            SourceLink(label, url)
            val practiceLabel = stringResource(R.string.practice_topic, SampleItem.forTopic(topic).size)
            TextButton(onClick = { onPractice(topic) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(practiceLabel)
            }
        }
    }
}

@Composable
internal fun SourceLink(@StringRes label: Int, url: String) {
    val context = LocalContext.current
    var failed by rememberSaveable { mutableStateOf(false) }
    TextButton(
        onClick = {
            failed = try {
                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                false
            } catch (_: ActivityNotFoundException) {
                true
            } catch (_: SecurityException) {
                true
            }
        },
        modifier = Modifier.heightIn(min = 48.dp),
    ) { Text(stringResource(label)) }
    if (failed) Text(stringResource(R.string.guide_failed), color = MaterialTheme.colorScheme.error)
}
