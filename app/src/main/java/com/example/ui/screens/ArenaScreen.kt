package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.PhysiologyData
import com.example.domain.PushupVariant
import com.example.domain.RankEngine
import com.example.ui.components.MarbleCard
import com.example.ui.theme.AgedBronze
import com.example.ui.theme.DarkMarble
import com.example.ui.theme.DarkMarbleBorder
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.Ivory
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MarbleMuted
import com.example.ui.theme.Obsidian
import com.example.ui.theme.OlympicGold
import com.example.ui.theme.OlympicGoldLight
import com.example.ui.theme.PenaltyCrimson
import com.example.ui.theme.SapphireSystem
import com.example.ui.viewmodel.ArenaMode
import com.example.ui.viewmodel.ArenaState
import com.example.ui.viewmodel.CadencePhase
import com.example.ui.viewmodel.OlymposDashboardState

@Composable
fun ArenaScreen(
    dashboard: OlymposDashboardState,
    arena: ArenaState,
    onModeChange: (ArenaMode) -> Unit,
    onVariantSelect: (PushupVariant) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetSet: () -> Unit,
    onManualRepsChange: (Int) -> Unit,
    onLogSet: (Int?) -> Unit,
    onProximityNear: (Boolean) -> Unit,
    onStartRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onToggleCadence: () -> Unit,
    onToggleWarmupStep: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var warmupExpanded by remember { mutableStateOf(false) }
    var livePhysExpanded by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val proximitySensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) }

    // Wire real hardware proximity sensor when Proximity mode is active
    DisposableEffect(arena.mode, proximitySensor) {
        if (arena.mode == ArenaMode.PROXIMITY && proximitySensor != null) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val distance = event?.values?.firstOrNull() ?: return
                    val isNear = distance < (proximitySensor.maximumRange.coerceAtMost(5f))
                    if (isNear && dashboard.prefs.hapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onProximityNear(isNear)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, proximitySensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        } else {
            onDispose { }
        }
    }

    val estReps = if (arena.mode == ArenaMode.MANUAL) arena.manualRepsInput else arena.currentSetReps
    val estXp = RankEngine.calculateSetXp(
        reps = estReps,
        variant = arena.selectedVariant,
        cadenceUsed = dashboard.prefs.cadenceEnabled || arena.cadenceRunning,
        streakDays = dashboard.profile.streakDays,
        todayRepsBefore = dashboard.todayReps,
        dailyTarget = dashboard.dailyTarget
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.arena_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Ivory
                    )
                    Text(
                        text = stringResource(R.string.arena_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MarbleMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DarkMarble,
                    border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = stringResource(R.string.arena_session_today, dashboard.todayReps, dashboard.dailyTarget),
                        style = MaterialTheme.typography.labelLarge,
                        color = OlympicGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Optional 3-Step Pre-Arena Warm-Up Checklist
            val warmupDone = arena.warmupChecked.size
            MarbleCard(
                borderColor = if (warmupDone == 3) EmeraldVictory.copy(alpha = 0.5f) else DarkMarbleBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .animateContentSize(tween(200))
                    .testTag("arena_warmup_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { warmupExpanded = !warmupExpanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (warmupDone == 3) Icons.Default.CheckCircle else Icons.Default.Bolt,
                            contentDescription = null,
                            tint = if (warmupDone == 3) EmeraldVictory else OlympicGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.warmup_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (warmupDone == 3) EmeraldVictory else OlympicGold
                            )
                            Text(
                                text = if (warmupDone == 3) stringResource(R.string.warmup_ready)
                                else stringResource(R.string.warmup_subtitle, warmupDone),
                                style = MaterialTheme.typography.labelSmall,
                                color = MarbleMuted
                            )
                        }
                    }
                    Icon(
                        imageVector = if (warmupExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MarbleMuted
                    )
                }
                AnimatedVisibility(
                    visible = warmupExpanded,
                    enter = expandVertically(tween(200)) + fadeIn(),
                    exit = shrinkVertically(tween(160)) + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PhysiologyData.warmupSteps.forEach { step ->
                            val checked = step.index in arena.warmupChecked
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleWarmupStep(step.index) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleWarmupStep(step.index) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = EmeraldVictory,
                                        uncheckedColor = MarbleMuted,
                                        checkmarkColor = Obsidian
                                    )
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(step.titleRes),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (checked) EmeraldVictory else Ivory
                                    )
                                    Text(
                                        text = stringResource(step.descRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MarbleMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 Counting Mode Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeSegmentButton(
                    label = stringResource(R.string.arena_mode_touch),
                    icon = Icons.Default.TouchApp,
                    selected = arena.mode == ArenaMode.TOUCH,
                    testTag = "arena_mode_touch",
                    onClick = { onModeChange(ArenaMode.TOUCH) },
                    modifier = Modifier.weight(1f)
                )
                ModeSegmentButton(
                    label = stringResource(R.string.arena_mode_proximity),
                    icon = Icons.Default.Sensors,
                    selected = arena.mode == ArenaMode.PROXIMITY,
                    testTag = "arena_mode_proximity",
                    onClick = { onModeChange(ArenaMode.PROXIMITY) },
                    modifier = Modifier.weight(1f)
                )
                ModeSegmentButton(
                    label = stringResource(R.string.arena_mode_manual),
                    icon = Icons.Default.Edit,
                    selected = arena.mode == ArenaMode.MANUAL,
                    testTag = "arena_mode_manual",
                    onClick = { onModeChange(ArenaMode.MANUAL) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Smooth LazyRow Variant Selector — zero truncated XP multipliers
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arena_variant_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(PushupVariant.entries, key = { it.id }) { variant ->
                    val selected = variant == arena.selectedVariant
                    FilterChip(
                        selected = selected,
                        onClick = { onVariantSelect(variant) },
                        label = {
                            Text(
                                text = "${stringResource(variant.nameRes)} ×${String.format("%.2f", variant.loadMultiplier)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Obsidian else Ivory,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OlympicGold,
                            containerColor = DarkMarble
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = DarkMarbleBorder,
                            selectedBorderColor = OlympicGold
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Main Counter Zone (switches by mode)
            when (arena.mode) {
                ArenaMode.TOUCH, ArenaMode.PROXIMITY -> {
                    val isProx = arena.mode == ArenaMode.PROXIMITY
                    val activePulse = isProx && arena.proximityNear
                    val ringColor by animateColorAsState(
                        targetValue = when {
                            activePulse -> EmeraldVictory
                            arena.cadenceRunning && arena.cadencePhase == CadencePhase.DOWN -> SapphireSystem
                            arena.cadenceRunning && arena.cadencePhase == CadencePhase.HOLD -> AgedBronze
                            arena.cadenceRunning && arena.cadencePhase == CadencePhase.UP -> EmeraldVictory
                            else -> OlympicGold
                        },
                        tween(250),
                        label = "ring_color"
                    )
                    val buttonScale by animateFloatAsState(
                        targetValue = if (activePulse) 0.94f else 1f,
                        tween(140),
                        label = "btn_scale"
                    )

                    MarbleCard(
                        borderColor = ringColor.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.arena_current_set),
                                style = MaterialTheme.typography.titleSmall,
                                color = MarbleMuted
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            // Floor-ready ergonomic huge touch target
                            Box(
                                modifier = Modifier
                                    .size(216.dp)
                                    .scale(buttonScale)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                ringColor.copy(alpha = 0.24f),
                                                DarkMarble,
                                                Obsidian
                                            )
                                        )
                                    )
                                    .border(3.dp, ringColor, CircleShape)
                                    .testTag("arena_counter_button")
                                    .clickable {
                                        if (dashboard.prefs.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        onIncrement()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = arena.currentSetReps.toString(),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 68.sp,
                                        color = Ivory
                                    )
                                    Text(
                                        text = if (isProx) {
                                            if (activePulse) stringResource(R.string.arena_prox_triggered)
                                            else stringResource(R.string.arena_prox_hint)
                                        } else {
                                            stringResource(R.string.arena_tap_hint)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ringColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            }

                            if (isProx && proximitySensor == null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(R.string.arena_prox_unavailable),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PenaltyCrimson,
                                    textAlign = TextAlign.Center
                                )
                            } else if (isProx) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.arena_prox_ready),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldVictory
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onDecrement,
                                    enabled = arena.currentSetReps > 0,
                                    border = BorderStroke(1.dp, DarkMarbleBorder),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(stringResource(R.string.arena_undo_rep), color = Ivory)
                                }
                                Text(
                                    text = stringResource(R.string.arena_xp_preview, estXp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OlympicGold
                                )
                                IconButton(
                                    onClick = onResetSet,
                                    enabled = arena.currentSetReps > 0
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = stringResource(R.string.arena_reset_set),
                                        tint = MarbleMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onLogSet(null) },
                                enabled = arena.currentSetReps > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OlympicGold,
                                    contentColor = Obsidian,
                                    disabledContainerColor = DarkMarbleBorder,
                                    disabledContentColor = MarbleMuted
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("arena_save_set_btn")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.arena_save_set),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                ArenaMode.MANUAL -> {
                    MarbleCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.arena_manual_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = OlympicGold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onManualRepsChange(arena.manualRepsInput - 1) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Obsidian)
                                    .border(1.dp, DarkMarbleBorder, CircleShape)
                                    .testTag("manual_dec_btn")
                            ) {
                                Icon(Icons.Default.Remove, stringResource(R.string.arena_decrease_rep), tint = OlympicGold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = arena.manualRepsInput.toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 52.sp,
                                    color = Ivory
                                )
                                Text(
                                    text = stringResource(R.string.arena_xp_preview, estXp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OlympicGold
                                )
                            }
                            IconButton(
                                onClick = { onManualRepsChange(arena.manualRepsInput + 1) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Obsidian)
                                    .border(1.dp, DarkMarbleBorder, CircleShape)
                                    .testTag("manual_inc_btn")
                            ) {
                                Icon(Icons.Default.Add, stringResource(R.string.arena_increase_rep), tint = OlympicGold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        // Quick preset chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(10, 15, 20, 30, 50).forEach { preset ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable { onManualRepsChange(preset) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (arena.manualRepsInput == preset) OlympicGold else Obsidian,
                                    border = BorderStroke(1.dp, if (arena.manualRepsInput == preset) OlympicGold else DarkMarbleBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "+$preset",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (arena.manualRepsInput == preset) Obsidian else Ivory
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onLogSet(arena.manualRepsInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OlympicGold,
                                contentColor = Obsidian
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("arena_manual_add_btn")
                        ) {
                            Text(
                                text = stringResource(R.string.arena_manual_add),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Scientific Rest Timer Card (60–120s)
            MarbleCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, null, tint = AgedBronze, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.arena_rest_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = AgedBronze
                        )
                    }
                    if (arena.restRunning) {
                        Text(
                            text = "${arena.restSecondsRemaining}s",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = OlympicGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (arena.restRunning) {
                    val progress = arena.restSecondsRemaining.toFloat() / arena.restTotalSeconds.coerceAtLeast(1)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Obsidian)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(AgedBronze)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSkipRest,
                        border = BorderStroke(1.dp, DarkMarbleBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(stringResource(R.string.arena_rest_skip), color = Ivory)
                    }
                } else {
                    if (arena.restFinishedFlash) {
                        Text(
                            text = stringResource(R.string.arena_rest_ready),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldVictory,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(60, 90, 120).forEach { sec ->
                            OutlinedButton(
                                onClick = { onStartRest(sec) },
                                border = BorderStroke(
                                    1.dp,
                                    if (arena.selectedVariant.recommendedRestSec == sec) OlympicGold else DarkMarbleBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "${sec}s",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (arena.selectedVariant.recommendedRestSec == sec) OlympicGold else Ivory
                                )
                            }
                        }
                    }
                }
            }

            // Collapsible Scientific "Live Process" Bioenergetics Card
            LivePhysiologyProcessCard(
                arena = arena,
                expanded = livePhysExpanded,
                onToggle = { livePhysExpanded = !livePhysExpanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            // Tempo Cadence Pacer Card (2-1-1)
            MarbleCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val phaseText = when (arena.cadencePhase) {
                    CadencePhase.DOWN -> stringResource(R.string.arena_phase_down)
                    CadencePhase.HOLD -> stringResource(R.string.arena_phase_hold)
                    CadencePhase.UP -> stringResource(R.string.arena_phase_up)
                    CadencePhase.IDLE -> stringResource(R.string.arena_phase_idle)
                }
                val phaseColor = when (arena.cadencePhase) {
                    CadencePhase.DOWN -> SapphireSystem
                    CadencePhase.HOLD -> AgedBronze
                    CadencePhase.UP -> EmeraldVictory
                    CadencePhase.IDLE -> MarbleMuted
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.arena_cadence_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = OlympicGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = phaseText,
                            style = MaterialTheme.typography.labelLarge,
                            color = phaseColor
                        )
                    }
                    Button(
                        onClick = onToggleCadence,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (arena.cadenceRunning) PenaltyCrimson else DarkMarbleBorder,
                            contentColor = Ivory
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("arena_cadence_btn")
                    ) {
                        Icon(
                            imageVector = if (arena.cadenceRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (arena.cadenceRunning) stringResource(R.string.arena_cadence_stop)
                            else stringResource(R.string.arena_cadence_start),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LivePhysiologyProcessCard(
    arena: ArenaState,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val restElapsedRatio = if (arena.restRunning && arena.restTotalSeconds > 0) {
        ((arena.restTotalSeconds - arena.restSecondsRemaining).toFloat() / arena.restTotalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f
    // Intramuscular PCr resynthesis follows an asymptotic curve (~85-95% restored by 90-120s)
    val pcrPercent = (50 + (restElapsedRatio * 45)).toInt().coerceIn(50, 95)

    val (badgeText, bodyText, accentColor) = when {
        arena.restRunning -> Triple(
            stringResource(R.string.live_phys_rest_badge, pcrPercent),
            stringResource(R.string.live_phys_rest_desc),
            EmeraldVictory
        )
        arena.currentSetReps > 0 && arena.setElapsedSeconds <= 10 -> Triple(
            stringResource(R.string.live_phys_atp_badge),
            stringResource(R.string.live_phys_atp_desc),
            OlympicGold
        )
        arena.currentSetReps > 0 && arena.setElapsedSeconds <= 90 -> Triple(
            stringResource(R.string.live_phys_glyc_badge),
            stringResource(R.string.live_phys_glyc_desc),
            AgedBronze
        )
        arena.currentSetReps > 0 -> Triple(
            stringResource(R.string.live_phys_ox_badge),
            stringResource(R.string.live_phys_ox_desc),
            SapphireSystem
        )
        else -> Triple(
            stringResource(R.string.live_phys_idle_badge),
            stringResource(R.string.live_phys_idle_desc),
            MarbleMuted
        )
    }

    MarbleCard(
        borderColor = accentColor.copy(alpha = 0.45f),
        modifier = modifier
            .animateContentSize(tween(200))
            .testTag("arena_live_phys_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.live_phys_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelLarge,
                    color = Ivory
                )
            }
            if (arena.currentSetReps > 0 && !arena.restRunning) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.16f),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.live_phys_set_time, arena.setElapsedSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MarbleMuted
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(200)) + fadeIn(),
            exit = shrinkVertically(tween(160)) + fadeOut()
        ) {
            Text(
                text = bodyText,
                style = MaterialTheme.typography.bodyMedium,
                color = MarbleMuted,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(50.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) OlympicGold else DarkMarble,
        border = BorderStroke(1.dp, if (selected) OlympicGold else DarkMarbleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Obsidian else MarbleMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Obsidian else Ivory,
                maxLines = 1
            )
        }
    }
}
