package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.core.LocaleHelper
import com.example.core.OlymposPreferences
import com.example.core.PreferencesManager
import com.example.data.local.OlymposDatabase
import com.example.data.local.ProgressPhoto
import com.example.data.local.PushupSession
import com.example.data.local.RankChangeLog
import com.example.data.local.UserProfile
import com.example.data.repository.OlymposRepository
import com.example.domain.PushupVariant
import com.example.domain.RankEngine
import com.example.domain.RankSystem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class OlymposViewModel(application: Application) : AndroidViewModel(application) {

    private val db = OlymposDatabase.getInstance(application)
    private val repository = OlymposRepository(application, db.olymposDao())
    private val prefsManager = PreferencesManager(application)

    private val _currentDestination = MutableStateFlow(AppDestination.TEMPLE)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _arenaState = MutableStateFlow(ArenaState())
    val arenaState: StateFlow<ArenaState> = _arenaState.asStateFlow()

    private val _pendingPhotoPath = MutableStateFlow<String?>(null)
    val pendingPhotoPath: StateFlow<String?> = _pendingPhotoPath.asStateFlow()

    private val _bannerQueue = MutableStateFlow<SystemBanner?>(null)
    val banner: StateFlow<SystemBanner?> = _bannerQueue.asStateFlow()

    private val _exportState = MutableStateFlow<ExportUiState?>(null)
    val exportState: StateFlow<ExportUiState?> = _exportState.asStateFlow()

    private var restTimerJob: Job? = null
    private var cadenceJob: Job? = null
    private var setTimerJob: Job? = null
    private var bannerJob: Job? = null
    private var penaltyCheckedOnce = false

    val dashboardState: StateFlow<OlymposDashboardState> = combine(
        prefsManager.preferencesFlow,
        repository.profileFlow,
        repository.sessionsFlow,
        repository.photosFlow,
        repository.rankLogsFlow
    ) { prefs, profileOrNull, sessions, photos, logs ->
        val profile = profileOrNull ?: UserProfile()
        val now = System.currentTimeMillis()
        val todayStart = RankEngine.startOfDayMillis(now)
        val weekAgo = now - TimeUnit.DAYS.toMillis(7)

        val computedStreak = RankEngine.computeStreak(sessions, now)
        val effectiveStreak = if (sessions.isNotEmpty()) computedStreak else profile.streakDays
        val syncedProfile = profile.copy(streakDays = effectiveStreak)

        val todayReps = sessions.filter { it.timestamp >= todayStart }.sumOf { it.reps }
        val weeklyReps = sessions.filter { it.timestamp >= weekAgo }.sumOf { it.reps }
        val lifetimeReps = sessions.sumOf { it.reps }
        val dailyTarget = RankEngine.calculateDailyTarget(
            level = syncedProfile.level,
            baselineMaxSet = syncedProfile.baselineMaxSet,
            streakDays = syncedProfile.streakDays
        )
        val dailyQuestBonusXp = RankEngine.calculateDailyQuestBonusXp(dailyTarget, syncedProfile.level)

        val bestSingleSet = sessions.maxOfOrNull { it.reps } ?: 0
        val bestDailyVolume = sessions
            .groupBy { RankEngine.startOfDayMillis(it.timestamp) }
            .values
            .maxOfOrNull { list -> list.sumOf { it.reps } } ?: 0

        val recoveryStatus = RankEngine.evaluateRecoveryStatus(sessions, dailyTarget, now)
        val attributes = RankEngine.calculateAttributes(syncedProfile, sessions, now)

        OlymposDashboardState(
            initialized = true,
            prefs = prefs,
            profile = syncedProfile,
            sessions = sessions,
            photos = photos,
            rankLogs = logs,
            todayReps = todayReps,
            weeklyReps = weeklyReps,
            lifetimeReps = lifetimeReps,
            dailyTarget = dailyTarget,
            dailyQuestBonusXp = dailyQuestBonusXp,
            bestSingleSet = bestSingleSet,
            bestDailyVolume = bestDailyVolume,
            recoveryStatus = recoveryStatus,
            attributes = attributes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OlymposDashboardState()
    )

    init {
        viewModelScope.launch {
            val prefs = prefsManager.preferencesFlow.first()
            if (prefs.onboardingCompleted && !penaltyCheckedOnce) {
                penaltyCheckedOnce = true
                checkAndApplyPenalty(silentIfNone = true)
            }
        }
    }

    private fun localizedContext(langCode: String) =
        LocaleHelper.wrapContext(getApplication(), langCode)

    fun showBanner(message: String, tone: SystemBannerTone = SystemBannerTone.GOLD) {
        bannerJob?.cancel()
        _bannerQueue.value = SystemBanner(message = message, tone = tone)
        bannerJob = viewModelScope.launch {
            delay(4_200L)
            _bannerQueue.value = null
        }
    }

    fun dismissBanner() {
        bannerJob?.cancel()
        _bannerQueue.value = null
    }

    fun navigateTo(dest: AppDestination) {
        _currentDestination.value = dest
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            prefsManager.setLanguage(code)
        }
    }

    fun completeOnboarding(rawName: String, baselineMaxSet: Int) {
        viewModelScope.launch {
            val prefs = prefsManager.preferencesFlow.first()
            val ctx = localizedContext(prefs.languageCode)
            val safeName = rawName.trim().ifEmpty { ctx.getString(R.string.onboarding_default_name) }
            val profile = UserProfile(
                id = 1,
                warriorName = safeName,
                level = 1,
                totalXp = 0L,
                streakDays = 0,
                baselineMaxSet = baselineMaxSet.coerceIn(5, 150),
                lastActiveDateMillis = System.currentTimeMillis()
            )
            repository.upsertProfile(profile)
            prefsManager.setOnboardingCompleted(true)
            showBanner(ctx.getString(R.string.onboarding_system_tag), SystemBannerTone.GOLD)
        }
    }

    fun updateWarriorName(newName: String) {
        viewModelScope.launch {
            val current = repository.getProfileOnce() ?: UserProfile()
            val clean = newName.trim()
            if (clean.isEmpty()) return@launch
            repository.updateProfile(current.copy(warriorName = clean))
            val ctx = localizedContext(dashboardState.value.prefs.languageCode)
            showBanner(ctx.getString(R.string.settings_name_saved), SystemBannerTone.INFO)
        }
    }

    fun updateDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch {
            prefsManager.setDefaultRestSeconds(seconds)
            _arenaState.update { it.copy(restTotalSeconds = seconds.coerceIn(60, 120)) }
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsManager.setHapticsEnabled(enabled) }
    }

    fun setCadenceEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsManager.setCadenceEnabled(enabled) }
    }

    // --- Arena Controls ---
    fun setArenaMode(mode: ArenaMode) {
        _arenaState.update { it.copy(mode = mode) }
    }

    fun selectVariant(variant: PushupVariant) {
        val defaultRest = variant.recommendedRestSec.coerceIn(60, 120)
        _arenaState.update {
            it.copy(
                selectedVariant = variant,
                restTotalSeconds = defaultRest
            )
        }
    }

    private fun ensureSetTimerRunning() {
        if (setTimerJob?.isActive == true) return
        setTimerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _arenaState.update { it.copy(setElapsedSeconds = it.setElapsedSeconds + 1) }
            }
        }
    }

    private fun stopAndResetSetTimer() {
        setTimerJob?.cancel()
        setTimerJob = null
        _arenaState.update { it.copy(setElapsedSeconds = 0) }
    }

    fun toggleWarmupStep(index: Int) {
        _arenaState.update { state ->
            val next = if (index in state.warmupChecked) {
                state.warmupChecked - index
            } else {
                state.warmupChecked + index
            }
            state.copy(warmupChecked = next)
        }
    }

    fun incrementArenaRep() {
        _arenaState.update { it.copy(currentSetReps = it.currentSetReps + 1) }
        ensureSetTimerRunning()
    }

    fun decrementArenaRep() {
        val next = (_arenaState.value.currentSetReps - 1).coerceAtLeast(0)
        _arenaState.update { it.copy(currentSetReps = next) }
        if (next == 0) stopAndResetSetTimer()
    }

    fun resetArenaSet() {
        _arenaState.update { it.copy(currentSetReps = 0) }
        stopAndResetSetTimer()
    }

    fun updateManualReps(reps: Int) {
        _arenaState.update { it.copy(manualRepsInput = reps.coerceIn(1, 300)) }
    }

    fun setProximityNear(isNear: Boolean) {
        val wasNear = _arenaState.value.proximityNear
        _arenaState.update { it.copy(proximityNear = isNear) }
        if (isNear && !wasNear && _arenaState.value.mode == ArenaMode.PROXIMITY) {
            incrementArenaRep()
        }
    }

    fun logCurrentArenaSet(overrideReps: Int? = null) {
        val state = _arenaState.value
        val reps = (overrideReps ?: state.currentSetReps).coerceAtLeast(0)
        if (reps <= 0) return

        viewModelScope.launch {
            val snap = dashboardState.value
            val ctx = localizedContext(snap.prefs.languageCode)
            val profile = repository.getProfileOnce() ?: UserProfile()
            val cadenceActive = snap.prefs.cadenceEnabled || state.cadenceRunning
            val evaluation = RankEngine.evaluateCompletedSet(
                profile = profile.copy(streakDays = snap.profile.streakDays),
                reps = reps,
                variant = state.selectedVariant,
                cadenceUsed = cadenceActive,
                todayRepsBefore = snap.todayReps,
                dailyTarget = snap.dailyTarget
            )

            repository.insertSession(
                PushupSession(
                    timestamp = System.currentTimeMillis(),
                    reps = reps,
                    variantId = state.selectedVariant.id,
                    cadenceUsed = cadenceActive,
                    xpEarned = evaluation.xpEarned,
                    inputMode = state.mode.name
                )
            )

            val allSessions = repository.getAllSessionsOnce()
            val newStreak = RankEngine.computeStreak(allSessions)

            val updatedProfile = profile.copy(
                level = evaluation.newLevel,
                totalXp = evaluation.newTotalXp,
                streakDays = newStreak,
                lastActiveDateMillis = System.currentTimeMillis(),
                redemptionProgressReps = if (profile.redemptionActive) {
                    if (evaluation.redemptionJustCompleted) 0 else profile.redemptionProgressReps + reps
                } else 0,
                redemptionActive = if (evaluation.redemptionJustCompleted) false else profile.redemptionActive,
                penaltyLevelsLost = if (evaluation.redemptionJustCompleted) 0 else profile.penaltyLevelsLost
            )
            repository.updateProfile(updatedProfile)

            if (evaluation.redemptionJustCompleted) {
                repository.insertRankLog(
                    RankChangeLog(
                        changeType = "REDEMPTION",
                        oldLevel = evaluation.oldLevel,
                        newLevel = evaluation.newLevel,
                        reason = ctx.getString(R.string.temple_redemption_quest)
                    )
                )
                showBanner(
                    ctx.getString(R.string.arena_redemption_complete_msg, evaluation.newLevel),
                    SystemBannerTone.VICTORY
                )
            } else if (evaluation.leveledUp) {
                val tierName = ctx.getString(RankSystem.tierForLevel(evaluation.newLevel).nameRes)
                repository.insertRankLog(
                    RankChangeLog(
                        changeType = "ASCEND",
                        oldLevel = evaluation.oldLevel,
                        newLevel = evaluation.newLevel,
                        reason = tierName
                    )
                )
                showBanner(
                    ctx.getString(R.string.arena_level_up_msg, evaluation.newLevel, tierName),
                    SystemBannerTone.VICTORY
                )
            } else if (evaluation.dailyQuestJustCompleted) {
                showBanner(
                    ctx.getString(R.string.arena_quest_complete_msg, evaluation.dailyQuestBonusXp),
                    SystemBannerTone.VICTORY
                )
            } else {
                val variantName = ctx.getString(state.selectedVariant.nameRes)
                showBanner(
                    ctx.getString(R.string.arena_set_saved_msg, reps, variantName, evaluation.xpEarned),
                    SystemBannerTone.GOLD
                )
            }

            _arenaState.update { it.copy(currentSetReps = 0) }
            stopAndResetSetTimer()
            startRestTimer(state.selectedVariant.recommendedRestSec.coerceIn(60, 120))
        }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            repository.deleteSessionById(id)
        }
    }

    fun startRestTimer(seconds: Int = _arenaState.value.restTotalSeconds) {
        restTimerJob?.cancel()
        val safeSec = seconds.coerceIn(30, 180)
        _arenaState.update {
            it.copy(
                restTotalSeconds = safeSec,
                restSecondsRemaining = safeSec,
                restRunning = true,
                restFinishedFlash = false
            )
        }
        restTimerJob = viewModelScope.launch {
            var remaining = safeSec
            while (remaining > 0) {
                delay(1_000L)
                remaining--
                _arenaState.update { it.copy(restSecondsRemaining = remaining) }
            }
            _arenaState.update { it.copy(restRunning = false, restFinishedFlash = true) }
        }
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        _arenaState.update {
            it.copy(restRunning = false, restSecondsRemaining = 0, restFinishedFlash = false)
        }
    }

    fun toggleCadencePacer() {
        if (_arenaState.value.cadenceRunning) {
            cadenceJob?.cancel()
            _arenaState.update { it.copy(cadenceRunning = false, cadencePhase = CadencePhase.IDLE) }
        } else {
            _arenaState.update { it.copy(cadenceRunning = true) }
            cadenceJob = viewModelScope.launch {
                while (true) {
                    _arenaState.update { it.copy(cadencePhase = CadencePhase.DOWN) }
                    delay(2_000L)
                    _arenaState.update { it.copy(cadencePhase = CadencePhase.HOLD) }
                    delay(1_000L)
                    _arenaState.update { it.copy(cadencePhase = CadencePhase.UP) }
                    delay(1_000L)
                }
            }
        }
    }

    // --- Penalty System ---
    fun checkAndApplyPenalty(silentIfNone: Boolean = false) {
        viewModelScope.launch {
            val profile = repository.getProfileOnce() ?: return@launch
            val sessions = repository.getAllSessionsOnce()
            val penalty = RankEngine.checkMissedDayPenalty(profile, sessions)
            val ctx = localizedContext(dashboardState.value.prefs.languageCode)

            if (penalty.applied) {
                val floorXp = RankEngine.totalXpForLevelStart(penalty.newLevel)
                repository.updateProfile(
                    profile.copy(
                        level = penalty.newLevel,
                        totalXp = floorXp,
                        streakDays = 0,
                        lastActiveDateMillis = System.currentTimeMillis(),
                        redemptionActive = true,
                        redemptionTargetReps = penalty.redemptionTargetReps,
                        redemptionProgressReps = 0,
                        penaltyLevelsLost = penalty.levelsLost
                    )
                )
                repository.insertRankLog(
                    RankChangeLog(
                        changeType = "PENALTY",
                        oldLevel = penalty.oldLevel,
                        newLevel = penalty.newLevel,
                        reason = penalty.reason
                    )
                )
                val tierName = ctx.getString(RankSystem.tierForLevel(penalty.newLevel).nameRes)
                showBanner(
                    ctx.getString(R.string.temple_penalty_banner, penalty.levelsLost, tierName),
                    SystemBannerTone.PENALTY
                )
            } else if (!silentIfNone) {
                showBanner(ctx.getString(R.string.settings_sim_penalty_none), SystemBannerTone.INFO)
            }
        }
    }

    // --- Local Ascension Gallery (100% Offline) ---
    fun createCameraCaptureUri(): Uri = repository.createCameraTempUri()

    fun stageGalleryPhoto(uri: Uri) {
        viewModelScope.launch {
            val previousPending = _pendingPhotoPath.value
            val result = repository.savePrivatePhoto(uri)
            result.onSuccess { path ->
                if (previousPending != null && previousPending != path) {
                    repository.deletePhysicalFile(previousPending)
                }
                _pendingPhotoPath.value = path
            }.onFailure {
                val ctx = localizedContext(dashboardState.value.prefs.languageCode)
                showBanner(ctx.getString(R.string.gallery_save_error), SystemBannerTone.PENALTY)
            }
        }
    }

    fun discardPendingPhoto() {
        val pending = _pendingPhotoPath.value ?: return
        _pendingPhotoPath.value = null
        viewModelScope.launch {
            repository.deletePhysicalFile(pending)
        }
    }

    fun commitPendingPhoto(rawNote: String) {
        val path = _pendingPhotoPath.value
        val snap = dashboardState.value
        val ctx = localizedContext(snap.prefs.languageCode)
        if (path.isNullOrBlank()) {
            showBanner(ctx.getString(R.string.gallery_error_empty), SystemBannerTone.INFO)
            return
        }
        viewModelScope.launch {
            val tier = RankSystem.tierForLevel(snap.profile.level)
            val rankTitle = ctx.getString(tier.nameRes)
            val cleanNote = rawNote.trim().takeIf { it.isNotEmpty() }
            val photo = ProgressPhoto(
                imagePath = path,
                dateTimestamp = System.currentTimeMillis(),
                currentRankTitle = rankTitle,
                level = snap.profile.level,
                streakDays = snap.profile.streakDays,
                totalPushupsAccumulated = snap.lifetimeReps,
                dailyReps = snap.todayReps,
                note = cleanNote
            )
            repository.insertPhoto(photo)
            _pendingPhotoPath.value = null
            showBanner(
                ctx.getString(R.string.gallery_saved_banner, snap.profile.level),
                SystemBannerTone.VICTORY
            )
        }
    }

    fun updateProgressPhotoNote(photoId: Long, rawNote: String) {
        viewModelScope.launch {
            val clean = rawNote.trim().takeIf { it.isNotEmpty() }
            repository.updatePhotoNote(photoId, clean)
            val ctx = localizedContext(dashboardState.value.prefs.languageCode)
            showBanner(ctx.getString(R.string.gallery_note_updated), SystemBannerTone.INFO)
        }
    }

    fun deleteProgressPhoto(photo: ProgressPhoto) {
        viewModelScope.launch {
            repository.deleteProgressPhoto(photo)
            val ctx = localizedContext(dashboardState.value.prefs.languageCode)
            showBanner(ctx.getString(R.string.gallery_deleted_banner), SystemBannerTone.INFO)
        }
    }

    // --- Export & Reset ---
    fun exportBackup(format: String) {
        viewModelScope.launch {
            val ctx = localizedContext(dashboardState.value.prefs.languageCode)
            val result = repository.exportBackupFile(format)
            result.onSuccess { uri ->
                val label = format.uppercase()
                _exportState.value = ExportUiState(
                    uri = uri,
                    mimeType = if (label == "CSV") "text/csv" else "application/json",
                    formatLabel = label
                )
                showBanner(ctx.getString(R.string.settings_export_success, label), SystemBannerTone.INFO)
            }.onFailure { e ->
                _exportState.value = ExportUiState(error = e.localizedMessage ?: ctx.getString(R.string.settings_export_error))
                showBanner(ctx.getString(R.string.settings_export_error), SystemBannerTone.PENALTY)
            }
        }
    }

    fun exportBackupToUri(uri: Uri, format: String) {
        viewModelScope.launch {
            val ctx = localizedContext(dashboardState.value.prefs.languageCode)
            val label = format.uppercase()
            val result = repository.writeBackupToUri(uri, format)
            result.onSuccess {
                showBanner(ctx.getString(R.string.settings_saf_saved, label), SystemBannerTone.VICTORY)
            }.onFailure {
                showBanner(ctx.getString(R.string.settings_export_error), SystemBannerTone.PENALTY)
            }
        }
    }

    fun notifyExportCancelled() {
        val ctx = localizedContext(dashboardState.value.prefs.languageCode)
        showBanner(ctx.getString(R.string.settings_saf_cancelled), SystemBannerTone.INFO)
    }

    fun consumeExportState() {
        _exportState.value = null
    }

    fun eraseAllData() {
        viewModelScope.launch {
            repository.eraseAllLocalData()
            prefsManager.resetAll()
            _pendingPhotoPath.value = null
            _currentDestination.value = AppDestination.TEMPLE
        }
    }

    override fun onCleared() {
        restTimerJob?.cancel()
        cadenceJob?.cancel()
        setTimerJob?.cancel()
        bannerJob?.cancel()
        super.onCleared()
    }
}
