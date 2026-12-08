package com.visionaid.ui.home

import android.Manifest
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.visionaid.R
import com.visionaid.camera.CameraPreview
import com.visionaid.ui.components.BigButton
import com.visionaid.ui.components.SecondaryButton
import com.visionaid.ui.openAppSystemSettings
import com.visionaid.ui.theme.ActiveGreen
import com.visionaid.ui.theme.AlertRed

@Composable
fun HomeScreen(onOpenSettings: () -> Unit, viewModel: HomeViewModel = viewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val liveMessage by viewModel.liveMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current

    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onCameraPermissionResult(it)
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onMicrophonePermissionResult(it)
    }

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
        viewModel.events.collect { event ->
            when (event) {
                HomeEvent.OpenSettings -> onOpenSettings()
                HomeEvent.RequestCameraPermission -> cameraPermission.launch(Manifest.permission.CAMERA)
                HomeEvent.RequestMicrophonePermission -> micPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    // Camera must never run while the app is not visible.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onAppBackgrounded() }

    // Keep the screen awake while assisting, so the camera isn't cut off by the screen timeout.
    DisposableEffect(ui.assistanceActive) {
        view.keepScreenOn = ui.assistanceActive
        onDispose { view.keepScreenOn = false }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusBanner(active = ui.assistanceActive)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (ui.assistanceActive) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    onFrameRate = viewModel::onFrameRate,
                    onError = { viewModel.onCameraError() },
                )
                if (settings.showDebugOverlay) {
                    Text(
                        text = stringResource(R.string.debug_fps, ui.framesPerSecond),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(8.dp),
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.home_camera_off_placeholder),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }

        // Status text for TalkBack users: a polite live region reads every new announcement.
        LiveStatusText(liveMessage.text)
        if (ui.speechOutputUnavailable) {
            Text(stringResource(R.string.announce_tts_unavailable), color = AlertRed, style = MaterialTheme.typography.bodyMedium)
        }
        ui.lastHeard?.let {
            Text(stringResource(R.string.home_last_heard, it), style = MaterialTheme.typography.bodyMedium)
        }
        if (ui.showOpenSystemSettings) {
            SecondaryButton(stringResource(R.string.action_open_system_settings), onClick = { context.openAppSystemSettings() })
        }

        BigButton(
            text = stringResource(if (ui.assistanceActive) R.string.home_stop else R.string.home_start),
            onClick = {
                view.performHapticFeedback(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM
                    else HapticFeedbackConstants.VIRTUAL_KEY,
                )
                viewModel.onStartStopPressed()
            },
            minHeight = 120.dp,
            containerColor = if (ui.assistanceActive) AlertRed else MaterialTheme.colorScheme.primary,
            contentColor = Color.Black,
        )
        BigButton(
            text = stringResource(if (ui.listening) R.string.home_listening else R.string.home_ask),
            onClick = viewModel::onAskPressed,
            containerColor = Color.White,
            contentColor = Color.Black,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton(stringResource(R.string.action_repeat), onClick = viewModel::onRepeatPressed, modifier = Modifier.weight(1f))
            SecondaryButton(stringResource(R.string.home_help), onClick = viewModel::onHelpPressed, modifier = Modifier.weight(1f))
            SecondaryButton(stringResource(R.string.home_settings), onClick = onOpenSettings, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatusBanner(active: Boolean) {
    Text(
        text = stringResource(if (active) R.string.home_status_on else R.string.home_status_off),
        style = MaterialTheme.typography.titleLarge,
        color = Color.Black,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(if (active) ActiveGreen else Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
    )
}

@Composable
private fun LiveStatusText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    )
}
