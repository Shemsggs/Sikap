package com.sikap.reviewer.ui

import androidx.annotation.ArrayRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.StudySubject

internal data class Discussion(val code: String, @ArrayRes val content: Int, val reading: String)

private object Background {
    const val WRITING = "https://owl.purdue.edu/owl/subject_specific_writing/professional_technical_writing/business_writing_for_administrative_and_clerical_staff/general_guidelines.html"
    const val MALOLOS = "https://memory.nhcp.gov.ph/wp-content/uploads/2023/07/History-of-Malolos-Bulacan-Some-notes.pdf#page=28"
    const val RIZAL = "https://philhistoricsites.nhcp.gov.ph/registry_database/jose-rizal-1861-1896-7/"
    const val TRANSLATION = "https://nlpdl.nlp.gov.ph/CC01/monographs/1994/NLP00VM052mcd/v4/v42.pdf#page=13"
    const val GOALS = "https://sdgs.un.org/goals"
    const val ART = "https://www.nga.gov/educational-resources/elements-art"
    const val WATER = "https://www.usgs.gov/water-science-school/science/surface-runoff-and-water-cycle"
    const val SOLAR = "https://www.energy.gov/cmei/systems/solar-photovoltaic-cell-basics"
    const val ALGEBRA = "https://openstax.org/books/elementary-algebra/pages/3-key-concepts"
    const val ETHICS = "https://openstax.org/books/introduction-philosophy/pages/9-4-virtue-ethics"
    const val FREUD = "https://openstax.org/books/psychology-2e/pages/11-2-freud-and-the-psychodynamic-perspective"
    const val ROGERS = "https://openstax.org/books/psychology-2e/pages/11-5-humanistic-approaches"
    const val PPST = "https://www.deped.gov.ph/wp-content/uploads/2017/08/DO_s2017_042-1.pdf"
    const val PLAN = "https://www.deped.gov.ph/wp-content/uploads/2016/06/DO_s2016_042.pdf"
    const val ASSESS = "https://www.deped.gov.ph/wp-content/uploads/2015/04/DO_s2015_08.pdf"
    const val RESEARCH = "https://www.deped.gov.ph/wp-content/uploads/2018/10/DO_s2017_016.pdf#page=23"
    const val IES = "https://ies.ed.gov/ncee/wwc/Docs/PracticeGuide/20072004.pdf"
}

