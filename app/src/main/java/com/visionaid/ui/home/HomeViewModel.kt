package com.visionaid.ui.home

import android.Manifest
import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.visionaid.R
import com.visionaid.VisionAidApp
import com.visionaid.settings.UserSettings
import com.visionaid.speech.Speaker
import com.visionaid.speech.VoiceInput
import com.visionaid.ui.hasPermission
import com.visionaid.voice.VoiceCommand
import com.visionaid.voice.VoiceCommandParser
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val assistanceActive: Boolean = false,
    val listening: Boolean = false,
    val lastHeard: String? = null,
    val framesPerSecond: Double = 0.0,
    val showOpenSystemSettings: Boolean = false,
    val speechOutputUnavailable: Boolean = false,
)

sealed interface HomeEvent {
    data object OpenSettings : HomeEvent
    data object RequestCameraPermission : HomeEvent
    data object RequestMicrophonePermission : HomeEvent
}

/**
 * Home screen logic: starting/stopping assistance (camera), voice commands, announcements.
 * The camera is never started without an explicit user action (button or spoken "start").
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as VisionAidApp).container
    private val announcer = container.announcer

    private val _ui = MutableStateFlow(HomeUiState())
    val ui: StateFlow<HomeUiState> = _ui.asStateFlow()

    val settings: StateFlow<UserSettings> =
        container.settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    val liveMessage = announcer.liveMessage

    private var greeted = false

    init {
        viewModelScope.launch { container.voiceInput.state.collect(::onVoiceState) }
        viewModelScope.launch {
            container.speaker.status.collect { status ->
                _ui.update { it.copy(speechOutputUnavailable = status is Speaker.Status.Unavailable) }
            }
        }
    }

    fun onScreenShown() {
        if (greeted) return
        greeted = true
        say(R.string.announce_ready)
    }

    // ---- Assistance (camera) ----

    fun onStartStopPressed() {
        if (_ui.value.assistanceActive) stopAssistance(R.string.announce_assistance_off) else requestStart()
    }

    fun onCameraPermissionResult(granted: Boolean) {
        if (granted) {
            _ui.update { it.copy(showOpenSystemSettings = false) }
            startAssistance()
        } else {
            _ui.update { it.copy(showOpenSystemSettings = true) }
            say(R.string.announce_camera_permission_denied, interrupt = true)
        }
    }

    fun onFrameRate(fps: Double) = _ui.update { it.copy(framesPerSecond = fps) }

    fun onCameraError() = stopAssistance(R.string.announce_camera_error)

    /** Called when the app leaves the screen. The camera must not keep running unseen. */
    fun onAppBackgrounded() {
        if (_ui.value.listening) container.voiceInput.cancel()
        stopAssistance(R.string.announce_assistance_paused)
    }

    private fun requestStart() {
        if (getApplication<Application>().hasPermission(Manifest.permission.CAMERA)) {
            startAssistance()
        } else {
            say(R.string.announce_camera_permission_needed)
            _events.trySend(HomeEvent.RequestCameraPermission)
        }
    }

    private fun startAssistance() {
        if (_ui.value.assistanceActive) return
        _ui.update { it.copy(assistanceActive = true, framesPerSecond = 0.0) }
        say(R.string.announce_assistance_on, interrupt = true)
    }

    private fun stopAssistance(@StringRes message: Int) {
        if (!_ui.value.assistanceActive) return
        _ui.update { it.copy(assistanceActive = false, framesPerSecond = 0.0) }
        say(message, interrupt = true)
    }

    // ---- Voice ----

    fun onAskPressed() {
        if (_ui.value.listening) {
            container.voiceInput.cancel()
            return
        }
        if (getApplication<Application>().hasPermission(Manifest.permission.RECORD_AUDIO)) {
            beginListening()
        } else {
            _events.trySend(HomeEvent.RequestMicrophonePermission)
        }
    }

    fun onMicrophonePermissionResult(granted: Boolean) {
        if (granted) {
            _ui.update { it.copy(showOpenSystemSettings = false) }
            beginListening()
        } else {
            _ui.update { it.copy(showOpenSystemSettings = true) }
            say(R.string.announce_mic_permission_denied, interrupt = true)
        }
    }

    private fun beginListening() {
        val voice = container.voiceInput
        if (!voice.isAvailable) {
            say(R.string.announce_voice_unavailable, interrupt = true)
            return
        }
        // Silence our own voice so the microphone doesn't transcribe it, then beep, then listen.
        container.speaker.stop()
        _ui.update { it.copy(listening = true) }
        container.earcons.listeningStarted()
        viewModelScope.launch {
            delay(EARCON_TO_LISTEN_DELAY_MS)
            voice.start()
        }
    }

    private fun onVoiceState(state: VoiceInput.State) {
        when (state) {
            VoiceInput.State.Idle -> _ui.update { it.copy(listening = false) }
            VoiceInput.State.Listening -> _ui.update { it.copy(listening = true) }
            is VoiceInput.State.Heard -> {
                _ui.update { it.copy(listening = false, lastHeard = state.alternatives.first()) }
                container.voiceInput.acknowledge()
                execute(VoiceCommandParser.parse(state.alternatives))
            }
            is VoiceInput.State.Failed -> {
                _ui.update { it.copy(listening = false) }
                container.voiceInput.acknowledge()
                say(
                    when (state.kind) {
                        VoiceInput.ErrorKind.NO_MATCH -> R.string.announce_voice_no_match
                        VoiceInput.ErrorKind.NETWORK -> R.string.announce_voice_network
                        VoiceInput.ErrorKind.UNAVAILABLE -> R.string.announce_voice_unavailable
                        VoiceInput.ErrorKind.NO_PERMISSION -> R.string.announce_mic_permission_denied
                        VoiceInput.ErrorKind.BUSY, VoiceInput.ErrorKind.OTHER -> R.string.announce_voice_error
                    },
                    interrupt = true,
                )
            }
        }
    }

    private fun execute(command: VoiceCommand) {
        when (command) {
            VoiceCommand.StartAssistance -> requestStart()
            VoiceCommand.StopAssistance ->
                if (_ui.value.assistanceActive) stopAssistance(R.string.announce_assistance_off)
                else say(R.string.home_status_off)
            VoiceCommand.OpenSettings -> _events.trySend(HomeEvent.OpenSettings)
            VoiceCommand.Help -> onHelpPressed()
            VoiceCommand.Repeat -> onRepeatPressed()
            is VoiceCommand.Unknown -> announcer.announce(
                getApplication<Application>().getString(R.string.announce_unknown_command, command.heard),
            )
        }
    }

    // ---- Other buttons ----

    fun onHelpPressed() = say(R.string.announce_help, interrupt = true)

    fun onRepeatPressed() {
        if (!announcer.repeatLast()) say(R.string.announce_nothing_to_repeat)
    }

    private fun say(@StringRes text: Int, interrupt: Boolean = false) {
        announcer.announce(getApplication<Application>().getString(text), interrupt)
    }

    private companion object {
        const val EARCON_TO_LISTEN_DELAY_MS = 250L
    }
}
