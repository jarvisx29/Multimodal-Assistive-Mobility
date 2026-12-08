package com.visionaid.ui.onboarding

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.visionaid.R
import com.visionaid.accessibility.Announcer
import com.visionaid.ui.components.BigButton
import com.visionaid.ui.components.SecondaryButton

private enum class PermissionStep { NONE, CAMERA, MICROPHONE }

private data class OnboardingPage(
    @StringRes val title: Int,
    @StringRes val body: Int,
    val permission: PermissionStep = PermissionStep.NONE,
    @StringRes val primaryButton: Int = R.string.action_continue,
)

private val pages = listOf(
    OnboardingPage(R.string.onboarding_welcome_title, R.string.onboarding_welcome_body),
    OnboardingPage(R.string.onboarding_safety_title, R.string.onboarding_safety_body),
    OnboardingPage(R.string.onboarding_camera_title, R.string.onboarding_camera_body, PermissionStep.CAMERA, R.string.onboarding_camera_button),
    OnboardingPage(R.string.onboarding_mic_title, R.string.onboarding_mic_body, PermissionStep.MICROPHONE, R.string.onboarding_mic_button),
    OnboardingPage(R.string.onboarding_done_title, R.string.onboarding_done_body, primaryButton = R.string.onboarding_finish),
)

/**
 * Voice-first onboarding. Each step is read aloud automatically (by our TTS, or by TalkBack via
 * the live region if TalkBack is on). Permissions are explained before they are requested.
 */
@Composable
fun OnboardingScreen(announcer: Announcer, onFinished: () -> Unit) {
    val resources = LocalResources.current
    var index by rememberSaveable { mutableIntStateOf(0) }
    val page = pages[index]
    val title = stringResource(page.title)
    val body = stringResource(page.body)
    val stepLabel = stringResource(R.string.onboarding_step, index + 1, pages.size)

    fun next() {
        if (index < pages.lastIndex) index++ else onFinished()
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        announcer.announce(resources.getString(if (granted) R.string.permission_granted else R.string.permission_denied))
        next()
    }

    LaunchedEffect(index) {
        announcer.announce("$stepLabel. $title. $body", interrupt = true)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                // Assertive live region: TalkBack reads the new step as soon as it appears.
                .semantics { liveRegion = LiveRegionMode.Assertive },
        ) {
            Text(stepLabel, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(16.dp))
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }

        SecondaryButton(
            text = stringResource(R.string.action_repeat),
            onClick = { announcer.announce("$title. $body", interrupt = true) },
        )
        if (page.permission != PermissionStep.NONE) {
            SecondaryButton(text = stringResource(R.string.action_skip_for_now), onClick = ::next)
        }
        BigButton(
            text = stringResource(page.primaryButton),
            onClick = {
                when (page.permission) {
                    PermissionStep.CAMERA -> permissionLauncher.launch(Manifest.permission.CAMERA)
                    PermissionStep.MICROPHONE -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    PermissionStep.NONE -> next()
                }
            },
        )
    }
}
