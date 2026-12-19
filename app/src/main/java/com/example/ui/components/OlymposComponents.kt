package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.domain.AthleteAttributes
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
import com.example.ui.viewmodel.SystemBanner
import com.example.ui.viewmodel.SystemBannerTone
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun MarbleCard(
    modifier: Modifier = Modifier,
    borderColor: Color = OlympicGold.copy(alpha = 0.28f),
    backgroundColor: Color = DarkMarble,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun MeanderDivider(
    modifier: Modifier = Modifier,
    color: Color = OlympicGold.copy(alpha = 0.35f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val cy = size.height / 2f
        val mid = size.width / 2f
        drawLine(color = color.copy(alpha = 0.45f), start = Offset(0f, cy), end = Offset(mid - 28f, cy), strokeWidth = 1.5f)
        drawLine(color = color.copy(alpha = 0.45f), start = Offset(mid + 28f, cy), end = Offset(size.width, cy), strokeWidth = 1.5f)

        val diamond = Path().apply {
            moveTo(mid, cy - 4.5f)
            lineTo(mid + 10f, cy)
            lineTo(mid, cy + 4.5f)
            lineTo(mid - 10f, cy)
            close()
        }
        drawPath(diamond, color = color, style = Stroke(width = 1.5f))
        drawCircle(color = color, radius = 2.2f, center = Offset(mid - 19f, cy))
        drawCircle(color = color, radius = 2.2f, center = Offset(mid + 19f, cy))
    }
}

@Composable
fun RankMedallion(
    symbol: String,
    accentColor: Color = OlympicGold,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.25f), Obsidian)
                )
            )
            .border(2.dp, accentColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.headlineMedium,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SystemBannerOverlay(
    banner: SystemBanner?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(220)),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(180)),
        modifier = modifier
    ) {
        banner?.let { active ->
            val accent = when (active.tone) {
                SystemBannerTone.GOLD -> OlympicGold
                SystemBannerTone.VICTORY -> EmeraldVictory
                SystemBannerTone.PENALTY -> PenaltyCrimson
                SystemBannerTone.INFO -> SapphireSystem
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("system_banner"),
                shape = RoundedCornerShape(12.dp),
                color = Obsidian.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, accent),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = active.message,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Ivory,
                        modifier = Modifier.weight(1f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.settings_cancel),
                            tint = MarbleMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageToggleRow(
    selectedCode: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Obsidian)
            .border(1.dp, DarkMarbleBorder, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LanguagePill(
            label = stringResource(R.string.lang_es),
            selected = selectedCode == "es",
            testTag = "lang_es_btn",
            onClick = { onSelect("es") },
            modifier = Modifier.weight(1f)
        )
        LanguagePill(
            label = stringResource(R.string.lang_en),
            selected = selectedCode == "en",
            testTag = "lang_en_btn",
            onClick = { onSelect("en") },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LanguagePill(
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

@Composable
fun AttributeRadarChart(
    attributes: AthleteAttributes,
    modifier: Modifier = Modifier
) {
    val strAnim by animateFloatAsState(attributes.strength / 100f, tween(500), label = "str")
    val endAnim by animateFloatAsState(attributes.endurance / 100f, tween(500), label = "end")
    val tecAnim by animateFloatAsState(attributes.technique / 100f, tween(500), label = "tec")
    val disAnim by animateFloatAsState(attributes.discipline / 100f, tween(500), label = "dis")

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val strLabel = stringResource(R.string.radar_vertex_format, stringResource(R.string.attr_strength), attributes.strength)
        val endLabel = stringResource(R.string.radar_vertex_format, stringResource(R.string.attr_endurance), attributes.endurance)
        val tecLabel = stringResource(R.string.radar_vertex_format, stringResource(R.string.attr_technique), attributes.technique)
        val disLabel = stringResource(R.string.radar_vertex_format, stringResource(R.string.attr_discipline), attributes.discipline)

        // Top vertex label (Strength)
        Text(
            text = strLabel,
            style = MaterialTheme.typography.labelMedium,
            color = OlympicGold,
            maxLines = 1,
            softWrap = false
        )
        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Left vertex label (Discipline)
            Text(
                text = disLabel,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldVictory,
                maxLines = 2,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )

            Box(
                modifier = Modifier
                    .size(164.dp)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension / 2f - 4f
                    val angles = listOf(-PI / 2, 0.0, PI / 2, PI)

                    // Concentric diamond guide rings (25%, 50%, 75%, 100%)
                    listOf(0.25f, 0.5f, 0.75f, 1.0f).forEach { ring ->
                        val ringPath = Path()
                        angles.forEachIndexed { idx, angle ->
                            val x = cx + cos(angle).toFloat() * radius * ring
                            val y = cy + sin(angle).toFloat() * radius * ring
                            if (idx == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
                        }
                        ringPath.close()
                        drawPath(
                            path = ringPath,
                            color = if (ring == 1f) OlympicGold.copy(alpha = 0.28f) else DarkMarbleBorder,
                            style = Stroke(width = if (ring == 1f) 2f else 1.1f)
                        )
                    }

                    // Axis crosshairs
                    angles.forEach { angle ->
                        val x = cx + cos(angle).toFloat() * radius
                        val y = cy + sin(angle).toFloat() * radius
                        drawLine(DarkMarbleBorder.copy(alpha = 0.85f), Offset(cx, cy), Offset(x, y), strokeWidth = 1.1f)
                    }

                    // Visual floor prevents polygon collapsing to a vertical line when attributes are low
                    val values = listOf(strAnim, endAnim, tecAnim, disAnim).map { v ->
                        (0.18f + (v.coerceIn(0f, 1f) * 0.82f))
                    }
                    val dataPath = Path()
                    values.forEachIndexed { idx, rFactor ->
                        val r = radius * rFactor
                        val x = cx + cos(angles[idx]).toFloat() * r
                        val y = cy + sin(angles[idx]).toFloat() * r
                        if (idx == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
                    }
                    dataPath.close()
                    drawPath(
                        path = dataPath,
                        brush = Brush.radialGradient(
                            colors = listOf(OlympicGold.copy(alpha = 0.45f), AgedBronze.copy(alpha = 0.20f)),
                            center = Offset(cx, cy),
                            radius = radius
                        )
                    )
                    drawPath(
                        path = dataPath,
                        color = OlympicGold,
                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                    )

                    // Vertex dots
                    val dotColors = listOf(OlympicGoldLight, AgedBronze, SapphireSystem, EmeraldVictory)
                    values.forEachIndexed { idx, rFactor ->
                        val r = radius * rFactor
                        val x = cx + cos(angles[idx]).toFloat() * r
                        val y = cy + sin(angles[idx]).toFloat() * r
                        drawCircle(Obsidian, radius = 6.5f, center = Offset(x, y))
                        drawCircle(dotColors[idx], radius = 4.5f, center = Offset(x, y))
                    }
                }
            }

            // Right vertex label (Endurance)
            Text(
                text = endLabel,
                style = MaterialTheme.typography.labelSmall,
                color = AgedBronze,
                maxLines = 2,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Start
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        // Bottom vertex label (Technique)
        Text(
            text = tecLabel,
            style = MaterialTheme.typography.labelMedium,
            color = SapphireSystem,
            maxLines = 1,
            softWrap = false
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AttributeBarItem(stringResource(R.string.attr_strength), attributes.strength, OlympicGold)
                AttributeBarItem(stringResource(R.string.attr_technique), attributes.technique, SapphireSystem)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AttributeBarItem(stringResource(R.string.attr_endurance), attributes.endurance, AgedBronze)
                AttributeBarItem(stringResource(R.string.attr_discipline), attributes.discipline, EmeraldVictory)
            }
        }
    }
}

@Composable
private fun AttributeBarItem(
    label: String,
    value: Int,
    barColor: Color
) {
    val animated by animateFloatAsState(value / 100f, tween(450), label = label)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Ivory, maxLines = 1)
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = barColor
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Obsidian)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceIn(0.05f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun BeforeAfterSlider(
    beforePhotoPath: String,
    afterPhotoPath: String,
    beforeLabel: String = stringResource(R.string.gallery_day_one_badge),
    afterLabel: String = stringResource(R.string.gallery_latest_badge),
    modifier: Modifier = Modifier
) {
    var splitRatio by remember { mutableFloatStateOf(0.5f) }
    val beforePainter = rememberAsyncImagePainter(model = File(beforePhotoPath))
    val afterPainter = rememberAsyncImagePainter(model = File(afterPhotoPath))
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(290.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, OlympicGold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .background(Obsidian)
            .testTag("gallery_compare_slider")
            .pointerInput(beforePhotoPath, afterPhotoPath) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    val widthPx = size.width.coerceAtLeast(1)
                    splitRatio = (splitRatio + dragAmount / widthPx).coerceIn(0.05f, 0.95f)
                }
            }
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val handleX = (widthPx * splitRatio).roundToInt()

        // After photo fills background
        Image(
            painter = afterPainter,
            contentDescription = afterLabel,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Before photo clipped to left side
        Image(
            painter = beforePainter,
            contentDescription = beforeLabel,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    clipRect(right = size.width * splitRatio) {
                        this@drawWithContent.drawContent()
                    }
                }
        )

        // Top badges
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = RoundedCornerShape(6.dp),
            color = Obsidian.copy(alpha = 0.84f),
            border = BorderStroke(1.dp, AgedBronze.copy(alpha = 0.7f))
        ) {
            Text(
                text = beforeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Ivory,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            shape = RoundedCornerShape(6.dp),
            color = Obsidian.copy(alpha = 0.84f),
            border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.8f))
        ) {
            Text(
                text = afterLabel,
                style = MaterialTheme.typography.labelSmall,
                color = OlympicGold,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Divider line
        Box(
            modifier = Modifier
                .offset { IntOffset(handleX - 1, 0) }
                .width(2.dp)
                .fillMaxHeight()
                .background(OlympicGold)
        )

        // Circular drag handle
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(handleX - with(density) { 20.dp.roundToPx() }, 0) }
                .size(40.dp)
                .clip(CircleShape)
                .background(Obsidian.copy(alpha = 0.92f))
                .border(2.dp, OlympicGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CompareArrows,
                contentDescription = stringResource(R.string.gallery_slider_cd),
                tint = OlympicGold,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun XpProgressBar(
    current: Int,
    target: Int,
    barColor: Color = OlympicGold,
    modifier: Modifier = Modifier
) {
    val ratio by animateFloatAsState(
        targetValue = if (target > 0) (current.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(550),
        label = "xp_bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Obsidian)
            .border(1.dp, DarkMarbleBorder, RoundedCornerShape(6.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(ratio)
                .fillMaxHeight()
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(AgedBronze, barColor, OlympicGoldLight)
                    )
                )
        )
    }
}

@Composable
fun MonoStatTile(
    label: String,
    value: String,
    accent: Color = OlympicGold,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Obsidian.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, DarkMarbleBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MarbleMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
