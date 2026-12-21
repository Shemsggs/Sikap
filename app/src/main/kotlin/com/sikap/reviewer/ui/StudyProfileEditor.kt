package com.sikap.reviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.ExamLevel
import com.sikap.reviewer.domain.ExamProfile
import com.sikap.reviewer.domain.Specialization
import com.sikap.reviewer.domain.StudyProfile
import com.sikap.reviewer.domain.parseStudyDate

@Composable
fun StudyProfileEditor(
    state: StudyProfileState,
    save: (StudyProfile) -> Unit,
    retry: () -> Unit,
    accountOwned: Boolean = false,
) {
    Text(
        stringResource(R.string.study_profile),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
    when {
        state.loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
        state.readFailed -> {
            Text(stringResource(R.string.profile_read_failed), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = retry) { Text(stringResource(R.string.retry)) }
        }
        else -> key(accountOwned, state.profile) { ProfileFields(state, save, accountOwned) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileFields(state: StudyProfileState, save: (StudyProfile) -> Unit, accountOwned: Boolean) {
    val saved = state.profile
    var level by rememberSaveable { mutableStateOf(saved?.exam?.level ?: ExamLevel.Elementary) }
    var examKey by rememberSaveable { mutableStateOf(saved?.exam?.key) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var dateText by rememberSaveable { mutableStateOf(saved?.targetDate?.toString().orEmpty()) }
    var minutesText by rememberSaveable { mutableStateOf((saved?.dailyMinutes ?: 30).toString()) }
    val exam = ExamProfile.fromKey(examKey)?.takeIf { it.level == level }
    val date = parseStudyDate(dateText)
    val minutes = minutesText.toIntOrNull()?.takeIf { it in 5..240 }
    val dateValid = dateText.isBlank() || date != null

    Text(
        stringResource(if (accountOwned) R.string.account_profile_note else R.string.guest_profile_note),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ExamLevel.entries.forEach { choice ->
            FilterChip(
                selected = level == choice,
                onClick = {
                    if (level != choice) examKey = null
                    level = choice
                },
                enabled = !state.saving,
                label = {
                    Text(stringResource(if (choice == ExamLevel.Elementary) R.string.elementary else R.string.secondary))
                },
            )
        }
    }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it && !state.saving }) {
        OutlinedTextField(
            value = exam?.let { examLabel(it) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.degree_specialization)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ExamProfile.entries.filter { it.level == level }.forEach { profile ->
                DropdownMenuItem(
                    text = { Text(examLabel(profile)) },
                    onClick = {
                        examKey = profile.key
                        expanded = false
                    },
                )
            }
        }
    }
    OutlinedTextField(
        value = dateText,
        onValueChange = { dateText = it },
        singleLine = true,
        enabled = !state.saving,
        label = { Text(stringResource(R.string.target_date)) },
        supportingText = { Text(stringResource(R.string.target_date_format)) },
        isError = !dateValid,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = minutesText,
        onValueChange = { minutesText = it },
        singleLine = true,
        enabled = !state.saving,
        label = { Text(stringResource(R.string.daily_goal)) },
        supportingText = { Text(stringResource(R.string.daily_goal_range)) },
        isError = minutes == null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
    val edited = if (exam != null && minutes != null && dateValid) StudyProfile(exam, date, minutes) else null
    Button(
        onClick = { edited?.let(save) },
        enabled = !state.saving && edited != null && (edited != saved || state.saveFailed),
        modifier = Modifier.heightIn(min = 48.dp),
    ) { Text(stringResource(if (state.saving) R.string.profile_saving else R.string.profile_save)) }
    if (state.saveFailed) {
        Text(stringResource(R.string.profile_save_failed), color = MaterialTheme.colorScheme.error)
    } else if (saved != null && saved == edited && !state.saving) {
        Text(stringResource(R.string.profile_saved), color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun examLabel(exam: ExamProfile): String {
    val specialization = exam.specialization ?: return exam.degree
    val label = when (specialization) {
        Specialization.EarlyChildhood -> R.string.specialization_ece
        Specialization.SpecialNeeds -> R.string.specialization_sne
        Specialization.English -> R.string.specialization_english
        Specialization.Filipino -> R.string.specialization_filipino
        Specialization.Mathematics -> R.string.specialization_math
        Specialization.Science -> R.string.specialization_science
        Specialization.SocialStudies -> R.string.specialization_social
        Specialization.ValuesEducation -> R.string.specialization_values
        Specialization.PhysicalEducation -> R.string.specialization_pe
        Specialization.CultureAndArts -> R.string.specialization_arts
        Specialization.AgricultureAndFishery -> R.string.specialization_agri
        Specialization.HomeEconomics -> R.string.specialization_he
        Specialization.Ict -> R.string.specialization_ict
        Specialization.IndustrialArts -> R.string.specialization_ia
        Specialization.TechnicalVocational -> R.string.specialization_tvted
    }
    return stringResource(R.string.degree_with_specialization, exam.degree, stringResource(label))
}
