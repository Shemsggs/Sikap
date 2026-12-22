package com.sikap.reviewer.ui

import android.content.res.Resources
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.Drill
import com.sikap.reviewer.domain.ClassroomCase
import com.sikap.reviewer.domain.DrillSet
import com.sikap.reviewer.domain.Level
import com.sikap.reviewer.domain.PracticeQuestion
import com.sikap.reviewer.domain.SampleItem
import com.sikap.reviewer.domain.StudySubject

internal data class QuestionCopy(val prompt: String, val options: List<String>, val explanation: String)

internal fun Resources.questionCopy(item: PracticeQuestion): QuestionCopy = when (item) {
    is ClassroomCase -> {
        val parts = getStringArray(item.content())
        QuestionCopy(parts.first(), parts.slice(1..4), parts.last())
    }
    is SampleItem -> {
        val (prompt, options, why) = sampleCopy(item)
        QuestionCopy(getString(prompt), getStringArray(options).toList(), getString(why))
    }
    is Drill -> {
        val spec = item.set.spec()
        val math = item.calculation
        if (math != null) {
            QuestionCopy(
                getString(spec.prompt, *math.inputs.toTypedArray()),
                item.order.map { math.options[it].toString() },
                getString(spec.why) + "\n" + math.work,
            )
        } else {
            val choices = getStringArray(spec.choices)
            QuestionCopy(
                getString(spec.prompt) + "\n\n" + getStringArray(spec.cases)[item.index],
                item.order.map { choices[it] },
                getStringArray(spec.why)[item.category],
            )
        }
    }
}

