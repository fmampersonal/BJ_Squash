package ca.hccis.squash.dao

import androidx.room.*
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import kotlinx.coroutines.flow.Flow

@Dao
interface SquashSkillsDao {

    // Insert a single entry
    @Insert
    suspend fun insert(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical)

    // Insert multiple entries (for bulk inserts)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(assessments: List<SkillsAssessmentSquashTechnical>)

    // Update an existing entry
    @Update
    suspend fun update(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical)

    // Delete a single entry
    @Delete
    suspend fun delete(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical)

    // Get all entities as a Flow for UI updates
    @Query("SELECT * FROM squash_skills_table ORDER BY id")
    fun getAllAssessments(): Flow<List<SkillsAssessmentSquashTechnical>>

    // Get all entities as a List for synchronization purposes
    @Query("SELECT * FROM squash_skills_table ORDER BY id")
    suspend fun getAllAssessmentsList(): List<SkillsAssessmentSquashTechnical>

    @Query("DELETE FROM squash_skills_table")
    fun deleteAll();
}
