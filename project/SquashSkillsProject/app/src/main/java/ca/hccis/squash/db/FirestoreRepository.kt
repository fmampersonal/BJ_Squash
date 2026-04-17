package ca.hccis.squash.db

import android.util.Log
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.collections.mapNotNull
import kotlin.text.toIntOrNull
import kotlin.to

/**
 * FirestoreRepository.kt
 *
 * [FIRESTORE ADDITION] - This entire file is a Firestore-specific addition.
 *
 * Handles direct communication with Cloud Firestore. Provides full CRUD
 * operations (insert, read, update, delete) as well as bulk sync and restore
 * functions for use alongside the existing Room local database.
 *
 * To add Firestore to a new project:
 * 1. Add the dependency to build.gradle:
 *    implementation("com.google.firebase:firebase-firestore:24.11.0")
 *    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
 * 2. Place google-services.json in the /app directory.
 * 3. Copy this file into the db/ package and update the entity class references.
 *
 * @author Xavier Fudge
 * @date 2026-03-09
 */
class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("squash_assessments")

    companion object {
        private const val TAG = "FirestoreRepository"
    }

    // Create
    suspend fun insert(assessment: SkillsAssessmentSquashTechnical) {
        try {
            val data = assessmentToMap(assessment)
            collection.document(assessment.id.toString()).set(data).await()
            Log.d(TAG, "INSERT Success: ${assessment.id}")
        } catch (e: Exception) {
            Log.e(TAG, "INSERT Failed:", e)
        }
    }

    // Read
    suspend fun getAll(): List<SkillsAssessmentSquashTechnical> {
        return try {
            val snapshot = collection.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                SkillsAssessmentSquashTechnical(
                    id = doc.id.toIntOrNull() ?: 0,
                    assessmentDate = doc.getString("assessmentDate"),
                    athleteName = doc.getString("athleteName"),
                    assessorName = doc.getString("assessorName"),
                    forehandDrives = doc.getLong("forehandDrives")?.toInt(),
                    backhandDrives = doc.getLong("backhandDrives")?.toInt(),
                    forehandVolleyMax = doc.getLong("forehandVolleyMax")?.toInt(),
                    forehandVolleySum = doc.getLong("forehandVolleySum")?.toInt(),
                    backhandVolleyMax = doc.getLong("backhandVolleyMax")?.toInt(),
                    backhandVolleySum = doc.getLong("backhandVolleySum")?.toInt(),
                    technicalScore = doc.getLong("technicalScore")?.toInt()
                )
            }
            Log.d(TAG, "READ Success: ${results.size} documents")
            results
        } catch (e: Exception) {
            Log.e(TAG, "READ Failed:", e)
            emptyList()
        }
    }

    // Update
    suspend fun update(assessment: SkillsAssessmentSquashTechnical) {
        try {
            val data = assessmentToMap(assessment)
            collection.document(assessment.id.toString()).update(data).await()
            Log.d(TAG, "UPDATE Success: ${assessment.id}")
        } catch (e: Exception) {
            Log.e(TAG, "UPDATE Failed:", e)
        }
    }

    // Delete
    suspend fun delete(assessment: SkillsAssessmentSquashTechnical) {
        try {
            collection.document(assessment.id.toString()).delete().await()
            Log.d(TAG, "DELETE Success: ${assessment.id}")
        } catch (e: Exception) {
            Log.e(TAG, "DELETE Failed:", e)
        }
    }

    /**
     * [FIRESTORE ADDITION] - Syncs local Room assessments to Firestore.
     * Clears the existing Firestore collection first to ensure the cloud
     * always reflects the current local state exactly, then writes all
     * assessments fresh. This prevents stale documents from persisting
     * after local deletions.
     *
     * @author Xavier Fudge
     * @date 2026-03-09
     */
    suspend fun syncToFirestore(assessments: List<SkillsAssessmentSquashTechnical>) {
        try {
            // Step 1 - Delete all existing documents in the collection
            val existing = collection.get().await()
            for (document in existing.documents) {
                collection.document(document.id).delete().await()
            }
            Log.d(TAG, "SYNC TO FIRESTORE: Cleared ${existing.documents.size} existing document(s).")

            // Step 2 - Write all current local assessments
            for (assessment in assessments) {
                val data = assessmentToMap(assessment)
                collection.document(assessment.id.toString()).set(data).await()
            }
            Log.d(TAG, "SYNC TO FIRESTORE: ${assessments.size} assessment(s) written.")
        } catch (e: Exception) {
            Log.e(TAG, "SYNC TO FIRESTORE Failed:", e)
        }
    }

    // Restoring
    suspend fun restoreFromFirestore(): List<SkillsAssessmentSquashTechnical> {
        return try {
            val snapshot = collection.get().await()
            val results = snapshot.documents.mapNotNull { doc ->
                SkillsAssessmentSquashTechnical(
                    id                = doc.id.toIntOrNull() ?: 0,
                    assessmentDate    = doc.getString("assessmentDate"),
                    createdDateTime   = doc.getString("createdDateTime"),
                    athleteName       = doc.getString("athleteName"),
                    assessorName      = doc.getString("assessorName"),
                    forehandDrives    = doc.getLong("forehandDrives")?.toInt(),
                    backhandDrives    = doc.getLong("backhandDrives")?.toInt(),
                    forehandVolleyMax = doc.getLong("forehandVolleyMax")?.toInt(),
                    forehandVolleySum = doc.getLong("forehandVolleySum")?.toInt(),
                    backhandVolleyMax = doc.getLong("backhandVolleyMax")?.toInt(),
                    backhandVolleySum = doc.getLong("backhandVolleySum")?.toInt(),
                    technicalScore    = doc.getLong("technicalScore")?.toInt()
                )
            }
            Log.d(TAG, "RESTORE FROM FIRESTORE: ${results.size} assessment(s) retrieved.")
            results
        } catch (e: Exception) {
            Log.e(TAG, "RESTORE FROM FIRESTORE FAILED:", e)
            emptyList()
        }
    }

    // Helper
    private fun assessmentToMap(
        assessment: SkillsAssessmentSquashTechnical
    ): HashMap<String, Any?> {
        return hashMapOf(
            "assessmentDate" to assessment.assessmentDate,
            "createdDateTime" to assessment.createdDateTime,
            "athleteName" to assessment.athleteName,
            "assessorName" to assessment.assessorName,
            "forehandDrives" to assessment.forehandDrives,
            "backhandDrives" to assessment.backhandDrives,
            "forehandVolleyMax" to assessment.forehandVolleyMax,
            "forehandVolleySum" to assessment.forehandVolleySum,
            "backhandVolleyMax" to assessment.backhandVolleyMax,
            "backhandVolleySum" to assessment.backhandVolleySum,
            "technicalScore" to assessment.technicalScore
        )
    }
}