@Composable
internal fun SubjectList(select: (StudySubject) -> Unit) {
    Text(stringResource(R.string.study_browse))
    Text(stringResource(R.string.drill_bank), style = MaterialTheme.typography.titleMedium)
    Text(stringResource(R.string.drill_intro), style = MaterialTheme.typography.bodySmall)
    Text(stringResource(R.string.practice_disclaimer), color = MaterialTheme.colorScheme.onSurfaceVariant)
    StudySubject.entries.groupBy { it.elementaryProfEd }.forEach { (prof, subjects) ->
        Text(
            stringResource(if (prof) R.string.drill_prof else R.string.drill_base),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        subjects.forEach { subject ->
            Card(onClick = { select(subject) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(subject.title()), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.study_count, subject.discussions().size, subject.questionCount),
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
internal fun SubjectLessons(subject: StudySubject, practice: SamplePracticeViewModel, openTutor: (Int) -> Unit) {
    Text(stringResource(R.string.study_source_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
    TosDiscussions(subject, openTutor)
    if (subject.lessons.size > 1) {
        Button(onClick = { practice.startSubject(subject) }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.study_whole, subject.questionCount))
        }
    }
    subject.lessons.forEach { set ->
        val spec = set.spec()
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(spec.title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                Text(stringResource(set.lesson()))
                SourceLink(spec.reading.label, spec.reading.url)
                if (set == DrillSet.Ethics) SourceLink(Reading.Care.label, Reading.Care.url)
                OutlinedButton(onClick = { practice.startDrill(set) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.study_lesson, DrillSet.size) + " · " + stringResource(set.level.label()))
                }
            }
        }
    }
}

internal fun StudySubject.title() = when (this) {
    StudySubject.English -> R.string.subject_english
    StudySubject.Filipino -> R.string.subject_filipino
    StudySubject.History -> R.string.subject_history
    StudySubject.Rizal -> R.string.subject_rizal
    StudySubject.World -> R.string.subject_world
    StudySubject.Arts -> R.string.subject_arts
    StudySubject.Science -> R.string.subject_science
    StudySubject.Math -> R.string.subject_math
    StudySubject.Ethics -> R.string.subject_ethics
    StudySubject.Self -> R.string.subject_self
    StudySubject.Teaching -> R.string.subject_teaching
    StudySubject.Curriculum -> R.string.subject_curriculum
    StudySubject.Learning -> R.string.subject_learning
    StudySubject.Assessment -> R.string.subject_assessment
    StudySubject.Internship -> R.string.subject_internship
}

private fun DrillSet.lesson() = when (this) {
    DrillSet.Clauses -> R.string.lesson_clauses
    DrillSet.English -> R.string.lesson_english
    DrillSet.Purpose -> R.string.lesson_purpose
    DrillSet.Grammar -> R.string.lesson_grammar
    DrillSet.Evidence -> R.string.lesson_evidence
    DrillSet.Rizal -> R.string.lesson_rizal
    DrillSet.Needs -> R.string.lesson_needs
    DrillSet.Planet -> R.string.lesson_planet
    DrillSet.Art -> R.string.lesson_art
    DrillSet.Speed -> R.string.lesson_speed
    DrillSet.Density -> R.string.lesson_density
    DrillSet.Discount -> R.string.lesson_discount
    DrillSet.Unitcost -> R.string.lesson_unitcost
    DrillSet.Area -> R.string.lesson_area
    DrillSet.Fence -> R.string.lesson_fence
    DrillSet.Equation -> R.string.lesson_equation
    DrillSet.Ethics -> R.string.lesson_ethics
    DrillSet.Memory -> R.string.lesson_memory
    DrillSet.Profession -> R.string.lesson_profession
    DrillSet.Planning -> R.string.lesson_planning
    DrillSet.Learning -> R.string.lesson_learning
    DrillSet.Mean -> R.string.lesson_mean
    DrillSet.Median -> R.string.lesson_median
    DrillSet.Target -> R.string.lesson_target
    DrillSet.Field -> R.string.lesson_field
}

internal fun DrillSet.topicTitle() = spec().title

private fun Level.label() = when (this) {
    Level.Easy -> R.string.drill_easy
    Level.Moderate -> R.string.drill_mid
    Level.Difficult -> R.string.drill_hard
}

@Composable
internal fun DrillReference(item: Drill) {
    val ref = if (item.set == DrillSet.Ethics && item.category == 3) Reading.Care else item.set.spec().reading
    SourceLink(ref.label, ref.url)
}

private enum class Reading(val label: Int, val url: String) {
    Purdue(R.string.ref_purdue, "https://owl.purdue.edu/owl/graduate_writing/introduction_to_writing/documents/revising-and-editing/sentence-structure-activity.pdf"),
    Deped(R.string.ref_deped, "https://lrmds.deped.gov.ph/detail/26043"),
    Grammar(R.string.ref_grammar, "https://lrmds.deped.gov.ph/detail/2129"),
    Loc(R.string.ref_loc, "https://lcweb2.loc.gov/static/programs/teachers/getting-started-with-primary-sources/documents/Analyzing_Manuscripts.pdf"),
    Nhcp(R.string.ref_nhcp, "https://philhistoricsites.nhcp.gov.ph/registry_database/jose-rizal-1861-1896-7/"),
    Un(R.string.ref_un, "https://sdgs.un.org/goals"),
    Nga(R.string.ref_nga, "https://www.nga.gov/educational-resources/elements-art"),
    Ethics(R.string.ref_ethics, "https://openstax.org/books/introduction-philosophy/pages/9-4-virtue-ethics"),
    Care(R.string.ref_care, "https://openstax.org/books/introduction-philosophy/pages/9-6-feminist-theories-of-ethics"),
    Memory(R.string.ref_memory, "https://openstax.org/books/psychology-2e/pages/8-1-how-memory-functions"),
    Operant(R.string.ref_operant, "https://openstax.org/books/psychology-2e/pages/6-3-operant-conditioning"),
    Ppst(R.string.ref_ppst, "https://tec.deped.gov.ph/wp-content/uploads/2020/09/Philippine-Professional-Standards-for-Teachers.pdf"),
    Plan(R.string.ref_plan, "https://www.deped.gov.ph/wp-content/uploads/2016/06/DO_s2016_042.pdf"),
    Algebra(R.string.ref_algebra, "https://openstax.org/books/elementary-algebra/pages/3-key-concepts"),
    Physics(R.string.ref_physics, "https://openstax.org/books/physics/pages/2-key-equations"),
    Chem(R.string.ref_chem, "https://openstax.org/books/chemistry-2e/pages/1-4-measurements"),
    Stats(R.string.ref_stats, "https://openstax.org/books/introductory-statistics-2e/pages/2-5-measures-of-the-center-of-the-data"),
}

private data class Spec(
    val title: Int,
    val prompt: Int,
    val reading: Reading,
    val why: Int,
    val choices: Int = 0,
    val cases: Int = 0,
)

private fun DrillSet.spec() = when (this) {
    DrillSet.Clauses -> Spec(
        R.string.set_clauses, R.string.ask_clauses, Reading.Purdue,
        R.array.why_clauses, R.array.choices_clauses, R.array.cases_clauses,
    )
    DrillSet.English -> Spec(
        R.string.set_english, R.string.ask_english, Reading.Deped,
        R.array.why_english, R.array.choices_english, R.array.cases_english,
    )
    DrillSet.Purpose -> Spec(
        R.string.set_purpose, R.string.ask_purpose, Reading.Deped,
        R.array.why_purpose, R.array.choices_purpose, R.array.cases_purpose,
    )
    DrillSet.Grammar -> Spec(
        R.string.set_grammar, R.string.ask_grammar, Reading.Grammar,
        R.array.why_grammar, R.array.choices_grammar, R.array.cases_grammar,
    )
    DrillSet.Evidence -> Spec(
        R.string.set_evidence, R.string.ask_evidence, Reading.Loc,
        R.array.why_evidence, R.array.choices_evidence, R.array.cases_evidence,
    )
    DrillSet.Rizal -> Spec(
        R.string.set_rizal, R.string.ask_rizal, Reading.Nhcp,
        R.array.why_rizal, R.array.choices_rizal, R.array.cases_rizal,
    )
    DrillSet.Needs -> Spec(
        R.string.set_needs, R.string.ask_needs, Reading.Un,
        R.array.why_needs, R.array.choices_needs, R.array.cases_needs,
    )
    DrillSet.Planet -> Spec(
        R.string.set_planet, R.string.ask_planet, Reading.Un,
        R.array.why_planet, R.array.choices_planet, R.array.cases_planet,
    )
    DrillSet.Art -> Spec(
        R.string.set_art, R.string.ask_art, Reading.Nga,
        R.array.why_art, R.array.choices_art, R.array.cases_art,
    )
    DrillSet.Speed -> Spec(
        R.string.set_speed, R.string.ask_speed, Reading.Physics,
        R.string.why_speed,
    )
    DrillSet.Density -> Spec(
        R.string.set_density, R.string.ask_density, Reading.Chem,
        R.string.why_density,
    )
    DrillSet.Discount -> Spec(
        R.string.set_discount, R.string.ask_discount, Reading.Algebra,
        R.string.why_discount,
    )
    DrillSet.Unitcost -> Spec(
        R.string.set_unitcost, R.string.ask_unitcost, Reading.Algebra,
        R.string.why_unitcost,
    )
    DrillSet.Area -> Spec(
        R.string.set_area, R.string.ask_area, Reading.Algebra,
        R.string.why_area,
    )
    DrillSet.Fence -> Spec(
        R.string.set_fence, R.string.ask_fence, Reading.Algebra,
        R.string.why_fence,
    )
    DrillSet.Equation -> Spec(
        R.string.set_equation, R.string.ask_equation, Reading.Algebra,
        R.string.why_equation,
    )
    DrillSet.Ethics -> Spec(
        R.string.set_ethics, R.string.ask_ethics, Reading.Ethics,
        R.array.why_ethics, R.array.choices_ethics, R.array.cases_ethics,
    )
    DrillSet.Memory -> Spec(
        R.string.set_memory, R.string.ask_memory, Reading.Memory,
        R.array.why_memory, R.array.choices_memory, R.array.cases_memory,
    )
    DrillSet.Profession -> Spec(
        R.string.set_profession, R.string.ask_profession, Reading.Ppst,
        R.array.why_profession, R.array.choices_profession, R.array.cases_profession,
    )
    DrillSet.Planning -> Spec(
        R.string.set_planning, R.string.ask_planning, Reading.Plan,
        R.array.why_planning, R.array.choices_planning, R.array.cases_planning,
    )
    DrillSet.Learning -> Spec(
        R.string.set_learning, R.string.ask_learning, Reading.Operant,
        R.array.why_learning, R.array.choices_learning, R.array.cases_learning,
    )
    DrillSet.Mean -> Spec(
        R.string.set_mean, R.string.ask_mean, Reading.Stats,
        R.string.why_mean,
    )
    DrillSet.Median -> Spec(
        R.string.set_median, R.string.ask_median, Reading.Stats,
        R.string.why_median,
    )
    DrillSet.Target -> Spec(
        R.string.set_target, R.string.ask_target, Reading.Stats,
        R.string.why_target,
    )
    DrillSet.Field -> Spec(
        R.string.set_field, R.string.ask_field, Reading.Ppst,
        R.array.why_field, R.array.choices_field, R.array.cases_field,
    )
}
