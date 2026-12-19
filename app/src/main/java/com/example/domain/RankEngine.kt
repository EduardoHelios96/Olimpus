package com.example.domain

import com.example.data.local.PushupSession
import com.example.data.local.UserProfile
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.pow
import kotlin.math.roundToInt

enum class RecoveryStatus {
    OPTIMAL,
    PEAK_READY,
    OVERTRAINING_WARNING
}

data class AthleteAttributes(
    val strength: Int,   // 1..100 driven by variant leverage & max single set
    val endurance: Int,  // 1..100 driven by 7d/28d effective volume
    val technique: Int,  // 1..100 driven by tempo cadence compliance
    val discipline: Int  // 1..100 driven by streak & quest adherence
)

data class SetEvaluation(
    val xpEarned: Int,
    val newTotalXp: Long,
    val oldLevel: Int,
    val newLevel: Int,
    val leveledUp: Boolean,
    val rankChanged: Boolean,
    val dailyQuestJustCompleted: Boolean,
    val dailyQuestBonusXp: Int,
    val redemptionJustCompleted: Boolean,
    val restoredLevels: Int
)

data class PenaltyResult(
    val applied: Boolean,
    val levelsLost: Int,
    val oldLevel: Int,
    val newLevel: Int,
    val redemptionTargetReps: Int,
    val reason: String
)

object RankEngine {

    /**
     * Progressive XP threshold per level: ~100 * L^1.38
     * Rewards steady training across the 1..100+ ascension curve.
     */
    fun xpRequiredForLevel(level: Int): Int {
        val safe = level.coerceAtLeast(1)
        return (100.0 * safe.toDouble().pow(1.38)).roundToInt()
    }

    fun totalXpForLevelStart(level: Int): Long {
        if (level <= 1) return 0L
        var sum = 0L
        for (l in 1 until level) {
            sum += xpRequiredForLevel(l)
        }
        return sum
    }

    fun levelForTotalXp(totalXp: Long): Int {
        var level = 1
        var remaining = totalXp.coerceAtLeast(0L)
        while (level < 120) {
            val need = xpRequiredForLevel(level)
            if (remaining < need) break
            remaining -= need
            level++
        }
        return level
    }

    fun xpIntoCurrentLevel(totalXp: Long, level: Int): Int {
        val start = totalXpForLevelStart(level)
        return (totalXp - start).coerceAtLeast(0L).toInt()
    }

    /**
     * Calculates initial daily mission target using progressive overload:
     * Anchored to baseline max set (or level), rising gently ~5-8% per weekly cycle.
     */
    fun calculateDailyTarget(level: Int, baselineMaxSet: Int, streakDays: Int): Int {
        val safeBaseline = baselineMaxSet.coerceAtLeast(5)
        val overloadFactor = 1.0 + (streakDays.coerceAtMost(28) / 7) * 0.08
        val levelBase = 20 + (level * 2.2).roundToInt()
        val baselineTarget = (safeBaseline * 3.0 * overloadFactor).roundToInt()
        return maxOf(levelBase, baselineTarget).coerceIn(20, 350)
    }

    /**
     * Scientific XP formula for one push-up set:
     * base (2.4 XP/rep) * variant biomechanical load multiplier
     * * time-under-tension cadence factor (1.20 if 2-1-1 paced)
     * * consistency streak bonus (capped at +30%)
     * * anti-fatigue tapering (diminishing returns beyond 180% of daily target in a day)
     */
    fun calculateSetXp(
        reps: Int,
        variant: PushupVariant,
        cadenceUsed: Boolean,
        streakDays: Int,
        todayRepsBefore: Int,
        dailyTarget: Int
    ): Int {
        if (reps <= 0) return 0
        val basePerRep = 2.4
        val cadenceFactor = if (cadenceUsed) 1.20 else 1.0
        val streakFactor = 1.0 + (streakDays.coerceAtMost(15) * 0.02) // max 1.30x
        val overworkRatio = if (dailyTarget > 0) todayRepsBefore.toDouble() / dailyTarget else 0.0
        val fatigueFactor = when {
            overworkRatio >= 2.2 -> 0.55
            overworkRatio >= 1.8 -> 0.75
            else -> 1.0
        }
        val raw = reps * basePerRep * variant.loadMultiplier * cadenceFactor * streakFactor * fatigueFactor
        return raw.roundToInt().coerceAtLeast(1)
    }

