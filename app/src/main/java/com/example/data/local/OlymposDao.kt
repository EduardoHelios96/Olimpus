package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OlymposDao {
    // UserProfile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)

    // PushupSessions
    @Query("SELECT * FROM pushup_sessions ORDER BY timestamp DESC")
    fun observeAllSessions(): Flow<List<PushupSession>>

    @Query("SELECT * FROM pushup_sessions ORDER BY timestamp DESC")
    suspend fun getAllSessionsOnce(): List<PushupSession>

    @Insert
    suspend fun insertSession(session: PushupSession): Long

    @Query("DELETE FROM pushup_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    // ProgressPhotos
    @Query("SELECT * FROM progress_photos ORDER BY dateTimestamp DESC")
    fun observeAllPhotos(): Flow<List<ProgressPhoto>>

    @Query("SELECT * FROM progress_photos ORDER BY dateTimestamp DESC")
    suspend fun getAllPhotosOnce(): List<ProgressPhoto>

    @Insert
    suspend fun insertPhoto(photo: ProgressPhoto): Long

    @Query("UPDATE progress_photos SET note = :note WHERE id = :id")
    suspend fun updatePhotoNote(id: Long, note: String?)

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun deletePhotoById(id: Long)

    // RankChangeLogs
    @Query("SELECT * FROM rank_change_logs ORDER BY timestamp DESC")
    fun observeRankLogs(): Flow<List<RankChangeLog>>

    @Query("SELECT * FROM rank_change_logs ORDER BY timestamp DESC")
    suspend fun getAllRankLogsOnce(): List<RankChangeLog>

    @Insert
    suspend fun insertRankLog(log: RankChangeLog): Long

    // Clear all
    @Query("DELETE FROM pushup_sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM progress_photos")
    suspend fun clearPhotos()

    @Query("DELETE FROM rank_change_logs")
    suspend fun clearRankLogs()

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}
