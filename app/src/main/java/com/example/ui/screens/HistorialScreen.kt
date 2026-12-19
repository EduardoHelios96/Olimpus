package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.JointRisk
import com.example.domain.PushupVariant
import com.example.domain.RankEngine
import com.example.ui.components.MarbleCard
import com.example.ui.components.MeanderDivider
import com.example.ui.components.MonoStatTile
import com.example.ui.theme.AgedBronze
import com.example.ui.theme.DarkMarble
import com.example.ui.theme.DarkMarbleBorder
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.Ivory
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MarbleMuted
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OlympicGold
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.viewmodel.OlymposDashboardState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HistorialScreen(
    dashboard: OlymposDashboardState,
    initialTab: Int = 0,
    onDeleteSession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var chartDays by remember { mutableIntStateOf(7) }
    val dateFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    var expandedPhysIds by remember { mutableStateOf(setOf("biomechanics")) }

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

            item {
                Column {
                    Text(
                        text = when (selectedTab) {
                            1 -> stringResource(R.string.library_title)
                            2 -> stringResource(R.string.phys_atlas_title)
                            else -> stringResource(R.string.history_title)
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = Ivory
                    )
                    Text(
                        text = when (selectedTab) {
                            1 -> stringResource(R.string.library_subtitle)
                            2 -> stringResource(R.string.phys_atlas_subtitle)
                            else -> stringResource(R.string.history_subtitle)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MarbleMuted
                    )
                }
            }

            // Tab Switcher: Analytics vs Variants vs Physiology Atlas
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkMarble)
                        .border(1.dp, DarkMarbleBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HistoryTabButton(
                        label = stringResource(R.string.history_tab_stats),
                        selected = selectedTab == 0,
                        testTag = "history_tab_stats",
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    HistoryTabButton(
                        label = stringResource(R.string.history_tab_variants),
                        selected = selectedTab == 1,
                        testTag = "history_tab_codex",
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    HistoryTabButton(
                        label = stringResource(R.string.history_tab_physiology),
                        selected = selectedTab == 2,
                        testTag = "history_tab_physiology",
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (selectedTab == 0) {
                // Personal Records
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MonoStatTile(
                            label = stringResource(R.string.history_pr_set),
                            value = dashboard.bestSingleSet.toString(),
                            accent = OlympicGold,
                            modifier = Modifier.weight(1f)
                        )
                        MonoStatTile(
                            label = stringResource(R.string.history_pr_day),
                            value = dashboard.bestDailyVolume.toString(),
                            accent = AgedBronze,
                            modifier = Modifier.weight(1f)
                        )
                        MonoStatTile(
                            label = stringResource(R.string.history_sessions_count),
                            value = dashboard.sessions.size.toString(),
                            accent = Ivory,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Weekly / Monthly Bar Chart
                item {
                    val buckets = remember(dashboard.sessions, chartDays) {
                        RankEngine.dayBucketReps(dashboard.sessions, chartDays)
                    }
                    MarbleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HistoryTabButton(
                                label = stringResource(R.string.history_chart_7d),
                                selected = chartDays == 7,
                                testTag = "chart_7d_btn",
                                onClick = { chartDays = 7 },
                                modifier = Modifier.weight(1f)
                            )
                            HistoryTabButton(
                                label = stringResource(R.string.history_chart_30d),
                                selected = chartDays == 30,
                                testTag = "chart_30d_btn",
                                onClick = { chartDays = 30 },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        if (dashboard.sessions.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.history_chart_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MarbleMuted
                                )
                            }
                        } else {
                            VolumeBarChart(
                                values = buckets.map { it.second },
                                dailyTarget = dashboard.dailyTarget,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                            )
                        }
                    }
                }

                // 28-day Discipline Calendar Heatmap with day numbers and today's golden border
                item {
                    val heatBuckets = remember(dashboard.sessions) {
                        RankEngine.dayBucketReps(dashboard.sessions, 28)
                    }
                    val todayStart = remember { RankEngine.startOfDayMillis(System.currentTimeMillis()) }
                    val cal = remember { Calendar.getInstance() }
                    MarbleCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.history_calendar_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = OlympicGold
                            )
                            Text(
                                text = stringResource(R.string.calendar_legend_today),
                                style = MaterialTheme.typography.labelSmall,
                                color = MarbleMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            heatBuckets.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    week.forEach { (dayMillis, reps) ->
                                        cal.timeInMillis = dayMillis
                                        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
                                        val isToday = dayMillis == todayStart
                                        val intensity = when {
                                            reps <= 0 -> Obsidian
                                            reps < dashboard.dailyTarget / 2 -> AgedBronze.copy(alpha = 0.45f)
                                            reps < dashboard.dailyTarget -> AgedBronze
                                            else -> OlympicGold
                                        }
                                        val borderColor = if (isToday) OlympicGold else DarkMarbleBorder.copy(alpha = 0.6f)
                                        val borderWidth = if (isToday) 1.6.dp else 1.dp
                                        val numberColor = when {
                                            reps >= dashboard.dailyTarget -> Obsidian.copy(alpha = 0.72f)
                                            isToday -> OlympicGold
                                            else -> MarbleMuted.copy(alpha = 0.58f)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1.15f)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(intensity)
                                                .border(borderWidth, borderColor, RoundedCornerShape(7.dp))
                                                .padding(3.dp)
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = numberColor,
                                                modifier = Modifier.align(Alignment.TopStart)
                                            )
                                            if (reps > 0) {
                                                Text(
                                                    text = reps.toString(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (reps >= dashboard.dailyTarget) Obsidian else Ivory,
                                                    modifier = Modifier.align(Alignment.BottomEnd)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Rank & Level Change Log
                item {
                    Text(
                        text = stringResource(R.string.history_rank_log),
                        style = MaterialTheme.typography.titleSmall,
                        color = OlympicGold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                if (dashboard.rankLogs.isEmpty()) {
                    item {
                        MarbleCard(borderColor = DarkMarbleBorder, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.history_empty_rank_log),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MarbleMuted
                            )
                        }
                    }
                } else {
                    items(dashboard.rankLogs.take(20), key = { "log_${it.id}" }) { log ->
                        val isPenalty = log.changeType == "PENALTY" || log.newLevel < log.oldLevel
                        val accent = when (log.changeType) {
                            "PENALTY" -> PenaltyCrimson
                            "REDEMPTION" -> EmeraldVictory
                            else -> OlympicGold
                        }
                        val icon = when (log.changeType) {
                            "PENALTY" -> Icons.Default.ArrowDownward
                            "REDEMPTION" -> Icons.Default.Shield
                            else -> Icons.Default.ArrowUpward
                        }
                        val typeLabel = when (log.changeType) {
                            "PENALTY" -> stringResource(R.string.history_log_penalty)
                            "REDEMPTION" -> stringResource(R.string.history_log_redemption)
                            else -> stringResource(R.string.history_log_ascend)
                        }
                        MarbleCard(
                            borderColor = accent.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "$typeLabel • LVL ${log.oldLevel} → ${log.newLevel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isPenalty) PenaltyCrimson else accent
                                    )
                                    Text(
                                        text = "${log.reason} • ${dateFmt.format(Date(log.timestamp))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MarbleMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item { MeanderDivider() }

                // Recent Push-up Sets
                item {
                    Text(
                        text = stringResource(R.string.history_recent_sets),
                        style = MaterialTheme.typography.titleSmall,
                        color = OlympicGold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                if (dashboard.sessions.isEmpty()) {
                    item {
                        MarbleCard(borderColor = DarkMarbleBorder, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.history_empty_sets),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MarbleMuted
                            )
                        }
                    }
                } else {
                    items(dashboard.sessions.take(30), key = { "sess_${it.id}" }) { session ->
                        val variant = PushupVariant.fromId(session.variantId)
                        MarbleCard(
                            borderColor = DarkMarbleBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.history_reps_unit, session.reps),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = OlympicGold
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.history_set_meta,
                                            stringResource(variant.nameRes),
                                            session.xpEarned
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Ivory
                                    )
                                    Text(
                                        text = "${dateFmt.format(Date(session.timestamp))} • ${session.inputMode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MarbleMuted
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
                                    modifier = Modifier.testTag("delete_session_${session.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = stringResource(R.string.history_delete_set_cd),
                                        tint = MarbleMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                // Biomechanics Variant Codex
                items(PushupVariant.entries, key = { it.id }) { variant ->
                    val riskColor = when (variant.jointRisk) {
                        JointRisk.LOW -> EmeraldVictory
                        JointRisk.MODERATE -> OlympicGold
                        JointRisk.HIGH -> PenaltyCrimson
                    }
                    MarbleCard(
                        borderColor = OlympicGold.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(variant.nameRes),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Ivory
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = riskColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = stringResource(variant.jointRisk.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = riskColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.library_muscles_label).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = OlympicGold
                        )
                        Text(
                            text = stringResource(variant.musclesRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Ivory
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.library_form_label).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AgedBronze
                        )
                        Text(
                            text = stringResource(variant.formRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MarbleMuted
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.var_rec_reps, variant.loadMultiplier),
                                style = MaterialTheme.typography.labelMedium,
                                color = OlympicGold
                            )
                            Text(
                                text = stringResource(R.string.library_rest_label, variant.recommendedRestSec),
                                style = MaterialTheme.typography.labelMedium,
                                color = MarbleMuted
                            )
                        }
                    }
                }
            } else {
                // Human Physiology Atlas (5 evidence-based sections)
                physiologyAtlasItems(
                    expandedIds = expandedPhysIds,
                    onToggleSection = { id ->
                        expandedPhysIds = if (id in expandedPhysIds) {
                            expandedPhysIds - id
                        } else {
                            expandedPhysIds + id
                        }
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun VolumeBarChart(
    values: List<Int>,
    dailyTarget: Int,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(values.maxOrNull() ?: 1, dailyTarget, 10).toFloat()
    Canvas(modifier = modifier) {
        val count = values.size.coerceAtLeast(1)
        val gap = if (count > 14) 3.dp.toPx() else 8.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(4f)
        val targetY = size.height - (dailyTarget / maxVal) * size.height

        // Dashed target reference line
        drawLine(
            color = OlympicGold.copy(alpha = 0.4f),
            start = Offset(0f, targetY),
            end = Offset(size.width, targetY),
            strokeWidth = 2f
        )

        values.forEachIndexed { idx, v ->
            val barH = ((v / maxVal) * size.height).coerceAtLeast(if (v > 0) 6f else 2f)
            val x = idx * (barWidth + gap)
            val y = size.height - barH
            val color = when {
                v >= dailyTarget -> OlympicGold
                v > 0 -> AgedBronze
                else -> DarkMarbleBorder.copy(alpha = 0.5f)
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
    }
}

@Composable
private fun HistoryTabButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) OlympicGold else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Obsidian else MarbleMuted
            )
        }
    }
}