    fun calculateDailyQuestBonusXp(dailyTarget: Int, level: Int): Int {
        return (60 + dailyTarget * 1.15 + level * 2.5).roundToInt()
    }

    fun evaluateCompletedSet(
        profile: UserProfile,
        reps: Int,
        variant: PushupVariant,
        cadenceUsed: Boolean,
        todayRepsBefore: Int,
        dailyTarget: Int
    ): SetEvaluation {
        val xpEarned = calculateSetXp(
            reps = reps,
            variant = variant,
            cadenceUsed = cadenceUsed,
            streakDays = profile.streakDays,
            todayRepsBefore = todayRepsBefore,
            dailyTarget = dailyTarget
        )

        val todayRepsAfter = todayRepsBefore + reps
        val questBonus = calculateDailyQuestBonusXp(dailyTarget, profile.level)
        val questJustCompleted = todayRepsBefore < dailyTarget && todayRepsAfter >= dailyTarget

        val redemptionActive = profile.redemptionActive && profile.redemptionTargetReps > 0
        val redemptionRepsAfter = profile.redemptionProgressReps + reps
        val redemptionJustCompleted = redemptionActive && redemptionRepsAfter >= profile.redemptionTargetReps

        val restoredLevels = if (redemptionJustCompleted) profile.penaltyLevelsLost.coerceAtLeast(1) else 0

        var newTotalXp = profile.totalXp + xpEarned + (if (questJustCompleted) questBonus else 0)
        var newLevel = levelForTotalXp(newTotalXp)

        if (redemptionJustCompleted) {
            val boostedLevel = (maxOf(profile.level, newLevel) + restoredLevels).coerceAtMost(120)
            val floorXp = totalXpForLevelStart(boostedLevel)
            if (newTotalXp < floorXp) newTotalXp = floorXp
            newLevel = maxOf(newLevel, boostedLevel)
        }

        val oldTier = RankSystem.tierForLevel(profile.level)
        val newTier = RankSystem.tierForLevel(newLevel)

        return SetEvaluation(
            xpEarned = xpEarned,
            newTotalXp = newTotalXp,
            oldLevel = profile.level,
            newLevel = newLevel,
            leveledUp = newLevel > profile.level,
            rankChanged = oldTier.index != newTier.index,
            dailyQuestJustCompleted = questJustCompleted,
            dailyQuestBonusXp = if (questJustCompleted) questBonus else 0,
            redemptionJustCompleted = redemptionJustCompleted,
            restoredLevels = restoredLevels
        )
    }

    /**
     * Checks whether the user missed yesterday (or more) without hitting the daily mission.
     * Applies a fairSolo-Leveling-inspired penalty (-1 to -3 levels) and activates a Redemption Quest.
     */
    fun checkMissedDayPenalty(
        profile: UserProfile,
        sessions: List<PushupSession>,
        nowMillis: Long = System.currentTimeMillis()
    ): PenaltyResult {
        val lastCheckDay = startOfDayMillis(profile.lastActiveDateMillis)
        val todayStart = startOfDayMillis(nowMillis)
        val daysElapsed = TimeUnit.MILLISECONDS.toDays(todayStart - lastCheckDay).toInt()

        if (daysElapsed < 2 || profile.level <= 1 || profile.redemptionActive) {
            return PenaltyResult(false, 0, profile.level, profile.level, 0, "")
        }

        val missedDays = (daysElapsed - 1).coerceAtLeast(1)
        val levelsLost = minOf(missedDays, 3, profile.level - 1)
        if (levelsLost <= 0) {
            return PenaltyResult(false, 0, profile.level, profile.level, 0, "")
        }

        val newLevel = (profile.level - levelsLost).coerceAtLeast(1)
        val dailyTarget = calculateDailyTarget(newLevel, profile.baselineMaxSet, 0)
        val redemptionReps = (dailyTarget * 1.25).roundToInt().coerceAtLeast(25)

        return PenaltyResult(
            applied = true,
            levelsLost = levelsLost,
            oldLevel = profile.level,
            newLevel = newLevel,
            redemptionTargetReps = redemptionReps,
            reason = "Missed $missedDays day(s) of the Daily Mission"
        )
    }

