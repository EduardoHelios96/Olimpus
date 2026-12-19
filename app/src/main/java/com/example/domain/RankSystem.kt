package com.example.domain

import androidx.annotation.StringRes
import com.example.R

enum class JointRisk(@StringRes val labelRes: Int) {
    LOW(R.string.var_risk_low),
    MODERATE(R.string.var_risk_moderate),
    HIGH(R.string.var_risk_high)
}

enum class PushupVariant(
    val id: String,
    @StringRes val nameRes: Int,
    @StringRes val musclesRes: Int,
    @StringRes val formRes: Int,
    val jointRisk: JointRisk,
    val loadMultiplier: Double,
    val recommendedRestSec: Int,
    val minRankIndex: Int
) {
    INCLINE(
        id = "INCLINE",
        nameRes = R.string.var_incline,
        musclesRes = R.string.var_muscles_incline,
        formRes = R.string.var_form_incline,
        jointRisk = JointRisk.LOW,
        loadMultiplier = 0.72,
        recommendedRestSec = 60,
        minRankIndex = 0
    ),
    STANDARD(
        id = "STANDARD",
        nameRes = R.string.var_standard,
        musclesRes = R.string.var_muscles_standard,
        formRes = R.string.var_form_standard,
        jointRisk = JointRisk.LOW,
        loadMultiplier = 1.0,
        recommendedRestSec = 75,
        minRankIndex = 0
    ),
    DECLINE(
        id = "DECLINE",
        nameRes = R.string.var_decline,
        musclesRes = R.string.var_muscles_decline,
        formRes = R.string.var_form_decline,
        jointRisk = JointRisk.MODERATE,
        loadMultiplier = 1.28,
        recommendedRestSec = 90,
        minRankIndex = 1
    ),
    DIAMOND(
        id = "DIAMOND",
        nameRes = R.string.var_diamond,
        musclesRes = R.string.var_muscles_diamond,
        formRes = R.string.var_form_diamond,
        jointRisk = JointRisk.MODERATE,
        loadMultiplier = 1.35,
        recommendedRestSec = 90,
        minRankIndex = 2
    ),
    ARCHER(
        id = "ARCHER",
        nameRes = R.string.var_archer,
        musclesRes = R.string.var_muscles_archer,
        formRes = R.string.var_form_archer,
        jointRisk = JointRisk.HIGH,
        loadMultiplier = 1.75,
        recommendedRestSec = 105,
        minRankIndex = 4
    ),
    PLYOMETRIC(
        id = "PLYOMETRIC",
        nameRes = R.string.var_plyometric,
        musclesRes = R.string.var_muscles_plyometric,
        formRes = R.string.var_form_plyometric,
        jointRisk = JointRisk.HIGH,
        loadMultiplier = 1.90,
        recommendedRestSec = 120,
        minRankIndex = 5
    );

    companion object {
        fun fromId(raw: String?): PushupVariant =
            entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: STANDARD
    }
}

data class RankTier(
    val index: Int,
    val minLevel: Int,
    val maxLevel: Int,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    val symbol: String
)

object RankSystem {
    val tiers: List<RankTier> = listOf(
        RankTier(0, 1, 5, R.string.rank_0, R.string.rank_desc_0, "I"),
        RankTier(1, 6, 12, R.string.rank_1, R.string.rank_desc_1, "II"),
        RankTier(2, 13, 20, R.string.rank_2, R.string.rank_desc_2, "III"),
        RankTier(3, 21, 30, R.string.rank_3, R.string.rank_desc_3, "IV"),
        RankTier(4, 31, 45, R.string.rank_4, R.string.rank_desc_4, "V"),
        RankTier(5, 46, 60, R.string.rank_5, R.string.rank_desc_5, "VI"),
        RankTier(6, 61, 75, R.string.rank_6, R.string.rank_desc_6, "VII"),
        RankTier(7, 76, 88, R.string.rank_7, R.string.rank_desc_7, "VIII"),
        RankTier(8, 89, 98, R.string.rank_8, R.string.rank_desc_8, "IX"),
        RankTier(9, 99, 999, R.string.rank_9, R.string.rank_desc_9, "Ω")
    )

    fun tierForLevel(level: Int): RankTier {
        val safe = level.coerceAtLeast(1)
        return tiers.firstOrNull { safe in it.minLevel..it.maxLevel } ?: tiers.last()
    }

    fun tierByIndex(index: Int): RankTier =
        tiers.getOrElse(index.coerceIn(0, tiers.lastIndex)) { tiers.first() }
}
