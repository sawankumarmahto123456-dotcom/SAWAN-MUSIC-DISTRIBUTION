package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PlayableTrack
import com.example.audio.SawanAudioPlayer
import com.example.audio.SawanSoundEngine
import com.example.audio.UiSoundEffect
import com.example.data.local.*
import com.example.data.repository.*
import com.example.i18n.AppLanguage
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AiChatMessage(
    val isUser: Boolean,
    val text: String,
    val modeLabel: String = "",
    val isPlaceholder: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class SawanViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SawanDatabase.getInstance(application)
    private val dao = db.sawanDao()
    val prefsRepo = PreferencesRepository(application)
    val repo = SawanRepository(dao, prefsRepo, application)
    private val aiRepo: AiRepository = PlaceholderAiRepository()

    val soundEngine = SawanSoundEngine()
    val audioPlayer = SawanAudioPlayer(application)

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferences
        .onEach { soundEngine.soundsEnabled = it.soundsEnabled }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    val currentUser: StateFlow<UserAccountEntity?> = preferences
        .flatMapLatest { prefs ->
            val uid = prefs.sessionUid
            if (uid.isNullOrBlank()) flowOf(null)
            else repo.observeUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val releases: StateFlow<List<ReleaseEntity>> = combine(currentUser, preferences) { u, p -> u?.uid to p.demoModeEnabled }
        .flatMapLatest { (uid, demo) ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else repo.observeReleases(uid, demo)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tracks: StateFlow<List<TrackEntity>> = combine(currentUser, preferences) { u, p -> u?.uid to p.demoModeEnabled }
        .flatMapLatest { (uid, demo) ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else repo.observeTracks(uid, demo)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val earnings: StateFlow<List<EarningRecordEntity>> = combine(currentUser, preferences) { u, p -> u?.uid to p.demoModeEnabled }
        .flatMapLatest { (uid, demo) ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else repo.observeEarnings(uid, demo)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<PaymentTransactionEntity>> = combine(currentUser, preferences) { u, p -> u?.uid to p.demoModeEnabled }
        .flatMapLatest { (uid, demo) ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else repo.observePayments(uid, demo)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payoutSettings: StateFlow<PayoutSettingsEntity?> = currentUser
        .flatMapLatest { u -> if (u == null) flowOf(null) else repo.observePayoutSettings(u.uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val geoStats: StateFlow<List<GeoStatEntity>> = combine(currentUser, preferences) { u, p -> u?.uid to p.demoModeEnabled }
        .flatMapLatest { (uid, demo) ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else repo.observeGeoStats(uid, demo)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = currentUser
        .flatMapLatest { u -> if (u == null) flowOf(emptyList()) else repo.observeNotifications(u.uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tickets: StateFlow<List<SupportTicketEntity>> = currentUser
        .flatMapLatest { u -> if (u == null) flowOf(emptyList()) else repo.observeTickets(u.uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val socialConnections: StateFlow<List<SocialConnectionEntity>> = currentUser
        .flatMapLatest { u -> if (u == null) flowOf(emptyList()) else repo.observeSocialConnections(u.uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = currentUser
        .flatMapLatest { u -> if (u == null) flowOf(emptyList()) else repo.observeAchievements(u.uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val platforms: StateFlow<List<PlatformConfigEntity>> = repo.observePlatforms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repo.observeAnnouncements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin Streams
    val adminUsers: StateFlow<List<UserAccountEntity>> = currentUser
        .flatMapLatest { u -> if (u?.role == "ADMIN") repo.observeAllUsersAdmin() else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminReleases: StateFlow<List<ReleaseEntity>> = currentUser
        .flatMapLatest { u -> if (u?.role == "ADMIN") repo.observeAllReleasesAdmin() else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminTickets: StateFlow<List<SupportTicketEntity>> = currentUser
        .flatMapLatest { u -> if (u?.role == "ADMIN") repo.observeAllTicketsAdmin() else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminPayments: StateFlow<List<PaymentTransactionEntity>> = currentUser
        .flatMapLatest { u -> if (u?.role == "ADMIN") repo.observeAllPaymentsAdmin() else flowOf(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Transient UI State
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow<String?>(null)
    val authSuccess: StateFlow<String?> = _authSuccess.asStateFlow()

    private val _snackbar = MutableStateFlow<String?>(null)
    val snackbar: StateFlow<String?> = _snackbar.asStateFlow()

    private val _showConfetti = MutableStateFlow(false)
    val showConfetti: StateFlow<Boolean> = _showConfetti.asStateFlow()

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                isUser = false,
                text = "Welcome to SAWAN AI Studio. Choose a tool mode above (Metadata, Release Bio, Captions, Checklist, or Career Insights) or ask a distribution question below.\n\nNotice: Live Gemini responses require enabling Firebase AI Logic in AI Studio. Currently running in local sample preview mode.",
                modeLabel = "SAWAN AI",
                isPlaceholder = true
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeededPlatformsAndAdmin()
        }
    }

    fun clearAuthMessages() {
        _authError.value = null
        _authSuccess.value = null
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun dismissConfetti() {
        _showConfetti.value = false
    }

    fun playSound(effect: UiSoundEffect) = soundEngine.play(effect)

    // --- Auth Actions ---
    fun signUp(email: String, pass: String, displayName: String, artistName: String) {
        viewModelScope.launch {
            clearAuthMessages()
            repo.signUp(email, pass, displayName, artistName)
                .onSuccess {
                    soundEngine.play(UiSoundEffect.SUCCESS)
                    _authSuccess.value = "Account created! Check code ${it.verificationCode} in More → Profile to verify email."
                }
                .onFailure {
                    soundEngine.play(UiSoundEffect.ERROR)
                    _authError.value = it.message ?: "Sign up failed"
                }
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            clearAuthMessages()
            repo.login(email, pass)
                .onSuccess { soundEngine.play(UiSoundEffect.SUCCESS) }
                .onFailure {
                    soundEngine.play(UiSoundEffect.ERROR)
                    _authError.value = it.message ?: "Login failed"
                }
        }
    }

    fun loginDemoArtist() {
        viewModelScope.launch {
            clearAuthMessages()
            repo.loginDemoArtist(enableDemoData = true)
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Signed in as Demo Artist with sample data active"
        }
    }

    fun loginDemoAdmin() {
        viewModelScope.launch {
            clearAuthMessages()
            repo.loginDemoAdmin()
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Signed in as SAWAN HQ Admin"
        }
    }

    fun resetPassword(email: String, newPass: String) {
        viewModelScope.launch {
            clearAuthMessages()
            repo.resetPasswordByEmail(email, newPass)
                .onSuccess {
                    soundEngine.play(UiSoundEffect.SUCCESS)
                    _authSuccess.value = "Password updated! You can now log in."
                }
                .onFailure {
                    soundEngine.play(UiSoundEffect.ERROR)
                    _authError.value = it.message ?: "Reset failed"
                }
        }
    }

    fun verifyEmail(code: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repo.verifyEmailCode(uid, code)
                .onSuccess {
                    soundEngine.play(UiSoundEffect.ACHIEVEMENT)
                    _snackbar.value = "Email verified successfully!"
                }
                .onFailure {
                    soundEngine.play(UiSoundEffect.ERROR)
                    _snackbar.value = it.message ?: "Verification failed"
                }
        }
    }

    fun changePassword(currentPass: String, newPass: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repo.changePassword(uid, currentPass, newPass)
                .onSuccess {
                    soundEngine.play(UiSoundEffect.SUCCESS)
                    _snackbar.value = "Password changed successfully"
                }
                .onFailure {
                    soundEngine.play(UiSoundEffect.ERROR)
                    _snackbar.value = it.message ?: "Could not update password"
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            audioPlayer.stopAndClear()
            repo.logout()
            soundEngine.play(UiSoundEffect.NAVIGATE)
        }
    }

    // --- Preferences & Demo Mode ---
    fun toggleDemoMode(enabled: Boolean) {
        val u = currentUser.value ?: return
        viewModelScope.launch {
            repo.setDemoMode(u.uid, enabled, u.artistName)
            soundEngine.play(UiSoundEffect.CLICK)
            _snackbar.value = if (enabled) "Demo Mode enabled (sample catalog & analytics loaded)" else "Demo Mode disabled (showing only your real releases)"
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsRepo.setThemeMode(mode); soundEngine.play(UiSoundEffect.CLICK) }
    fun setAccentPreset(preset: AccentPreset) = viewModelScope.launch { prefsRepo.setAccentPreset(preset); soundEngine.play(UiSoundEffect.CLICK) }
    fun setSoundsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setSoundsEnabled(enabled) }
    fun setAnimationsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setAnimationsEnabled(enabled) }
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(lang); soundEngine.play(UiSoundEffect.CLICK) }
    fun setPushNotificationsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setPushNotificationsEnabled(enabled) }
    fun setNotificationSoundsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotificationSoundsEnabled(enabled) }

    // --- Release Upload ---
    fun submitRelease(
        title: String,
        primaryArtist: String,
        featuredArtists: String,
        releaseType: String,
        genre: String,
        subgenre: String,
        language: String,
        releaseDate: String,
        originalReleaseDate: String,
        copyrightInfo: String,
        recordingInfo: String,
        explicitContent: Boolean,
        instrumental: Boolean,
        artworkKey: String,
        artworkCropScale: Float,
        selectedPlatforms: List<String>,
        tracks: List<TrackEntity>,
        onSuccess: (String) -> Unit
    ) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repo.submitRelease(
                uid, title, primaryArtist, featuredArtists, releaseType, genre, subgenre,
                language, releaseDate, originalReleaseDate, copyrightInfo, recordingInfo,
                explicitContent, instrumental, artworkKey, artworkCropScale, selectedPlatforms, tracks
            ).onSuccess { releaseId ->
                soundEngine.play(UiSoundEffect.UPLOAD_COMPLETE)
                _showConfetti.value = true
                _snackbar.value = "Release submitted! ID: $releaseId"
                onSuccess(releaseId)
            }.onFailure { err ->
                soundEngine.play(UiSoundEffect.ERROR)
                _snackbar.value = err.message ?: "Submission failed"
            }
        }
    }

    // --- Player Helpers ---
    fun playTrackList(release: ReleaseEntity, releaseTracks: List<TrackEntity>, startIdx: Int = 0) {
        val queue = releaseTracks.map { t ->
            PlayableTrack(
                id = t.id,
                title = t.title,
                artist = t.artist,
                releaseTitle = release.title,
                artworkKey = release.artworkKey,
                audioUri = t.audioUri,
                durationSeconds = t.durationSeconds
            )
        }
        if (queue.isNotEmpty()) {
            soundEngine.play(UiSoundEffect.CLICK)
            audioPlayer.playQueue(queue, startIdx)
        }
    }

    fun playSingleTrack(track: TrackEntity, artworkKey: String = "cover_midnight", releaseTitle: String = "Preview") {
        soundEngine.play(UiSoundEffect.CLICK)
        audioPlayer.playQueue(
            listOf(
                PlayableTrack(
                    id = track.id,
                    title = track.title,
                    artist = track.artist,
                    releaseTitle = releaseTitle,
                    artworkKey = artworkKey,
                    audioUri = track.audioUri,
                    durationSeconds = track.durationSeconds
                )
            ),
            0
        )
    }

    // --- Profile, Payouts, Support, Notifications ---
    fun updateProfile(displayName: String, artistName: String, bio: String, country: String, genre: String, avatarKey: String, bannerIndex: Int) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repo.updateProfile(uid, displayName, artistName, bio, country, genre, avatarKey, bannerIndex)
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Artist profile saved"
        }
    }

    fun savePayoutSettings(method: String, holder: String, bankMasked: String, routing: String, threshold: Double) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repo.savePayoutSettings(PayoutSettingsEntity(uid, method, holder, bankMasked, routing, threshold))
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Payout settings saved"
        }
    }

    fun markNotificationRead(id: Long) = viewModelScope.launch { repo.markNotificationRead(id) }
    fun markAllNotificationsRead() {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch { repo.markAllNotificationsRead(uid); soundEngine.play(UiSoundEffect.CLICK) }
    }

    fun submitTicket(subject: String, category: String, description: String, attachmentName: String, onDone: () -> Unit) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            repo.submitSupportTicket(uid, subject, category, description, attachmentName)
                .onSuccess { code ->
                    soundEngine.play(UiSoundEffect.SUCCESS)
                    _snackbar.value = "Ticket $code submitted"
                    onDone()
                }
                .onFailure { err ->
                    soundEngine.play(UiSoundEffect.ERROR)
                    _snackbar.value = err.message ?: "Failed to submit ticket"
                }
        }
    }

    fun exportCsv(onUriReady: (Uri) -> Unit) {
        val artist = currentUser.value?.artistName ?: "Artist"
        viewModelScope.launch {
            repo.exportRoyaltyCsv(artist, earnings.value)
                .onSuccess { uri ->
                    soundEngine.play(UiSoundEffect.SUCCESS)
                    onUriReady(uri)
                }
                .onFailure {
                    soundEngine.play(UiSoundEffect.ERROR)
                    _snackbar.value = "CSV export failed: ${it.message}"
                }
        }
    }

    fun exportPdf(onUriReady: (Uri) -> Unit) {
        val artist = currentUser.value?.artistName ?: "Artist"
        viewModelScope.launch {
            repo.exportRoyaltyPdf(artist, earnings.value, preferences.value.demoModeEnabled)
                .onSuccess { uri ->
                    soundEngine.play(UiSoundEffect.SUCCESS)
                    onUriReady(uri)
                }
                .onFailure {
                    soundEngine.play(UiSoundEffect.ERROR)
                    _snackbar.value = "PDF export failed: ${it.message}"
                }
        }
    }

    // --- SAWAN AI ---
    fun sendAiPrompt(mode: AiToolMode, prompt: String) {
        if (prompt.isBlank()) return
        val u = currentUser.value ?: return
        val totalStreams = tracks.value.sumOf { it.streams }
        _aiMessages.update { it + AiChatMessage(isUser = true, text = prompt, modeLabel = mode.title) }
        viewModelScope.launch {
            _aiLoading.value = true
            val reply = aiRepo.generateResponse(mode, prompt, u.artistName, releases.value.size, totalStreams)
            _aiMessages.update {
                it + AiChatMessage(
                    isUser = false,
                    text = reply.content,
                    modeLabel = mode.title,
                    isPlaceholder = reply.isPlaceholder
                )
            }
            _aiLoading.value = false
            soundEngine.play(UiSoundEffect.NOTIFICATION)
        }
    }

    // --- Admin Actions ---
    fun adminUpdateRelease(releaseId: String, status: String, notes: String) {
        viewModelScope.launch {
            repo.adminUpdateReleaseStatus(releaseId, status, notes)
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Release $releaseId updated to $status"
        }
    }

    fun adminReplyTicket(ticketId: Long, status: String, reply: String) {
        viewModelScope.launch {
            repo.adminReplyTicket(ticketId, status, reply)
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Ticket updated"
        }
    }

    fun adminTogglePlatform(platformId: String, enabled: Boolean) {
        viewModelScope.launch {
            repo.adminTogglePlatform(platformId, enabled)
            soundEngine.play(UiSoundEffect.CLICK)
        }
    }

    fun adminPostAnnouncement(title: String, message: String) {
        val name = currentUser.value?.artistName ?: "Admin"
        if (title.isBlank() || message.isBlank()) return
        viewModelScope.launch {
            repo.adminPostAnnouncement(title.trim(), message.trim(), name)
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Announcement published"
        }
    }

    fun adminUpdatePayment(paymentId: Long, status: String) {
        viewModelScope.launch {
            repo.adminUpdatePaymentStatus(paymentId, status)
            soundEngine.play(UiSoundEffect.SUCCESS)
            _snackbar.value = "Payment record updated to $status"
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
