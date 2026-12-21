package com.sikap.reviewer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sikap.reviewer.domain.ThemeMode
import com.sikap.reviewer.ui.AccountViewModel
import com.sikap.reviewer.ui.SamplePracticeViewModel
import com.sikap.reviewer.ui.FlashcardViewModel
import com.sikap.reviewer.ui.SikapApp
import com.sikap.reviewer.ui.SikapTheme
import com.sikap.reviewer.ui.StudyProfileViewModel
import com.sikap.reviewer.ui.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: ThemeViewModel by viewModels()
    private val studyViewModel: StudyProfileViewModel by viewModels()
    private val practiceViewModel: SamplePracticeViewModel by viewModels()
    private val flashcardViewModel: FlashcardViewModel by viewModels()
    private val accountViewModel: AccountViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val theme by viewModel.state.collectAsStateWithLifecycle()
            val studyProfile by studyViewModel.state.collectAsStateWithLifecycle()
            val dark = when (theme.mode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            SideEffect {
                val systemBarStyle = SystemBarStyle.auto(
                    lightScrim = 0xE6F8FAFC.toInt(),
                    darkScrim = 0x8010172A.toInt(),
                    detectDarkMode = { dark },
                )
                enableEdgeToEdge(systemBarStyle, systemBarStyle)
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            SikapTheme(dark) {
                SikapApp(
                    theme, viewModel::select, viewModel::retry,
                    studyProfile, studyViewModel::save, studyViewModel::retry,
                    practiceViewModel, flashcardViewModel, accountViewModel,
                )
            }
        }
    }
}
