package com.visionaid.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.visionaid.AppContainer
import com.visionaid.R
import com.visionaid.settings.SpeechRate
import com.visionaid.settings.UserSettings
import com.visionaid.settings.Verbosity
import com.visionaid.speech.Speaker
import com.visionaid.ui.components.BigButton
import com.visionaid.ui.components.SecondaryButton
import com.visionaid.ui.components.SectionHeading
import com.visionaid.ui.components.ToggleRow
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(container: AppContainer, onBack: () -> Unit) {
    val settings by container.settingsRepository.settings.collectAsStateWithLifecycle(UserSettings())
    val repo = container.settingsRepository
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        BigButton(stringResource(R.string.action_back), onClick = onBack)

        SectionHeading(stringResource(R.string.settings_speech_rate))
        ChoiceGroup(
            options = listOf(
                SpeechRate.SLOW to R.string.settings_rate_slow,
                SpeechRate.NORMAL to R.string.settings_rate_normal,
                SpeechRate.FAST to R.string.settings_rate_fast,
            ),
            selected = settings.speechRate,
            onSelect = { rate ->
                scope.launch {
                    repo.setSpeechRate(rate)
                    // Play a sample at the new speed (the app-level collector applies the rate).
                    container.speaker.setSpeechRate(rate.ttsMultiplier)
                    container.speaker.speak(resources.getString(R.string.settings_rate_sample), Speaker.Priority.URGENT)
                }
            },
        )

        SectionHeading(stringResource(R.string.settings_verbosity))
        ChoiceGroup(
            options = listOf(
                Verbosity.BRIEF to R.string.settings_verbosity_brief,
                Verbosity.DETAILED to R.string.settings_verbosity_detailed,
            ),
            selected = settings.verbosity,
            onSelect = { scope.launch { repo.setVerbosity(it) } },
        )

        ToggleRow(stringResource(R.string.settings_audio_alerts), settings.audioAlerts, { scope.launch { repo.setAudioAlerts(it) } })
        ToggleRow(stringResource(R.string.settings_haptic_alerts), settings.hapticAlerts, { scope.launch { repo.setHapticAlerts(it) } })
        ToggleRow(stringResource(R.string.settings_debug_overlay), settings.showDebugOverlay, { scope.launch { repo.setShowDebugOverlay(it) } })

        SecondaryButton(
            stringResource(R.string.settings_replay_intro),
            onClick = { scope.launch { repo.setOnboardingComplete(false) } },
        )
    }
}

/** Large radio-style buttons. Announced by TalkBack as "selected / not selected" options. */
@Composable
private fun <T> ChoiceGroup(options: List<Pair<T, Int>>, selected: T, onSelect: (T) -> Unit) {
    Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val text = stringResource(label)
            if (isSelected) {
                BigButton(
                    text = text,
                    onClick = {},
                    minHeight = 72.dp,
                    contentColor = Color.Black,
                    modifier = Modifier.weight(1f).selectable(selected = true, role = Role.RadioButton, onClick = {}),
                )
            } else {
                SecondaryButton(
                    text = text,
                    onClick = { onSelect(value) },
                    modifier = Modifier.weight(1f).selectable(selected = false, role = Role.RadioButton, onClick = { onSelect(value) }),
                )
            }
        }
    }
}
