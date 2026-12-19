package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.local.OlymposDao
import com.example.data.local.ProgressPhoto
import com.example.data.local.PushupSession
import com.example.data.local.RankChangeLog
import com.example.data.local.UserProfile
import com.example.domain.ExportFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "OlymposRepo"

class OlymposRepository(
    private val context: Context,
    private val dao: OlymposDao
) {
    val profileFlow: Flow<UserProfile?> = dao.observeProfile()
    val sessionsFlow: Flow<List<PushupSession>> = dao.observeAllSessions()
    val photosFlow: Flow<List<ProgressPhoto>> = dao.observeAllPhotos()
    val rankLogsFlow: Flow<List<RankChangeLog>> = dao.observeRankLogs()

    suspend fun getProfileOnce(): UserProfile? = dao.getProfileOnce()

    suspend fun upsertProfile(profile: UserProfile) = dao.upsertProfile(profile)

    suspend fun updateProfile(profile: UserProfile) = dao.updateProfile(profile)

    suspend fun insertSession(session: PushupSession): Long = dao.insertSession(session)

    suspend fun deleteSessionById(id: Long) = dao.deleteSessionById(id)

    suspend fun insertPhoto(photo: ProgressPhoto): Long = dao.insertPhoto(photo)

    suspend fun updatePhotoNote(id: Long, note: String?) = dao.updatePhotoNote(id, note)

    suspend fun insertRankLog(log: RankChangeLog): Long = dao.insertRankLog(log)

    suspend fun getAllSessionsOnce(): List<PushupSession> = dao.getAllSessionsOnce()

    suspend fun getAllPhotosOnce(): List<ProgressPhoto> = dao.getAllPhotosOnce()

    private fun progressPhotosDir(): File {
        val dir = File(context.filesDir, "progress_photos")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun createCameraTempUri(): Uri {
        val dir = File(context.cacheDir, "camera_temp")
        if (!dir.exists()) dir.mkdirs()
        val tempFile = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    }

    /**
     * Copies, auto-orients, and downsamples a photo from a camera/Photo Picker Uri into
     * private internal storage (filesDir/progress_photos/). Requires zero storage permissions.
     */
    suspend fun savePrivatePhoto(sourceUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeScaledBitmap(sourceUri, maxDimension = 1280)
                ?: error("Could not decode selected image")
            val rotated = applyExifRotation(sourceUri, bitmap)
            val destFile = File(progressPhotosDir(), "progress_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destFile).use { out ->
                rotated.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            if (rotated != bitmap) rotated.recycle()
            bitmap.recycle()
            destFile.absolutePath
        }.onFailure { e ->
            Log.e(TAG, "Failed to save private progress photo", e)
        }
    }

    suspend fun deletePhysicalFile(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext
        runCatching {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }.onFailure { e ->
            Log.w(TAG, "Could not delete file: $path", e)
        }
    }

    /**
     * Removes both the Room database record and the underlying physical image file.
     */
    suspend fun deleteProgressPhoto(photo: ProgressPhoto) = withContext(Dispatchers.IO) {
        dao.deletePhotoById(photo.id)
        deletePhysicalFile(photo.imagePath)
    }

    private fun applyExifRotation(uri: Uri, source: Bitmap): Bitmap {
        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return source

        val matrix = Matrix().apply { postRotate(degrees) }
        return runCatching {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        }.getOrDefault(source)
    }

    private fun decodeScaledBitmap(uri: Uri, maxDimension: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var inSampleSize = 1
        val largest = max(rawW, rawH)
        while (largest / inSampleSize > maxDimension * 2) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val maxSide = max(decoded.width, decoded.height)
        if (maxSide <= maxDimension) return decoded

        val scale = maxDimension.toFloat() / maxSide.toFloat()
        val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
        val resized = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
        if (resized != decoded) decoded.recycle()
        return resized
    }

    suspend fun writeBackupToUri(targetUri: Uri, format: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val profile = dao.getProfileOnce() ?: UserProfile()
            val sessions = dao.getAllSessionsOnce()
            val photos = dao.getAllPhotosOnce()
            val logs = dao.getAllRankLogsOnce()

            val content = if (format.equals("csv", ignoreCase = true)) {
                ExportFormatter.toCsvLedger(sessions)
            } else {
                ExportFormatter.toJsonBackup(profile, sessions, photos, logs)
            }
            context.contentResolver.openOutputStream(targetUri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Could not open selected output location")
            Unit
        }.onFailure { e ->
            Log.e(TAG, "Failed to write SAF backup ($format)", e)
        }
    }

    suspend fun exportBackupFile(format: String): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val profile = dao.getProfileOnce() ?: UserProfile()
            val sessions = dao.getAllSessionsOnce()
            val photos = dao.getAllPhotosOnce()
            val logs = dao.getAllRankLogsOnce()

            val dir = File(context.cacheDir, "exports")
            if (!dir.exists()) dir.mkdirs()

            val ext = if (format.equals("csv", ignoreCase = true)) "csv" else "json"
            val file = File(dir, "olympos_backup_${System.currentTimeMillis()}.$ext")
            val content = if (ext == "csv") {
                ExportFormatter.toCsvLedger(sessions)
            } else {
                ExportFormatter.toJsonBackup(profile, sessions, photos, logs)
            }
            file.writeText(content)
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }.onFailure { e ->
            Log.e(TAG, "Failed to export backup ($format)", e)
        }
    }

    suspend fun eraseAllLocalData() = withContext(Dispatchers.IO) {
        dao.clearSessions()
        dao.clearPhotos()
        dao.clearRankLogs()
        dao.clearProfile()
        progressPhotosDir().listFiles()?.forEach { it.delete() }
        File(context.cacheDir, "camera_temp").listFiles()?.forEach { it.delete() }
    }
}
