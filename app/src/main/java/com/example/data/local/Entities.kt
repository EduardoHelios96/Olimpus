package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val warriorName: String = "Initiate",
    val level: Int = 1,
    val totalXp: Long = 0L,
    val streakDays: Int = 0,
    val baselineMaxSet: Int = 10,
    val lastActiveDateMillis: Long = System.currentTimeMillis(),
    val preferredVariant: String = "STANDARD",
    val redemptionActive: Boolean = false,
    val redemptionTargetReps: Int = 0,
    val redemptionProgressReps: Int = 0,
    val penaltyLevelsLost: Int = 0
)

@Entity(tableName = "pushup_sessions")
data class PushupSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val reps: Int,
    val variantId: String,
    val cadenceUsed: Boolean,
    val xpEarned: Int,
    val inputMode: String // TOUCH | PROXIMITY | MANUAL
)

@Entity(tableName = "progress_photos")
data class ProgressPhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val imagePath: String,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val currentRankTitle: String,
    val level: Int,
    val streakDays: Int = 0,
    val totalPushupsAccumulated: Int,
    val dailyReps: Int,
    val note: String? = null
)

@Entity(tableName = "rank_change_logs")
data class RankChangeLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
    val changeType: String, // ASCEND | PENALTY | REDEMPTION
    val oldLevel: Int,
    val newLevel: Int,
    val reason: String
)
