package ca.hccis.squash.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ca.hccis.squash.entity.Converters
import ca.hccis.squash.dao.SquashSkillsDao
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical

@Database(entities = [SkillsAssessmentSquashTechnical::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class) // Register the Converters class
abstract class SquashSkillsDatabase : RoomDatabase() {
    abstract val squashSkillsDao: SquashSkillsDao

    companion object {
        @Volatile
        private var INSTANCE: SquashSkillsDatabase? = null

        fun getInstance(context: Context): SquashSkillsDatabase {
            synchronized(this) {
                return INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SquashSkillsDatabase::class.java,
                    "squash_skills_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

