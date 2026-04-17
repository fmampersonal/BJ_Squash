package ca.hccis.squash.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class representing a squash skills assessment.
 *
 * Dual Purpose:
 * 1. Room Entity: Defines the 'squash_skills_table' for local SQLite storage.
 * 2. Retrofit/GSON Model: Since property names match the JSON keys from your API,
 *    Retrofit uses this class to automatically deserialize network responses.
 */
@Entity(tableName = "squash_skills_table")
data class SkillsAssessmentSquashTechnical(
    // Primary key for the local Room database; auto-generated when inserted locally.
    @PrimaryKey(autoGenerate = true) var id: Int = 0,

    // These fields map directly to JSON keys in your Retrofit network calls.
    // Making them nullable (?) handles cases where the API might return null values.
    var assessmentDate: String? = null,
    var createdDateTime: String? = null,
    var athleteName: String? = null,
    var assessorName: String? = null,
    var forehandDrives: Int? = null,
    var backhandDrives: Int? = null,
    var forehandVolleyMax: Int? = null,
    var forehandVolleySum: Int? = null,
    var backhandVolleyMax: Int? = null,
    var backhandVolleySum: Int? = null,
    var technicalScore: Int? = null
)