internal fun StudySubject.discussions() = when (this) {
    StudySubject.English -> listOf(
        Discussion("1.1", R.array.tos_1_1, Background.WRITING),
        Discussion("1.2", R.array.tos_1_2, Background.WRITING),
    )
    StudySubject.Filipino -> listOf(
        Discussion("2.1", R.array.tos_2_1, Background.WRITING),
        Discussion("2.2", R.array.tos_2_2, Background.WRITING),
    )
    StudySubject.History -> listOf(
        Discussion("3.1", R.array.tos_3_1, Background.MALOLOS),
        Discussion("3.2", R.array.tos_3_2, Background.MALOLOS),
    )
    StudySubject.Rizal -> listOf(
        Discussion("4.1", R.array.tos_4_1, Background.RIZAL),
        Discussion("4.2", R.array.tos_4_2, Background.TRANSLATION),
    )
    StudySubject.World -> listOf(
        Discussion("5.1", R.array.tos_5_1, Background.GOALS),
        Discussion("5.2", R.array.tos_5_2, Background.GOALS),
    )
    StudySubject.Arts -> listOf(
        Discussion("6.1", R.array.tos_6_1, Background.ART),
        Discussion("6.2", R.array.tos_6_2, Background.ART),
    )
    StudySubject.Science -> listOf(
        Discussion("7.1", R.array.tos_7_1, Background.WATER),
        Discussion("7.2", R.array.tos_7_2, Background.SOLAR),
    )
    StudySubject.Math -> listOf(
        Discussion("8.1", R.array.tos_8_1, Background.ALGEBRA),
        Discussion("8.2", R.array.tos_8_2, Background.ALGEBRA),
    )
    StudySubject.Ethics -> listOf(
        Discussion("9.1", R.array.tos_9_1, Background.ETHICS),
        Discussion("9.2", R.array.tos_9_2, Background.ETHICS),
    )
    StudySubject.Self -> listOf(
        Discussion("10.1", R.array.tos_10_1, Background.FREUD),
        Discussion("10.2", R.array.tos_10_2, Background.ROGERS),
    )
    StudySubject.Teaching -> listOf(
        Discussion("A1.1", R.array.tos_a1_1, Background.PPST),
        Discussion("A1.2", R.array.tos_a1_2, Background.PPST),
        Discussion("A2.1", R.array.tos_a2_1, Background.PPST),
        Discussion("A2.2", R.array.tos_a2_2, Background.PPST),
        Discussion("A2.3", R.array.tos_a2_3, Background.PPST),
    )
    StudySubject.Curriculum -> listOf(
        Discussion("B1.1", R.array.tos_b1_1, Background.PLAN),
        Discussion("B2.1", R.array.tos_b2_1, Background.PLAN),
        Discussion("B2.2", R.array.tos_b2_2, Background.PLAN),
        Discussion("B2.3", R.array.tos_b2_3, Background.PLAN),
        Discussion("B3.1", R.array.tos_b3_1, Background.PPST),
        Discussion("B3.2", R.array.tos_b3_2, Background.PLAN),
    )
    StudySubject.Learning -> listOf(
        Discussion("C1.1", R.array.tos_c1_1, Background.IES),
        Discussion("C1.2", R.array.tos_c1_2, Background.PPST),
        Discussion("C1.3", R.array.tos_c1_3, Background.PPST),
        Discussion("C1.4", R.array.tos_c1_4, Background.IES),
    )
    StudySubject.Assessment -> listOf(
        Discussion("D1.1", R.array.tos_d1_1, Background.ASSESS),
        Discussion("D1.2", R.array.tos_d1_2, Background.ASSESS),
        Discussion("D1.3", R.array.tos_d1_3, Background.ASSESS),
        Discussion("D1.4", R.array.tos_d1_4, Background.PPST),
        Discussion("D1.5", R.array.tos_d1_5, Background.ASSESS),
        Discussion("D1.6", R.array.tos_d1_6, Background.ASSESS),
    )
    StudySubject.Internship -> listOf(
        Discussion("E1.1", R.array.tos_e1_1, Background.PPST),
        Discussion("E1.2", R.array.tos_e1_2, Background.PPST),
        Discussion("E1.3", R.array.tos_e1_3, Background.PPST),
        Discussion("E1.4", R.array.tos_e1_4, Background.PPST),
        Discussion("E2.1", R.array.tos_e2_1, Background.RESEARCH),
    )
}

@Composable
internal fun TosDiscussions(subject: StudySubject, openTutor: (Int) -> Unit) {
    val topics = subject.discussions()
    var selected by rememberSaveable(subject) { mutableStateOf(topics.first().code) }
    var revealed by rememberSaveable(subject, selected) { mutableStateOf(false) }
    Text(
        stringResource(if (subject.elementaryProfEd) R.string.tos_prof else R.string.tos_general),
        Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
    SourceLink(R.string.guide_tos, "https://www.prc.gov.ph/sites/default/files/2025-11%20published%20PROFESSIONAL%20TEACHERS.pdf")
    topics.forEach { topic ->
        val (title, body, question, answer) = stringArrayResource(topic.content)
        val label = stringResource(R.string.tos_topic, topic.code, title)
        if (selected == topic.code) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(label, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    Text(body)
                    Text(question, style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = { revealed = !revealed }) {
                        Text(stringResource(if (revealed) R.string.tos_hide else R.string.tos_show))
                    }
                    if (revealed) Text(answer)
                    SourceLink(R.string.tos_reading, topic.reading)
                    TextButton(onClick = { openTutor(topic.content) }) {
                        Text(stringResource(R.string.tutor_ask_topic))
                    }
                }
            }
        } else {
            Card(onClick = { selected = topic.code }, modifier = Modifier.fillMaxWidth()) {
                Text(label, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
    Text(stringResource(R.string.tos_practice), Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleLarge)
}
