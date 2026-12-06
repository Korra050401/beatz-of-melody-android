package de.beatzofmelody.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.beatzofmelody.app.data.api.BomApiClient
import de.beatzofmelody.app.data.model.ApplicationSubmitRequest
import de.beatzofmelody.app.data.model.ChatMessage
import de.beatzofmelody.app.data.model.CurrentSongResponse
import de.beatzofmelody.app.data.model.LiveStatusResponse
import de.beatzofmelody.app.data.model.MusicRequestStatusResponse
import de.beatzofmelody.app.data.model.ScheduleDay
import de.beatzofmelody.app.data.model.TeamMember
import de.beatzofmelody.app.player.PlayerUiState
import de.beatzofmelody.app.player.RadioPlayerController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class BomTab {
    RADIO,
    CHAT,
    SCHEDULE,
    TEAM
}

data class RadioFeedState(
    val liveStatus: LiveStatusResponse = LiveStatusResponse(),
    val currentSong: CurrentSongResponse = CurrentSongResponse(),
    val isRefreshing: Boolean = false
)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val nickname: String = "",
    val csrf: String = "",
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: String? = null
)

data class ScheduleUiState(
    val days: List<ScheduleDay> = emptyList(),
    val selectedDayIndex: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class TeamUiState(
    val members: List<TeamMember> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class MusicRequestUiState(
    val status: MusicRequestStatusResponse? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val feedbackSuccess: String? = null,
    val feedbackError: String? = null
)

data class ApplicationUiState(
    val roles: List<String> = listOf("Moderator", "Kinder-Moderator", "Sonstiges"),
    val csrf: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val feedbackSuccess: String? = null,
    val feedbackError: String? = null
)

class BomViewModel(application: Application) : AndroidViewModel(application) {
    private val api = BomApiClient()
    private val playerController = RadioPlayerController(application)
    private val prefs = application.getSharedPreferences("bom_prefs", Context.MODE_PRIVATE)

    val playerState: StateFlow<PlayerUiState> = playerController.state

    private val _activeTab = MutableStateFlow(BomTab.RADIO)
    val activeTab: StateFlow<BomTab> = _activeTab.asStateFlow()

    private val _radioFeed = MutableStateFlow(RadioFeedState())
    val radioFeed: StateFlow<RadioFeedState> = _radioFeed.asStateFlow()

    private val _chatState = MutableStateFlow(
        ChatUiState(nickname = prefs.getString("chat_nickname", "") ?: "")
    )
    val chatState: StateFlow<ChatUiState> = _chatState.asStateFlow()

    private val _scheduleState = MutableStateFlow(ScheduleUiState())
    val scheduleState: StateFlow<ScheduleUiState> = _scheduleState.asStateFlow()

    private val _teamState = MutableStateFlow(TeamUiState())
    val teamState: StateFlow<TeamUiState> = _teamState.asStateFlow()

    private val _musicRequestState = MutableStateFlow(MusicRequestUiState())
    val musicRequestState: StateFlow<MusicRequestUiState> = _musicRequestState.asStateFlow()

    private val _applicationState = MutableStateFlow(ApplicationUiState())
    val applicationState: StateFlow<ApplicationUiState> = _applicationState.asStateFlow()

    init {
        playerController.connect()
        startRadioPolling()
        startChatPolling()
        refreshSchedule()
        refreshTeam()
    }

    fun selectTab(tab: BomTab) {
        _activeTab.value = tab
        when (tab) {
            BomTab.CHAT -> refreshChat(silent = _chatState.value.messages.isNotEmpty())
            BomTab.SCHEDULE -> if (_scheduleState.value.days.isEmpty()) refreshSchedule()
            BomTab.TEAM -> if (_teamState.value.members.isEmpty()) refreshTeam()
            BomTab.RADIO -> refreshRadioNow()
        }
    }

    // --- Player Controls ---
    fun togglePlayStop() = playerController.togglePlayStop()
    fun setVolume(volume: Float) = playerController.setVolume(volume)
    fun toggleMute() = playerController.toggleMute()

    // --- Radio Feed Polling ---
    private fun startRadioPolling() {
        viewModelScope.launch {
            while (isActive) {
                fetchRadioSnapshot(showSpinner = false)
                delay(20_000L)
            }
        }
    }

    fun refreshRadioNow() {
        viewModelScope.launch {
            fetchRadioSnapshot(showSpinner = true)
        }
    }

    private suspend fun fetchRadioSnapshot(showSpinner: Boolean) {
        if (showSpinner) {
            _radioFeed.update { it.copy(isRefreshing = true) }
        }
        val liveResult = api.fetchLiveStatus()
        val songResult = api.fetchCurrentSong()

        val live = liveResult.getOrNull() ?: _radioFeed.value.liveStatus
        val song = songResult.getOrNull() ?: _radioFeed.value.currentSong

        _radioFeed.update {
            it.copy(
                liveStatus = live,
                currentSong = song,
                isRefreshing = false
            )
        }

        val notificationTitle = when {
            song.available && song.title.isNotBlank() -> song.title
            live.title.isNotBlank() -> live.title
            else -> "Beatz of Melody"
        }
        val notificationArtist = when {
            song.available && song.artist.isNotBlank() -> song.artist
            live.isLive && live.detail.isNotBlank() -> live.detail
            else -> "Live-Stream"
        }
        playerController.updateNowPlayingMetadata(notificationTitle, notificationArtist)
    }

    // --- Hörer-Chat ---
    private fun startChatPolling() {
        viewModelScope.launch {
            while (isActive) {
                if (_activeTab.value == BomTab.CHAT) {
                    refreshChat(silent = true)
                }
                delay(8_000L)
            }
        }
    }

    fun refreshChat(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                _chatState.update { it.copy(isLoading = true, error = null) }
            }
            api.fetchChat()
                .onSuccess { res ->
                    _chatState.update {
                        it.copy(
                            messages = res.messages,
                            csrf = res.csrf.ifBlank { it.csrf },
                            isLoading = false,
                            error = res.error
                        )
                    }
                }
                .onFailure { err ->
                    _chatState.update {
                        it.copy(
                            isLoading = false,
                            error = if (silent && it.messages.isNotEmpty()) null
                            else "Chat konnte nicht geladen werden (${err.localizedMessage ?: "Netzwerkfehler"})."
                        )
                    }
                }
        }
    }

    fun updateChatNickname(nickname: String) {
        val clean = nickname.trim().take(24)
        prefs.edit().putString("chat_nickname", clean).apply()
        _chatState.update { it.copy(nickname = clean) }
    }

    fun sendChatMessage(rawMessage: String, onSent: () -> Unit = {}) {
        val text = rawMessage.trim()
        val nick = _chatState.value.nickname.trim()
        if (nick.isBlank()) {
            _chatState.update { it.copy(error = "Bitte gib zuerst deinen Nickname ein.") }
            return
        }
        if (text.isBlank()) return

        viewModelScope.launch {
            _chatState.update { it.copy(isSending = true, error = null) }
            var token = _chatState.value.csrf
            if (token.isBlank()) {
                token = api.fetchChat().getOrNull()?.csrf.orEmpty()
            }
            api.postChatMessage(nick, text, token)
                .onSuccess { res ->
                    if (res.success) {
                        _chatState.update { it.copy(isSending = false, error = null) }
                        onSent()
                        refreshChat(silent = true)
                    } else {
                        _chatState.update {
                            it.copy(
                                isSending = false,
                                error = res.error ?: "Nachricht konnte nicht gesendet werden."
                            )
                        }
                    }
                }
                .onFailure {
                    _chatState.update {
                        it.copy(
                            isSending = false,
                            error = "Verbindungsfehler beim Senden. Bitte erneut versuchen."
                        )
                    }
                }
        }
    }

    fun clearChatError() {
        _chatState.update { it.copy(error = null) }
    }

    // --- Sendeplan ---
    fun refreshSchedule() {
        viewModelScope.launch {
            _scheduleState.update { it.copy(isLoading = true, error = null) }
            api.fetchSchedule()
                .onSuccess { res ->
                    val todayIdx = res.days.indexOfFirst { it.isToday }.coerceAtLeast(0)
                    val notice = when {
                        !res.available && !res.error.isNullOrBlank() -> res.error
                        !res.available -> "Sendeplan ist aktuell nicht verfügbar."
                        else -> null
                    }
                    _scheduleState.update {
                        it.copy(
                            days = res.days,
                            selectedDayIndex = it.selectedDayIndex.coerceIn(0, (res.days.size - 1).coerceAtLeast(0))
                                .let { current -> if (it.days.isEmpty()) todayIdx else current },
                            isLoading = false,
                            error = notice
                        )
                    }
                }
                .onFailure {
                    _scheduleState.update {
                        it.copy(
                            isLoading = false,
                            error = "Sendeplan konnte nicht geladen werden. Zieh zum Aktualisieren."
                        )
                    }
                }
        }
    }

    fun selectScheduleDay(index: Int) {
        _scheduleState.update { it.copy(selectedDayIndex = index) }
    }

    // --- Team ---
    fun refreshTeam() {
        viewModelScope.launch {
            _teamState.update { it.copy(isLoading = true, error = null) }
            api.fetchTeam()
                .onSuccess { res ->
                    val notice = when {
                        !res.available && !res.error.isNullOrBlank() -> res.error
                        !res.available -> "Team-Profile sind aktuell nicht verfügbar."
                        else -> null
                    }
                    _teamState.update {
                        it.copy(
                            members = res.members,
                            isLoading = false,
                            error = notice
                        )
                    }
                }
                .onFailure {
                    _teamState.update {
                        it.copy(
                            isLoading = false,
                            error = "Team-Profile konnten nicht geladen werden."
                        )
                    }
                }
        }
    }

    // --- Musikwünsche ---
    fun prepareMusicRequestSheet() {
        viewModelScope.launch {
            _musicRequestState.update {
                it.copy(isLoading = true, feedbackSuccess = null, feedbackError = null)
            }
            api.fetchMusicRequestStatus()
                .onSuccess { status ->
                    _musicRequestState.update {
                        it.copy(
                            status = status,
                            isLoading = false,
                            feedbackError = if (!status.available) status.error else null
                        )
                    }
                }
                .onFailure {
                    _musicRequestState.update {
                        it.copy(
                            isLoading = false,
                            feedbackError = "Musikwunsch-Status konnte nicht vom Server geladen werden."
                        )
                    }
                }
        }
    }

    fun submitMusicRequest(
        artist: String,
        songTitle: String,
        listenerName: String,
        message: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _musicRequestState.update {
                it.copy(isSubmitting = true, feedbackSuccess = null, feedbackError = null)
            }
            var csrf = _musicRequestState.value.status?.csrf.orEmpty()
            if (csrf.isBlank()) {
                val fresh = api.fetchMusicRequestStatus().getOrNull()
                if (fresh != null) {
                    csrf = fresh.csrf
                    _musicRequestState.update { it.copy(status = fresh) }
                }
            }
            api.submitMusicRequest(
                artist = artist.trim(),
                songTitle = songTitle.trim(),
                listenerName = listenerName.trim(),
                message = message.trim(),
                csrf = csrf
            ).onSuccess { res ->
                if (res.success) {
                    _musicRequestState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            feedbackSuccess = res.message ?: "Dein Musikwunsch wurde ans Studio gesendet!",
                            feedbackError = null,
                            status = state.status?.copy(csrf = res.csrf ?: state.status.csrf)
                        )
                    }
                    onSuccess()
                } else {
                    _musicRequestState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            feedbackError = res.error ?: "Musikwunsch konnte nicht gesendet werden.",
                            status = state.status?.copy(csrf = res.csrf ?: state.status.csrf)
                        )
                    }
                }
            }.onFailure {
                _musicRequestState.update {
                    it.copy(
                        isSubmitting = false,
                        feedbackError = "Netzwerkfehler beim Senden des Musikwunsches."
                    )
                }
            }
        }
    }

    // --- Bewerbung ---
    fun prepareApplicationSheet() {
        viewModelScope.launch {
            _applicationState.update {
                it.copy(isLoading = true, feedbackSuccess = null, feedbackError = null)
            }
            api.fetchApplicationInit()
                .onSuccess { res ->
                    _applicationState.update {
                        it.copy(
                            csrf = res.csrf,
                            roles = res.roles.ifEmpty { it.roles },
                            isLoading = false,
                            feedbackError = if (!res.available) res.error else null
                        )
                    }
                }
                .onFailure {
                    _applicationState.update {
                        it.copy(
                            isLoading = false,
                            feedbackError = "Bewerbungsformular konnte nicht initialisiert werden."
                        )
                    }
                }
        }
    }

    fun submitApplication(
        fullName: String,
        email: String,
        age: String,
        desiredRole: String,
        experience: String,
        showIdea: String,
        musicGenres: String,
        availability: String,
        technicalSetup: String,
        guardianName: String,
        guardianEmail: String,
        guardianConsent: Boolean,
        message: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _applicationState.update {
                it.copy(isSubmitting = true, feedbackSuccess = null, feedbackError = null)
            }
            var csrf = _applicationState.value.csrf
            if (csrf.isBlank()) {
                csrf = api.fetchApplicationInit().getOrNull()?.csrf.orEmpty()
            }
            val payload = ApplicationSubmitRequest(
                csrf = csrf,
                fullName = fullName.trim(),
                email = email.trim(),
                age = age.trim(),
                desiredRole = desiredRole,
                experience = experience.trim(),
                showIdea = showIdea.trim(),
                musicGenres = musicGenres.trim(),
                availability = availability.trim(),
                technicalSetup = technicalSetup.trim(),
                guardianName = guardianName.trim(),
                guardianEmail = guardianEmail.trim(),
                guardianConsent = if (guardianConsent) 1 else 0,
                message = message.trim()
            )
            api.submitApplication(payload)
                .onSuccess { res ->
                    if (res.success) {
                        _applicationState.update {
                            it.copy(
                                isSubmitting = false,
                                csrf = res.csrf ?: it.csrf,
                                feedbackSuccess = res.message ?: "Deine Bewerbung wurde erfolgreich eingereicht!",
                                feedbackError = null
                            )
                        }
                        onSuccess()
                    } else {
                        _applicationState.update {
                            it.copy(
                                isSubmitting = false,
                                csrf = res.csrf ?: it.csrf,
                                feedbackError = res.error ?: "Bewerbung konnte nicht gesendet werden."
                            )
                        }
                    }
                }
                .onFailure {
                    _applicationState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackError = "Verbindungsfehler beim Senden der Bewerbung."
                        )
                    }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
    }
}
