package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.PushupVariant
import com.example.domain.RankEngine
import com.example.domain.RankSystem
import com.example.domain.RecoveryStatus
import com.example.ui.components.AttributeRadarChart
import com.example.ui.components.MarbleCard
import com.example.ui.components.MeanderDivider
import com.example.ui.components.MonoStatTile
import com.example.ui.components.RankMedallion
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.AgedBronze
import com.example.ui.theme.DarkMarbleBorder
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.Ivory
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MarbleMuted
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OlympicGold
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.PenaltyCrimsonDark
import com.example.ui.viewmodel.OlymposDashboardState

@Composable
fun TemploScreen(
    state: OlymposDashboardState,
    onEnterArena: () -> Unit,
    onOpenCodex: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tier = RankSystem.tierForLevel(state.profile.level)
    val xpInto = RankEngine.xpIntoCurrentLevel(state.profile.totalXp, state.profile.level)
    val xpNeeded = RankEngine.xpRequiredForLevel(state.profile.level)
    val questDone = state.todayReps >= state.dailyTarget
    val focusVariant = PushupVariant.fromId(state.profile.preferredVariant)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(6.dp)) }

            // Hero Temple Banner with Current Rank
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.4f)),
                    color = Obsidian,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_temple_hero),
                            contentDescription = stringResource(R.string.nav_temple),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Obsidian.copy(alpha = 0.55f),
                                            Obsidian.copy(alpha = 0.86f),
                                            Obsidian.copy(alpha = 0.96f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.temple_greeting, state.profile.warriorName.uppercase()),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OlympicGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(tier.nameRes),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = Ivory
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(R.string.temple_level_format, state.profile.level),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = AgedBronze
                                    )
                                }
                                RankMedallion(symbol = tier.symbol, accentColor = OlympicGold)
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(tier.descRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ivory.copy(alpha = 0.82f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.temple_xp_format, xpInto, xpNeeded),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OlympicGold
                                )
                                Text(
                                    text = "${((xpInto.toFloat() / xpNeeded.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MarbleMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            XpProgressBar(current = xpInto, target = xpNeeded)
                        }
                    }
                }
            }

            // Key Stat Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MonoStatTile(
                        label = stringResource(R.string.temple_streak_label),
                        value = stringResource(R.string.temple_streak_days, state.profile.streakDays),
                        accent = AgedBronze,
                        modifier = Modifier.weight(1f)
                    )
                    MonoStatTile(
                        label = stringResource(R.string.temple_weekly_label),
                        value = state.weeklyReps.toString(),
                        accent = OlympicGold,
                        modifier = Modifier.weight(1f)
                    )
                    MonoStatTile(
                        label = stringResource(R.string.temple_total_label),
                        value = state.lifetimeReps.toString(),
                        accent = Ivory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Active Redemption Quest (Solo Leveling Penalty)
            if (state.profile.redemptionActive) {
                item {
                    MarbleCard(
                        borderColor = PenaltyCrimson,
                        backgroundColor = PenaltyCrimsonDark.copy(alpha = 0.72f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redemption_quest_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = stringResource(R.string.temple_redemption_quest),
                                tint = PenaltyCrimson,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.temple_redemption_quest),
                                style = MaterialTheme.typography.titleSmall,
                                color = Ivory
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                R.string.temple_redemption_reward,
                                state.profile.penaltyLevelsLost.coerceAtLeast(1),
                                state.dailyQuestBonusXp
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ivory.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.temple_quest_progress,
                                    state.profile.redemptionProgressReps,
                                    state.profile.redemptionTargetReps
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = Ivory
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        XpProgressBar(
                            current = state.profile.redemptionProgressReps,
                            target = state.profile.redemptionTargetReps.coerceAtLeast(1),
                            barColor = PenaltyCrimson
                        )
                    }
                }
            }

            // Active Daily Mission Card
            item {
                val missionAccent = if (questDone) EmeraldVictory else OlympicGold
                MarbleCard(
                    borderColor = missionAccent.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_mission_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (questDone) Icons.Default.CheckCircle else Icons.Default.LocalFireDepartment,
                                contentDescription = stringResource(R.string.temple_daily_quest),
                                tint = missionAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.temple_daily_quest),
                                style = MaterialTheme.typography.titleSmall,
                                color = missionAccent
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = missionAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (questDone) stringResource(R.string.temple_quest_done)
                                else stringResource(R.string.temple_quest_progress, state.todayReps, state.dailyTarget),
                                style = MaterialTheme.typography.labelSmall,
                                color = missionAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    XpProgressBar(
                        current = state.todayReps,
                        target = state.dailyTarget,
                        barColor = missionAccent
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.temple_quest_reward, state.dailyQuestBonusXp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ivory
                        )
                        Text(
                            text = stringResource(R.string.temple_focus_variant, stringResource(focusVariant.nameRes)),
                            style = MaterialTheme.typography.labelSmall,
                            color = AgedBronze
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onEnterArena,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OlympicGold,
                                contentColor = Obsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("temple_enter_arena_btn")
                        ) {
                            Text(
                                text = stringResource(R.string.temple_start_arena),
                                style = MaterialTheme.typography.labelLarge,
                                color = Obsidian,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Obsidian,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenCodex,
                            border = BorderStroke(1.dp, DarkMarbleBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("temple_codex_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = Ivory,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.history_tab_codex),
                                style = MaterialTheme.typography.labelLarge,
                                color = Ivory,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Recovery / Overtraining Banner
            item {
                val isWarn = state.recoveryStatus == RecoveryStatus.OVERTRAINING_WARNING
                val color = when (state.recoveryStatus) {
                    RecoveryStatus.OVERTRAINING_WARNING -> PenaltyCrimson
                    RecoveryStatus.PEAK_READY -> OlympicGold
                    RecoveryStatus.OPTIMAL -> EmeraldVictory
                }
                val titleRes = when (state.recoveryStatus) {
                    RecoveryStatus.OVERTRAINING_WARNING -> R.string.temple_recovery_warn
                    RecoveryStatus.PEAK_READY -> R.string.temple_recovery_rest
                    RecoveryStatus.OPTIMAL -> R.string.temple_recovery_ok
                }
                val descRes = when (state.recoveryStatus) {
                    RecoveryStatus.OVERTRAINING_WARNING -> R.string.temple_recovery_warn_desc
                    else -> R.string.temple_recovery_ok_desc
                }
                MarbleCard(borderColor = color.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isWarn) Icons.Default.Warning else Icons.Default.Bolt,
                            contentDescription = stringResource(titleRes),
                            tint = color,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = color
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(descRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MarbleMuted
                    )
                }
            }

            // 4-Attribute Radar Chart
            item {
                MarbleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.temple_attributes_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = OlympicGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AttributeRadarChart(
                        attributes = state.attributes,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item { MeanderDivider() }

            // 10-Tier Ascension Ladder
            item {
                MarbleCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.temple_rank_ladder_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = OlympicGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RankSystem.tiers.forEach { t ->
                            val isCurrent = t.index == tier.index
                            val isUnlocked = t.index <= tier.index
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isCurrent) OlympicGold.copy(alpha = 0.14f)
                                        else Obsidian.copy(alpha = 0.5f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = t.symbol,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isUnlocked) OlympicGold else MarbleMuted,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.width(48.dp)
                                )
                                Text(
                                    text = stringResource(t.nameRes),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isUnlocked) Ivory else MarbleMuted,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (t.maxLevel > 200) "${t.minLevel}+" else "${t.minLevel}–${t.maxLevel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isCurrent) OlympicGold else MarbleMuted
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}
