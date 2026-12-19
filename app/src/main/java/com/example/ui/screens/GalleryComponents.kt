package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.local.ProgressPhoto
import com.example.ui.components.BeforeAfterSlider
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
import com.example.ui.theme.PenaltyCrimson
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun GalleryComparatorCard(
    photos: List<ProgressPhoto>,
    beforePhoto: ProgressPhoto,
    afterPhoto: ProgressPhoto,
    sideBySideMode: Boolean,
    shortDateFmt: SimpleDateFormat,
    onModeChange: (Boolean) -> Unit,
    onSelectBefore: (Long) -> Unit,
    onSelectAfter: (Long) -> Unit
) {
    val beforeLabel = shortDateFmt.format(Date(beforePhoto.dateTimestamp))
    val afterLabel = shortDateFmt.format(Date(afterPhoto.dateTimestamp))

    val levelDelta = afterPhoto.level - beforePhoto.level
    val streakDelta = afterPhoto.streakDays - beforePhoto.streakDays
    val repsDelta = afterPhoto.totalPushupsAccumulated - beforePhoto.totalPushupsAccumulated

    MarbleCard(
        borderColor = OlympicGold.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gallery_comparator_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Compare,
                contentDescription = null,
                tint = OlympicGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.gallery_compare_title),
                style = MaterialTheme.typography.titleSmall,
                color = OlympicGold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Mode Toggle: Slider vs Side-by-Side
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Obsidian)
                .border(1.dp, DarkMarbleBorder, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ComparatorModePill(
                label = stringResource(R.string.gallery_compare_mode_slider),
                selected = !sideBySideMode,
                testTag = "gallery_mode_slider_btn",
                onClick = { onModeChange(false) },
                modifier = Modifier.weight(1f)
            )
            ComparatorModePill(
                label = stringResource(R.string.gallery_compare_mode_side),
                selected = sideBySideMode,
                testTag = "gallery_mode_side_btn",
                onClick = { onModeChange(true) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!sideBySideMode) {
            BeforeAfterSlider(
                beforePhotoPath = beforePhoto.imagePath,
                afterPhotoPath = afterPhoto.imagePath,
                beforeLabel = "${stringResource(R.string.gallery_compare_before_chip)} • $beforeLabel",
                afterLabel = "${stringResource(R.string.gallery_compare_after_chip)} • $afterLabel"
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SideBySideImageTile(
                    photoPath = beforePhoto.imagePath,
                    badge = beforeLabel,
                    levelText = stringResource(R.string.gallery_photo_level, beforePhoto.level),
                    accentColor = AgedBronze,
                    modifier = Modifier.weight(1f)
                )
                SideBySideImageTile(
                    photoPath = afterPhoto.imagePath,
                    badge = afterLabel,
                    levelText = stringResource(R.string.gallery_photo_level, afterPhoto.level),
                    accentColor = OlympicGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Real Delta Metrics (Level, Streak, Total Accumulated Push-Ups)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeltaStatTile(
                label = stringResource(R.string.gallery_diff_level),
                delta = levelDelta,
                formatted = formatSigned(levelDelta),
                modifier = Modifier.weight(1f)
            )
            DeltaStatTile(
                label = stringResource(R.string.gallery_diff_streak),
                delta = streakDelta,
                formatted = stringResource(R.string.gallery_diff_days_unit, 0).replace("0", formatSigned(streakDelta)),
                modifier = Modifier.weight(1f)
            )
            DeltaStatTile(
                label = stringResource(R.string.gallery_diff_reps),
                delta = repsDelta,
                formatted = formatSigned(repsDelta),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Pick Any Two Photos (Before & After chip strips)
        Text(
            text = stringResource(R.string.gallery_compare_pick_hint),
            style = MaterialTheme.typography.labelSmall,
            color = MarbleMuted
        )
        Spacer(modifier = Modifier.height(6.dp))

        SelectorStripRow(
            chipPrefix = stringResource(R.string.gallery_compare_before_chip),
            photos = photos.reversed(), // chronological left-to-right
            selectedId = beforePhoto.id,
            shortDateFmt = shortDateFmt,
            accentColor = AgedBronze,
            onSelect = onSelectBefore
        )
        Spacer(modifier = Modifier.height(6.dp))
        SelectorStripRow(
            chipPrefix = stringResource(R.string.gallery_compare_after_chip),
            photos = photos.reversed(),
            selectedId = afterPhoto.id,
            shortDateFmt = shortDateFmt,
            accentColor = OlympicGold,
            onSelect = onSelectAfter
        )
    }
}

@Composable
private fun ComparatorModePill(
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
        shape = RoundedCornerShape(8.dp),
        color = if (selected) OlympicGold else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Obsidian else MarbleMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SideBySideImageTile(
    photoPath: String,
    badge: String,
    levelText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.78f)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .background(Obsidian)
    ) {
        Image(
            painter = rememberAsyncImagePainter(model = File(photoPath)),
            contentDescription = badge,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Obsidian.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = Ivory,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Obsidian.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
        ) {
            Text(
                text = levelText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun DeltaStatTile(
    label: String,
    delta: Int,
    formatted: String,
    modifier: Modifier = Modifier
) {
    val accent = when {
        delta > 0 -> EmeraldVictory
        delta < 0 -> PenaltyCrimson
        else -> MarbleMuted
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Obsidian.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MarbleMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatted,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SelectorStripRow(
    chipPrefix: String,
    photos: List<ProgressPhoto>,
    selectedId: Long,
    shortDateFmt: SimpleDateFormat,
    accentColor: Color,
    onSelect: (Long) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = chipPrefix,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            maxLines = 1,
            modifier = Modifier.width(62.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 4.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(photos, key = { "${chipPrefix}_${it.id}" }) { p ->
                val selected = p.id == selectedId
                val label = "${shortDateFmt.format(Date(p.dateTimestamp))} (L${p.level})"
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) accentColor else Obsidian,
                    border = BorderStroke(1.dp, if (selected) accentColor else DarkMarbleBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onSelect(p.id) }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Obsidian else Ivory,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PhotoDetailDialog(
    photo: ProgressPhoto,
    formattedDate: String,
    showCompareActions: Boolean,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onSetAsBefore: () -> Unit,
    onSetAsAfter: () -> Unit,
    onDelete: () -> Unit
) {
    var noteDraft by remember(photo.id) { mutableStateOf(photo.note ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkMarble,
            border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.gallery_detail_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = OlympicGold
                )

                Image(
                    painter = rememberAsyncImagePainter(model = File(photo.imagePath)),
                    contentDescription = stringResource(R.string.gallery_photo_cd, formattedDate),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, DarkMarbleBorder, RoundedCornerShape(12.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = photo.currentRankTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Ivory
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = MarbleMuted
                        )
                    }
                    Text(
                        text = stringResource(R.string.gallery_photo_level, photo.level),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OlympicGold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Obsidian,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.gallery_photo_reps, photo.totalPushupsAccumulated),
                            style = MaterialTheme.typography.labelMedium,
                            color = AgedBronze,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Obsidian,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.gallery_photo_daily, photo.dailyReps),
                            style = MaterialTheme.typography.labelMedium,
                            color = Ivory,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { if (it.length <= 160) noteDraft = it },
                    label = { Text(stringResource(R.string.gallery_note_label)) },
                    placeholder = { Text(stringResource(R.string.gallery_note_placeholder)) },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OlympicGold,
                        unfocusedBorderColor = DarkMarbleBorder,
                        focusedTextColor = Ivory,
                        unfocusedTextColor = Ivory,
                        focusedLabelColor = OlympicGold,
                        unfocusedLabelColor = MarbleMuted,
                        cursorColor = OlympicGold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onSaveNote(noteDraft) },
                    colors = ButtonDefaults.buttonColors(containerColor = OlympicGold, contentColor = Obsidian),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.gallery_detail_save_note), style = MaterialTheme.typography.labelLarge)
                }

                if (showCompareActions) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSetAsBefore,
                            border = BorderStroke(1.dp, AgedBronze),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.gallery_detail_set_before),
                                style = MaterialTheme.typography.labelSmall,
                                color = Ivory,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onSetAsAfter,
                            border = BorderStroke(1.dp, OlympicGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.gallery_detail_set_after),
                                style = MaterialTheme.typography.labelSmall,
                                color = OlympicGold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = PenaltyCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.settings_confirm), color = PenaltyCrimson)
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.gallery_detail_close), color = Ivory)
                    }
                }
            }
        }
    }
}

private fun formatSigned(value: Int): String = if (value > 0) "+$value" else value.toString()
