package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoSuiteDao {

    // --- AI Projects ---
    @Query("SELECT * FROM video_projects ORDER BY timestamp DESC")
    fun getAllProjects(): Flow<List<VideoProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: VideoProject): Long

    @Query("DELETE FROM video_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Int)

    // --- Downloads ---
    @Query("SELECT * FROM downloaded_videos ORDER BY timestamp DESC")
    fun getAllDownloads(): Flow<List<DownloadedVideo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadedVideo): Long

    @Query("UPDATE downloaded_videos SET status = :status, progress = :progress, downloadSpeed = :speed WHERE id = :id")
    suspend fun updateDownloadStatus(id: Int, status: String, progress: Float, speed: String)

    @Query("DELETE FROM downloaded_videos WHERE id = :id")
    suspend fun deleteDownloadById(id: Int)

    // --- Conversions ---
    @Query("SELECT * FROM converted_videos ORDER BY timestamp DESC")
    fun getAllConversions(): Flow<List<ConvertedVideo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversion(conversion: ConvertedVideo): Long

    @Query("DELETE FROM converted_videos WHERE id = :id")
    suspend fun deleteConversionById(id: Int)
}

@Database(
    entities = [VideoProject::class, DownloadedVideo::class, ConvertedVideo::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoSuiteDao(): VideoSuiteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "video_suite_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