    /**
     * Acute/chronic 48h workload check for overtraining warning.
     */
    fun evaluateRecoveryStatus(
        sessions: List<PushupSession>,
        dailyTarget: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): RecoveryStatus {
        val fortyEightHoursAgo = nowMillis - TimeUnit.HOURS.toMillis(48)
        val recentVolume = sessions.filter { it.timestamp >= fortyEightHoursAgo }.sumOf { it.reps }
        val threshold = (dailyTarget * 1.8 * 2).roundToInt() // >180% over 2 days
        return when {
            recentVolume >= threshold && recentVolume >= 80 -> RecoveryStatus.OVERTRAINING_WARNING
            recentVolume <= (dailyTarget * 0.4).roundToInt() -> RecoveryStatus.PEAK_READY
            else -> RecoveryStatus.OPTIMAL
        }
    }

    fun calculateAttributes(
        profile: UserProfile,
        sessions: List<PushupSession>,
        nowMillis: Long = System.currentTimeMillis()
    ): AthleteAttributes {
        val twentyEightDaysAgo = nowMillis - TimeUnit.DAYS.toMillis(28)
        val recent = sessions.filter { it.timestamp >= twentyEightDaysAgo }

        // Strength: max single set + weighted variant multiplier
        val maxWeightedRep = recent.maxOfOrNull { s ->
            s.reps * PushupVariant.fromId(s.variantId).loadMultiplier
        } ?: profile.baselineMaxSet.toDouble()
        val strength = ((maxWeightedRep / 65.0) * 100.0).roundToInt().coerceIn(8, 100)

        // Endurance: 28-day effective volume
        val total28d = recent.sumOf { it.reps }
        val endurance = ((total28d / 2400.0) * 100.0).roundToInt().coerceIn(8, 100)

        // Technique: percentage of sessions logged with tempo cadence enabled
        val cadenceRate = if (recent.isEmpty()) 0.35 else {
            recent.count { it.cadenceUsed }.toDouble() / recent.size
        }
        val technique = (cadenceRate * 85.0 + 15.0).roundToInt().coerceIn(10, 100)

        // Discipline: streak days + active days in last 28 days
        val activeDays = recent.map { startOfDayMillis(it.timestamp) }.distinct().size
        val discipline = (profile.streakDays * 2.5 + activeDays * 2.2).roundToInt().coerceIn(8, 100)

        return AthleteAttributes(strength, endurance, technique, discipline)
    }

    fun computeStreak(
        sessions: List<PushupSession>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        if (sessions.isEmpty()) return 0
        val activeDays = sessions.map { startOfDayMillis(it.timestamp) }.toSet()
        val today = startOfDayMillis(nowMillis)
        val yesterday = today - TimeUnit.DAYS.toMillis(1)

        var cursor = when {
            activeDays.contains(today) -> today
            activeDays.contains(yesterday) -> yesterday
            else -> return 0
        }

        var streak = 0
        while (activeDays.contains(cursor)) {
            streak++
            cursor -= TimeUnit.DAYS.toMillis(1)
        }
        return streak
    }

    fun startOfDayMillis(millis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun dayBucketReps(
        sessions: List<PushupSession>,
        daysCount: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): List<Pair<Long, Int>> {
        val today = startOfDayMillis(nowMillis)
        val grouped = sessions.groupBy { startOfDayMillis(it.timestamp) }
            .mapValues { (_, list) -> list.sumOf { it.reps } }

        return (daysCount - 1 downTo 0).map { offset ->
            val day = today - TimeUnit.DAYS.toMillis(offset.toLong())
            day to (grouped[day] ?: 0)
        }
    }
}
