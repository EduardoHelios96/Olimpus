package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.local.ProgressPhoto
import com.example.ui.components.MarbleCard
import com.example.ui.components.MeanderDivider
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GalleryScreen(
    dashboard: OlymposDashboardState,
    pendingPhotoPath: String?,
    createCameraUri: () -> Uri,
    onPhotoCapturedOrPicked: (Uri) -> Unit,
    onSavePendingPhoto: (String) -> Unit,
    onDiscardPendingPhoto: () -> Unit,
    onUpdatePhotoNote: (Long, String) -> Unit,
    onDeletePhoto: (ProgressPhoto) -> Unit,
    onCameraDenied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val photos = dashboard.photos // Ordered DESC (newest first)
    val oldestPhoto = photos.lastOrNull()
    val latestPhoto = photos.firstOrNull()

    val locale = remember(dashboard.prefs.languageCode) { Locale.forLanguageTag(dashboard.prefs.languageCode) }
    val monthFmt = remember(locale) { SimpleDateFormat("MMMM yyyy", locale) }
    val dateFmt = remember(locale) { SimpleDateFormat("dd MMM yyyy", locale) }
    val shortDateFmt = remember(locale) { SimpleDateFormat("dd MMM", locale) }

    var pendingNote by remember(pendingPhotoPath) { mutableStateOf("") }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var selectedDetailPhoto by remember { mutableStateOf<ProgressPhoto?>(null) }
    var photoPendingDelete by remember { mutableStateOf<ProgressPhoto?>(null) }

    // Comparator selection defaults: oldest (Day 1) vs latest
    var beforeId by remember { mutableLongStateOf(-1L) }
    var afterId by remember { mutableLongStateOf(-1L) }
    var sideBySideMode by remember { mutableStateOf(false) }

    LaunchedEffect(photos) {
        if (photos.size >= 2) {
            if (photos.none { it.id == beforeId }) beforeId = photos.last().id
            if (photos.none { it.id == afterId }) afterId = photos.first().id
        } else {
            beforeId = -1L
            afterId = -1L
        }
        selectedDetailPhoto?.let { active ->
            selectedDetailPhoto = photos.find { it.id == active.id }
        }
    }

    val beforePhoto = photos.find { it.id == beforeId } ?: oldestPhoto
    val afterPhoto = photos.find { it.id == afterId } ?: latestPhoto

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoCapturedOrPicked(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempCameraUri?.let(onPhotoCapturedOrPicked)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createCameraUri()
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onCameraDenied()
        }
    }

    val launchCamera: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createCameraUri()
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val groupedByMonth = remember(photos, monthFmt) {
        photos.groupBy { photo ->
            monthFmt.format(Date(photo.dateTimestamp)).replaceFirstChar { it.titlecase(locale) }
        }
    }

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

            // Atmospheric Obsidian & Gold Header
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.4f)),
                    color = Obsidian,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_oracle_altar),
                            contentDescription = null,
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
                                            Obsidian.copy(alpha = 0.62f),
                                            Obsidian.copy(alpha = 0.88f),
                                            Obsidian.copy(alpha = 0.96f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = EmeraldVictory.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, EmeraldVictory.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = EmeraldVictory,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = stringResource(R.string.gallery_offline_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldVictory
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.gallery_photo_count, photos.size),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    color = OlympicGold
                                )
                            }

                            Text(
                                text = stringResource(R.string.gallery_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Ivory
                            )
                            Text(
                                text = stringResource(R.string.gallery_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = AgedBronze
                            )
                            Text(
                                text = stringResource(R.string.gallery_privacy_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = MarbleMuted
                            )
                        }
                    }
                }
            }

            // Capture / Pick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = launchCamera,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OlympicGold,
                            contentColor = Obsidian
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("gallery_camera_btn")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.gallery_capture_camera),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("gallery_pick_btn")
                    ) {
                        Icon(
                            Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = OlympicGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.gallery_pick_photo),
                            style = MaterialTheme.typography.labelLarge,
                            color = Ivory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Pending Photo Staging Card (Optional Note + Save)
            if (pendingPhotoPath != null) {
                item {
                    MarbleCard(
                        borderColor = OlympicGold.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gallery_pending_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.gallery_pending_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = OlympicGold
                            )
                            IconButton(
                                onClick = {
                                    pendingNote = ""
                                    onDiscardPendingPhoto()
                                },
                                modifier = Modifier.testTag("gallery_discard_pending_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.gallery_discard_btn),
                                    tint = MarbleMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            painter = rememberAsyncImagePainter(model = File(pendingPhotoPath)),
                            contentDescription = stringResource(R.string.gallery_pending_title),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, DarkMarbleBorder, RoundedCornerShape(12.dp))
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = pendingNote,
                            onValueChange = { if (it.length <= 160) pendingNote = it },
                            label = { Text(stringResource(R.string.gallery_note_label)) },
                            placeholder = { Text(stringResource(R.string.gallery_note_placeholder)) },
                            singleLine = false,
                            maxLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OlympicGold,
                                unfocusedBorderColor = DarkMarbleBorder,
                                focusedTextColor = Ivory,
                                unfocusedTextColor = Ivory,
                                focusedLabelColor = OlympicGold,
                                unfocusedLabelColor = MarbleMuted,
                                cursorColor = OlympicGold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gallery_note_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                onSavePendingPhoto(pendingNote)
                                pendingNote = ""
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OlympicGold,
                                contentColor = Obsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("gallery_save_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.gallery_save_btn),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Before & After Interactive Comparator (when 2+ photos exist)
            if (photos.size >= 2 && beforePhoto != null && afterPhoto != null) {
                item {
                    GalleryComparatorCard(
                        photos = photos,
                        beforePhoto = beforePhoto,
                        afterPhoto = afterPhoto,
                        sideBySideMode = sideBySideMode,
                        shortDateFmt = shortDateFmt,
                        onModeChange = { sideBySideMode = it },
                        onSelectBefore = { beforeId = it },
                        onSelectAfter = { afterId = it }
                    )
                }
            }

            // Empty State
            if (photos.isEmpty()) {
                item {
                    MarbleCard(
                        borderColor = DarkMarbleBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gallery_empty_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = AgedBronze,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = stringResource(R.string.gallery_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Ivory
                            )
                            Text(
                                text = stringResource(R.string.gallery_empty_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MarbleMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                item { MeanderDivider() }

                item {
                    Text(
                        text = stringResource(R.string.gallery_timeline_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = OlympicGold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                // Chronological Grid Grouped by Month
                groupedByMonth.forEach { (monthLabel, monthPhotos) ->
                    item(key = "month_$monthLabel") {
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = AgedBronze,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    val rows = monthPhotos.chunked(2)
                    rows.forEachIndexed { rowIdx, pair ->
                        item(key = "row_${monthLabel}_${rowIdx}_${pair.first().id}") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { photo ->
                                    val badgeText = when (photo.id) {
                                        oldestPhoto?.id -> stringResource(R.string.gallery_day_one_badge)
                                        latestPhoto?.id -> stringResource(R.string.gallery_latest_badge)
                                        else -> null
                                    }
                                    GalleryGridTile(
                                        photo = photo,
                                        dateLabel = dateFmt.format(Date(photo.dateTimestamp)),
                                        badgeText = badgeText,
                                        onClick = { selectedDetailPhoto = photo },
                                        onDeleteClick = { photoPendingDelete = photo },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(22.dp)) }
        }
    }

    // Detail Snapshot Dialog
    selectedDetailPhoto?.let { activePhoto ->
        PhotoDetailDialog(
            photo = activePhoto,
            formattedDate = dateFmt.format(Date(activePhoto.dateTimestamp)),
            showCompareActions = photos.size >= 2,
            onDismiss = { selectedDetailPhoto = null },
            onSaveNote = { newNote ->
                onUpdatePhotoNote(activePhoto.id, newNote)
                selectedDetailPhoto = null
            },
            onSetAsBefore = {
                beforeId = activePhoto.id
                selectedDetailPhoto = null
            },
            onSetAsAfter = {
                afterId = activePhoto.id
                selectedDetailPhoto = null
            },
            onDelete = {
                selectedDetailPhoto = null
                photoPendingDelete = activePhoto
            }
        )
    }

    // Delete Confirmation Dialog (Removes Room record AND physical file)
    photoPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { photoPendingDelete = null },
            containerColor = DarkMarble,
            titleContentColor = Ivory,
            textContentColor = MarbleMuted,
            title = {
                Text(
                    text = stringResource(R.string.gallery_delete_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.gallery_delete_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePhoto(target)
                        photoPendingDelete = null
                    },
                    modifier = Modifier.testTag("gallery_confirm_delete_btn")
                ) {
                    Text(
                        text = stringResource(R.string.settings_confirm),
                        color = PenaltyCrimson,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { photoPendingDelete = null }) {
                    Text(
                        text = stringResource(R.string.settings_cancel),
                        color = Ivory
                    )
                }
            }
        )
    }
}

@Composable
private fun GalleryGridTile(
    photo: ProgressPhoto,
    dateLabel: String,
    badgeText: String?,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkMarble,
        border = BorderStroke(1.dp, DarkMarbleBorder),
        modifier = modifier
            .testTag("gallery_photo_tile_${photo.id}")
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.92f)
                    .background(Obsidian)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(model = File(photo.imagePath)),
                    contentDescription = stringResource(R.string.gallery_photo_cd, dateLabel),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Obsidian.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, OlympicGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = OlympicGold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("gallery_delete_btn_${photo.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Obsidian.copy(alpha = 0.78f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.gallery_delete_cd),
                            tint = Ivory.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.gallery_photo_level, photo.level),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = OlympicGold,
                        maxLines = 1
                    )
                    Text(
                        text = stringResource(R.string.gallery_photo_reps, photo.totalPushupsAccumulated),
                        style = MaterialTheme.typography.labelSmall,
                        color = AgedBronze,
                        maxLines = 1
                    )
                }
                Text(
                    text = photo.currentRankTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = Ivory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MarbleMuted,
                    maxLines = 1
                )
                if (!photo.note.isNullOrBlank()) {
                    Text(
                        text = photo.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = Ivory.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
