package com.visionaid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.visionaid.settings.UserSettings
import com.visionaid.ui.home.HomeScreen
import com.visionaid.ui.onboarding.OnboardingScreen
import com.visionaid.ui.settings.SettingsScreen
import com.visionaid.ui.theme.VisionAidTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as VisionAidApp).container
        setContent {
            VisionAidTheme {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    VisionAidRoot(container)
                }
            }
        }
    }
}

private enum class Screen { HOME, SETTINGS }

@Composable
private fun VisionAidRoot(container: AppContainer) {
    // null until DataStore has loaded, so onboarding never flashes for returning users.
    val settings: UserSettings? by container.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }

    val loaded = settings ?: return
    if (!loaded.onboardingComplete) {
        OnboardingScreen(
            announcer = container.announcer,
            onFinished = {
                screen = Screen.HOME
                scope.launch { container.settingsRepository.setOnboardingComplete(true) }
            },
        )
        return
    }
    when (screen) {
        Screen.HOME -> HomeScreen(onOpenSettings = { screen = Screen.SETTINGS })
        Screen.SETTINGS -> SettingsScreen(container, onBack = { screen = Screen.HOME })
    }
}
