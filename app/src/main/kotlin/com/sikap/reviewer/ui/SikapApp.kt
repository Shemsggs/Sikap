package com.sikap.reviewer.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.ThemeMode
import com.sikap.reviewer.domain.StudyProfile
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private enum class Destination(
    val route: String,
    @field:StringRes val label: Int,
    val icon: ImageVector,
) {
    Home("home", R.string.nav_home, Icons.Default.Home),
    Study("study", R.string.nav_study, Icons.AutoMirrored.Filled.List),
    Ai("ai", R.string.nav_ai, Icons.Default.Search),
    Progress("progress", R.string.nav_progress, Icons.Default.Favorite),
    Profile("profile", R.string.nav_profile, Icons.Default.Person),
}

private const val flashcardRoute = "flashcards"
private const val guideRoute = "review-guide"
private const val bankRoute = "practice-bank"

@Composable
fun SikapApp(
    theme: ThemeUiState,
    onSelectTheme: (ThemeMode) -> Unit,
    onRetryTheme: () -> Unit,
    studyProfile: StudyProfileState,
    saveStudyProfile: (StudyProfile) -> Unit,
    retryStudyProfile: () -> Unit,
    practice: SamplePracticeViewModel,
    flashcards: FlashcardViewModel,
    accounts: AccountViewModel,
) {
    val account by accounts.state.collectAsStateWithLifecycle()
    val activeProfile = when {
        account.account != null -> account.profile
        account.restoreFailed || account.busy -> StudyProfileState()
        else -> studyProfile
    }
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = when (val route = entry?.destination?.route) {
        null -> Destination.Home.route
        flashcardRoute, guideRoute, bankRoute -> Destination.Study.route
        else -> route
    }
    val navigate: (Destination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val expanded = maxWidth >= 600.dp
        Scaffold(
            bottomBar = {
                if (!expanded) {
                    NavigationBar {
                        Destination.entries.forEach { destination ->
                            val selected = destination.route == currentRoute
                            val label = stringResource(destination.label)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigate(destination) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }
            },
        ) { insets ->
            Row(Modifier.fillMaxSize().padding(insets)) {
                if (expanded) {
                    NavigationRail(Modifier.fillMaxHeight()) {
                        Destination.entries.forEach { destination ->
                            NavigationRailItem(
                                selected = destination.route == currentRoute,
                                onClick = { navigate(destination) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(stringResource(destination.label)) },
                            )
                        }
                    }
                }
                NavHost(
                    navController = navController,
                    startDestination = Destination.Home.route,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    composable(Destination.Home.route) {
                        Page(R.string.app_name) {
                            Text(
                                stringResource(R.string.tagline),
                                style = MaterialTheme.typography.headlineLarge,
                            )
                            activeProfile.profile?.let { profile ->
                                val target = profile.targetDate
                                if (target != null) {
                                    val days = ChronoUnit.DAYS.between(LocalDate.now(), target)
                                    if (days > 0) {
                                        Text(pluralStringResource(R.plurals.days_until_target, days.toInt(), days))
                                    } else {
                                        Text(stringResource(if (days == 0L) R.string.target_today else R.string.target_passed))
                                    }
                                }
                                Text(stringResource(R.string.daily_goal_summary, profile.dailyMinutes))
                            }
                            Text(
                                stringResource(R.string.home_description),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = { navigate(Destination.Study) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) { Text(stringResource(R.string.open_study)) }
                            if (!activeProfile.loading && activeProfile.profile == null) {
                                TextButton(
                                    onClick = { navigate(Destination.Profile) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) { Text(stringResource(R.string.set_up_study_profile)) }
                            }
                        }
                    }
                    composable(Destination.Study.route) {
                        val session by practice.state.collectAsStateWithLifecycle()
                        Page(R.string.nav_study, session.runId to session.position) {
                            SamplePracticeContent(practice) {
                                navController.navigate(flashcardRoute) { launchSingleTop = true }
                            }
                            if (session.runId == null) {
                                Button(
                                    onClick = { navController.navigate(bankRoute) { launchSingleTop = true } },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) { Text(stringResource(R.string.drill_bank)) }
                                Button(onClick = { navController.navigate(guideRoute) { launchSingleTop = true } },
                                    modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text(stringResource(R.string.guide_title))
                                }
                            }
                        }
                    }
                    composable(bankRoute) {
                        Page(R.string.drill_bank) {
                            TextButton(onClick = { navController.popBackStack() }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(stringResource(R.string.back_to_study))
                            }
                            DrillBank { set ->
                                practice.startDrill(set)
                                navController.popBackStack()
                            }
                        }
                    }
                    composable(guideRoute) {
                        Page(R.string.guide_title) {
                            TextButton(onClick = { navController.popBackStack() }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(stringResource(R.string.nav_study))
                            }
                            ReviewGuide { topic ->
                                practice.start(topic)
                                navController.popBackStack()
                            }
                        }
                    }
                    composable(flashcardRoute) {
                        Page(R.string.flashcards) {
                            TextButton(onClick = { navController.popBackStack() }) {
                                Text(stringResource(R.string.back_to_study))
                            }
                            FlashcardContent(flashcards)
                        }
                    }
                    composable(Destination.Ai.route) {
                        Page(R.string.nav_ai) {
                            Text(
                                stringResource(R.string.ai_unavailable),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                stringResource(R.string.documents),
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.semantics { heading() },
                            )
                            DocumentsContent()
                        }
                    }
                    composable(Destination.Progress.route) {
                        Page(R.string.nav_progress) { PracticeProgressContent(practice) }
                    }
                    composable(Destination.Profile.route) {
                        Page(R.string.nav_profile) {
                            AccountPanel(account, accounts)
                            Spacer(Modifier.height(12.dp))
                            if (account.account != null) {
                                StudyProfileEditor(
                                    account.profile, accounts::saveProfile, accounts::retryProfile, accountOwned = true,
                                )
                            } else if (!account.restoreFailed && !account.busy) {
                                StudyProfileEditor(studyProfile, saveStudyProfile, retryStudyProfile)
                            }
                            Spacer(Modifier.height(12.dp))
                            ThemeSettings(theme, onSelectTheme, onRetryTheme)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Page(@StringRes title: Int, resetScrollOn: Any? = null, content: @Composable () -> Unit) {
    val scroll = rememberScrollState()
    LaunchedEffect(resetScrollOn) {
        if (resetScrollOn != null) scroll.scrollTo(0)
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun ThemeSettings(state: ThemeUiState, select: (ThemeMode) -> Unit, retry: () -> Unit) {
    Text(
        stringResource(R.string.appearance),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
    if (state.loading) {
        Text(stringResource(R.string.theme_loading))
        LinearProgressIndicator(Modifier.fillMaxWidth())
    } else if (state.readFailed) {
        Text(stringResource(R.string.theme_read_failed), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = retry, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.retry))
        }
    } else {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(Modifier.fillMaxWidth().selectableGroup().padding(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    val selected = state.mode == mode
                    val label = when (mode) {
                        ThemeMode.System -> R.string.theme_system
                        ThemeMode.Light -> R.string.theme_light
                        ThemeMode.Dark -> R.string.theme_dark
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected, enabled = !state.saving, role = Role.RadioButton) {
                                select(mode)
                            }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = selected, onClick = null, enabled = !state.saving)
                        Text(stringResource(label))
                    }
                }
            }
        }
        if (state.saveFailed) {
            Text(stringResource(R.string.theme_save_failed), color = MaterialTheme.colorScheme.error)
        }
    }
}
