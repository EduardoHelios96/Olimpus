package com.example.ui.viewmodel

import android.net.Uri
import com.example.core.OlymposPreferences
import com.example.data.local.ProgressPhoto
import com.example.data.local.PushupSession
import com.example.data.local.RankChangeLog
import com.example.data.local.UserProfile
import com.example.domain.AthleteAttributes
import com.example.domain.PushupVariant
import com.example.domain.RecoveryStatus

enum class AppDestination {
    TEMPLE, ARENA, GALLERY, HISTORY, SETTINGS
}

enum class ArenaMode {
    TOUCH, PROXIMITY, MANUAL
}

enum class CadencePhase {
    IDLE, DOWN, HOLD, UP
}

enum class SystemBannerTone {
    GOLD, VICTORY, PENALTY, INFO
}

data class SystemBanner(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val tone: SystemBannerTone
)

data class ArenaState(
    val mode: ArenaMode = ArenaMode.TOUCH,
    val selectedVariant: PushupVariant = PushupVariant.STANDARD,
    val currentSetReps: Int = 0,
    val manualRepsInput: Int = 15,
    val restSecondsRemaining: Int = 0,
    val restTotalSeconds: Int = 75,
    val restRunning: Boolean = false,
    val restFinishedFlash: Boolean = false,
    val cadenceRunning: Boolean = false,
    val cadencePhase: CadencePhase = CadencePhase.IDLE,
    val proximityNear: Boolean = false,
    val setElapsedSeconds: Int = 0,
    val warmupChecked: Set<Int> = emptySet()
)

data class ExportUiState(
    val uri: Uri? = null,
    val mimeType: String = "application/json",
    val formatLabel: String = "JSON",
    val error: String? = null
)

data class OlymposDashboardState(
    val initialized: Boolean = false,
    val prefs: OlymposPreferences = OlymposPreferences(),
    val profile: UserProfile = UserProfile(),
    val sessions: List<PushupSession> = emptyList(),
    val photos: List<ProgressPhoto> = emptyList(),
    val rankLogs: List<RankChangeLog> = emptyList(),
    val todayReps: Int = 0,
    val weeklyReps: Int = 0,
    val lifetimeReps: Int = 0,
    val dailyTarget: Int = 30,
    val dailyQuestBonusXp: Int = 100,
    val bestSingleSet: Int = 0,
    val bestDailyVolume: Int = 0,
    val recoveryStatus: RecoveryStatus = RecoveryStatus.OPTIMAL,
    val attributes: AthleteAttributes = AthleteAttributes(12, 12, 20, 12)
)
