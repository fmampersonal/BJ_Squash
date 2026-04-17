package ca.hccis.squash.db

import android.util.Log
import ca.hccis.squash.dao.SquashSkillsDao
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import ca.hccis.squash.network.AssessmentApi
import ca.hccis.squash.utility.CisUtility
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.text.orEmpty

class SquashSkillsRepository(
    private val squashSkillsDao: SquashSkillsDao,
    private val api: AssessmentApi
) {
    val allAssessments: Flow<List<SkillsAssessmentSquashTechnical>> =
        squashSkillsDao.getAllAssessments()
    var count: Int = 0


    /**
     * Insert an entity into the api and local database.
     */
    suspend fun insert(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) {
        try {
            // Retrofit POST call: Only persist locally if the server successfully creates the resource

            val resp = api.createAssessment(skillsAssessmentSquashTechnical)
            if (resp.isSuccessful && resp.body() != null) {
                //Reload the list to get the new assessment
                fetchAndSaveFromApi()
            }
        } catch (e: Exception) {
            // Catching network-level errors (e.g., timeout, DNS failure)
            Log.d("BJTEST", e.printStackTrace().toString())
            Log.d("BJTEST", "Exception in insert")

        }
    }

    /**
     * Update an entity in the local database.
     */
    suspend fun update(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) {
        try {
            // Synchronize with API first; update local Room DB only on a successful 2xx response
            val resp = api.createAssessment(skillsAssessmentSquashTechnical)
            if (resp.isSuccessful && resp.body() != null) {
                //Reload the list to get the new assessment
                fetchAndSaveFromApi()
            }
        } catch (e: Exception) {
            Log.d("BJTEST", "Exception in update")
        }
    }

    /**
     * Delete an assessment from the local database.
     */
    suspend fun delete(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) {
        try {
            // Execute Retrofit DELETE call using the entity's ID
            val resp = api.deleteAssessment(skillsAssessmentSquashTechnical.id)
            // Successful deletion on server triggers removal from the local cache
            if (resp.isSuccessful) {
                squashSkillsDao.delete(skillsAssessmentSquashTechnical)
            }
        } catch (e: Exception) {
            Log.d("BJTEST", "Exception in update")
        }
    }

    /**
     * Fetch bus passes from the API and save them into the local database.
     * This ensures only new entries are added, and existing data is preserved.
     */
    suspend fun fetchAndSaveFromApi() {
        withContext(Dispatchers.IO) {
            try {
                val resp = api.getAllAssessments()

                when {
                    resp.code() == 204 -> Result.success(emptyList<SkillsAssessmentSquashTechnical>())
                    resp.isSuccessful -> Result.success(resp.body().orEmpty())
                    else -> Result.failure(Exception("GET assessments failed: ${resp.code()} ${resp.message()}"))
                }

                for (assessment in resp.body().orEmpty()) {
                    Log.d("BJTEST", assessment.athleteName!!)
                }

                // Force local DB to match remote state (Delete-and-Refresh pattern)
                squashSkillsDao.deleteAll()
                squashSkillsDao.insertAll(resp.body().orEmpty())

            } catch (e: Exception) {
                e.printStackTrace()
                throw e
            }
        }
    }

    /**
     * get highest score for all assessments
     */
    suspend fun getHighest(): String {
        var highest = 0;
        var highestDetails = ""

        withContext(Dispatchers.IO) {
            try {
                // Fetch the current list from the API to get an accurate remote count
                val resp = api.getAllAssessments()

                for (assessment in resp.body().orEmpty()) {
                    if (assessment.technicalScore!! > highest) {
                        highest = assessment.technicalScore!!
                        highestDetails =
                            assessment.athleteName!! + " scored " + assessment.technicalScore!!
                    }
                    Log.d("BJTEST getting highgest", assessment.athleteName!!)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                throw e
            }
        }
        CisUtility.log("BJTEST", "In SquashSkillsRepository.highestDetails:$highestDetails")
        return highestDetails
    }

    /**
     * [FIRESTORE ADDITION] - Merges Firestore records into local Room database.
     * Only inserts documents that don't already exist locally, preserving
     * any new local entries that haven't been synced yet.
     *
     * @author Xavier Fudge
     * @date 2026-03-09
     */
    suspend fun mergeFromFirestore(assessments: List<SkillsAssessmentSquashTechnical>) {
        squashSkillsDao.insertAll(assessments)
    }
}
