package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClipTypeOption
import com.example.data.EsportsCertificate
import com.example.data.GamerDnaRepository
import com.example.data.GameplayClip
import com.example.data.JourneyCurriculum
import com.example.data.JourneyMission
import com.example.data.MatchModeOption
import com.example.data.MissionSubmission
import com.example.data.PerformanceLog
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.data.friendlyErrorMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FeedbackMessage(
    val text: String,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class GamerDnaViewModel(
    private val repository: GamerDnaRepository,
    val currentUserId: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedback = MutableStateFlow<FeedbackMessage?>(null)
    val feedback: StateFlow<FeedbackMessage?> = _feedback.asStateFlow()

    private val _inspectedPlayerId = MutableStateFlow<String?>(null)
    val inspectedPlayerId: StateFlow<String?> = _inspectedPlayerId.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensurePlayerProfileExists()
            result.onFailure { err ->
                _feedback.value = FeedbackMessage(
                    friendlyErrorMessage(err, "Unable to initialize player profile."),
                    isError = true
                )
            }
            _isAdmin.value = repository.checkIsAdmin()
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(friendlyErrorMessage(rootError, "Failed to load $label")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val myProfileState: StateFlow<UiState<PlayerProfile?>> =
        repository.observePlayerProfile(currentUserId).toUiStateFlow("profile")

    val missionsState: StateFlow<UiState<List<JourneyMission>>> =
        repository.observeActiveMissions()
            .catch {
                emit(JourneyCurriculum.defaultMissions)
            }
            .toUiStateFlow("missions")

    val mySubmissionsState: StateFlow<UiState<List<MissionSubmission>>> =
        repository.observeMyMissionSubmissions().toUiStateFlow("mission submissions")

    val myPerformanceLogsState: StateFlow<UiState<List<PerformanceLog>>> =
        repository.observeMyPerformanceLogs().toUiStateFlow("performance logs")

    val publicPlayersState: StateFlow<UiState<List<PlayerProfile>>> =
        repository.observePublicPlayers().toUiStateFlow("leaderboard")

    val publicClipsState: StateFlow<UiState<List<GameplayClip>>> =
        repository.observePublicClips().toUiStateFlow("public clips")

    val myClipsState: StateFlow<UiState<List<GameplayClip>>> =
        repository.observeMyClips().toUiStateFlow("my clips")

    val myCertificateState: StateFlow<UiState<EsportsCertificate?>> =
        repository.observeCertificate(currentUserId).toUiStateFlow("certificate")

    val inspectedPlayerState: StateFlow<UiState<PlayerProfile?>> =
        _inspectedPlayerId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null)
            else repository.observePlayerProfile(id)
        }.toUiStateFlow("player details")

    // Admin streams only subscribe when _isAdmin is verified true
    val adminPlayersState: StateFlow<UiState<List<PlayerProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllPlayersAdmin() else flowOf(emptyList())
        }.toUiStateFlow("admin players")

    val adminSubmissionsState: StateFlow<UiState<List<MissionSubmission>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllMissionSubmissionsAdmin() else flowOf(emptyList())
        }.toUiStateFlow("admin mission queue")

    val adminPerformanceLogsState: StateFlow<UiState<List<PerformanceLog>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllPerformanceLogsAdmin() else flowOf(emptyList())
        }.toUiStateFlow("admin match evidence")

    val adminClipsState: StateFlow<UiState<List<GameplayClip>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllClipsAdmin() else flowOf(emptyList())
        }.toUiStateFlow("admin clips")

    val adminCertificatesState: StateFlow<UiState<List<EsportsCertificate>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllCertificatesAdmin() else flowOf(emptyList())
        }.toUiStateFlow("admin certificates")

    fun clearFeedback() {
        _feedback.value = null
    }

    fun inspectPlayer(playerId: String?) {
        _inspectedPlayerId.value = playerId
    }

    private fun runMutation(
        successMessage: String,
        action: suspend () -> Result<Unit>,
        onSuccessCallback: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = action()
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _feedback.value = FeedbackMessage(successMessage, isError = false)
                    onSuccessCallback()
                },
                onFailure = { error ->
                    _feedback.value = FeedbackMessage(
                        friendlyErrorMessage(error, "Action could not be completed."),
                        isError = true
                    )
                }
            )
        }
    }

    fun saveProfile(
        playerName: String,
        freeFireUid: String,
        bio: String,
        avatarData: String,
        bannerData: String,
        profilePublic: Boolean,
        uidVisible: Boolean,
        onDone: () -> Unit = {}
    ) = runMutation(
        successMessage = "Profile updated successfully.",
        action = {
            repository.updateOwnProfile(
                playerName = playerName,
                freeFireUid = freeFireUid,
                bio = bio,
                avatarData = avatarData,
                bannerData = bannerData,
                profilePublic = profilePublic,
                uidVisible = uidVisible
            )
        },
        onSuccessCallback = onDone
    )

    fun submitMission(
        playerName: String,
        mission: JourneyMission,
        proofSummary: String,
        screenshotData: String,
        videoLink: String,
        reportedKills: Long,
        reportedMatches: Long,
        reportedWins: Long,
        existingSubmission: MissionSubmission?,
        onDone: () -> Unit = {}
    ) = runMutation(
        successMessage = "Day ${mission.dayNumber} proof submitted for admin verification.",
        action = {
            repository.submitMissionProof(
                playerName = playerName,
                mission = mission,
                proofSummary = proofSummary,
                screenshotData = screenshotData,
                videoLink = videoLink,
                reportedKills = reportedKills,
                reportedMatches = reportedMatches,
                reportedWins = reportedWins,
                existingSubmission = existingSubmission
            )
        },
        onSuccessCallback = onDone
    )

    fun submitPerformanceEvidence(
        playerName: String,
        matchMode: MatchModeOption,
        eliminations: Long,
        deaths: Long,
        wonMatch: Boolean,
        damageDealt: Long,
        placement: Long,
        screenshotData: String,
        notes: String,
        onDone: () -> Unit = {}
    ) = runMutation(
        successMessage = "Match evidence submitted. Stats will update after admin verification.",
        action = {
            repository.submitPerformanceEvidence(
                playerName = playerName,
                matchMode = matchMode,
                eliminations = eliminations,
                deaths = deaths,
                wonMatch = wonMatch,
                damageDealt = damageDealt,
                placement = placement,
                screenshotData = screenshotData,
                notes = notes
            )
        },
        onSuccessCallback = onDone
    )

    fun uploadClip(
        playerName: String,
        title: String,
        description: String,
        clipType: ClipTypeOption,
        videoUrl: String,
        thumbnailData: String,
        eliminations: Long,
        matchMode: String,
        damageDealt: Long,
        clipPublic: Boolean,
        profileIsPublic: Boolean,
        onDone: () -> Unit = {}
    ) = runMutation(
        successMessage = "Gameplay clip added to gallery.",
        action = {
            repository.uploadClip(
                playerName = playerName,
                title = title,
                description = description,
                clipType = clipType,
                videoUrl = videoUrl,
                thumbnailData = thumbnailData,
                eliminations = eliminations,
                matchMode = matchMode,
                damageDealt = damageDealt,
                clipPublic = clipPublic,
                profileIsPublic = profileIsPublic
            )
        },
        onSuccessCallback = onDone
    )

    fun deleteClip(clipId: String) = runMutation(
        successMessage = "Clip removed.",
        action = { repository.deleteClip(clipId) }
    )

    // --- Admin Actions ---
    fun reviewMission(submission: MissionSubmission, approve: Boolean, note: String) = runMutation(
        successMessage = if (approve) "Mission Day ${submission.dayNumber} approved & player XP updated." else "Mission Day ${submission.dayNumber} rejected.",
        action = { repository.reviewMissionSubmission(submission, approve, note) }
    )

    fun reviewPerformanceLog(log: PerformanceLog, verify: Boolean, note: String) = runMutation(
        successMessage = if (verify) "Match verified & player statistics recalculated." else "Match evidence rejected.",
        action = { repository.reviewPerformanceLog(log, verify, note) }
    )

    fun toggleSuspendPlayer(player: PlayerProfile) = runMutation(
        successMessage = if (player.accountStatus == "SUSPENDED") "${player.playerName} reinstated." else "${player.playerName} suspended.",
        action = { repository.adminToggleSuspendPlayer(player) }
    )

    fun awardBadge(player: PlayerProfile, badgeName: String, onDone: () -> Unit = {}) = runMutation(
        successMessage = "Badge \"$badgeName\" awarded to ${player.playerName}.",
        action = { repository.adminAwardAchievementBadge(player, badgeName) },
        onSuccessCallback = onDone
    )

    fun adminUpdateVerifiedStats(
        player: PlayerProfile,
        totalElims: Long,
        totalMatches: Long,
        totalWins: Long,
        highestElims: Long,
        kdRatio: Double,
        consistencyScore: Double,
        verifiedDays: Long,
        onDone: () -> Unit = {}
    ) = runMutation(
        successMessage = "Verified stats & ranking updated for ${player.playerName}.",
        action = {
            repository.adminVerifyPlayerStatsDirectly(
                player = player,
                totalElims = totalElims,
                totalMatches = totalMatches,
                totalWins = totalWins,
                highestElims = highestElims,
                kdRatio = kdRatio,
                consistencyScore = consistencyScore,
                verifiedDays = verifiedDays
            )
        },
        onSuccessCallback = onDone
    )

    fun issueCertificate(player: PlayerProfile) = runMutation(
        successMessage = "Esports Journey Certificate issued for ${player.playerName}.",
        action = { repository.adminIssueCertificate(player) }
    )

    fun toggleRevokeCertificate(cert: EsportsCertificate) = runMutation(
        successMessage = if (cert.revoked) "Certificate restored." else "Certificate revoked.",
        action = { repository.adminToggleRevokeCertificate(cert) }
    )

    fun saveMissionDefinition(
        dayNumber: Long,
        phase: String,
        title: String,
        description: String,
        xpReward: Long,
        onDone: () -> Unit = {}
    ) = runMutation(
        successMessage = "Day $dayNumber mission updated.",
        action = { repository.adminSaveMission(dayNumber, phase, title, description, xpReward) },
        onSuccessCallback = onDone
    )

    companion object {
        private const val TAG = "GamerDnaVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
