package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "ai_projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "PHOTO", "VIDEO", "VOICE"
    val timestamp: Long = System.currentTimeMillis(),
    
    // Photo studio properties
    val photoSample: String = "",
    val photoBrightness: Float = 1.0f,
    val photoContrast: Float = 1.0f,
    val photoSaturation: Float = 1.0f,
    val photoVignette: Float = 0.0f,
    val photoFilterName: String = "None",
    val photoPrompt: String = "",
    val photoAnalysis: String = "",
    
    // Video studio properties
    val videoTitle: String = "",
    val videoScript: String = "",
    val videoSubtitles: String = "", // JSON list of subtitles
    
    // Voice studio properties
    val voiceTranscript: String = "",
    val voiceOptimizedScript: String = ""
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM ai_projects ORDER BY timestamp DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("DELETE FROM ai_projects")
    suspend fun clearAll()
}

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class ProjectDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: ProjectDatabase? = null

        fun getDatabase(context: android.content.Context): ProjectDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ProjectDatabase::class.java,
                    "ai_pro_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
