/**
 * SquashSkillsViewModel.kt
 *
 * ViewModel responsible for managing squash technical skill assessments.
 *
 * The ViewModel acts as the middle layer between the UI (Compose screens)
 * and the data layer (Repository + Room database + API).
 *
 * Responsibilities include:
 * - Managing assessment data
 * - Providing observable data streams to the UI
 * - Handling database operations
 * - Syncing data with the API
 * - Creating Google Calendar reminders
 *
 * The ViewModel uses Kotlin coroutines and Flow to support asynchronous
 * data operations and lifecycle-aware data updates.
 */

package ca.hccis.squash.viewmodel

//--------------------------------------------------
// Android Framework Imports
//--------------------------------------------------
import SquashHighScoreWidget
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast

//--------------------------------------------------
// AndroidX Utilities
//--------------------------------------------------
import androidx.core.content.ContextCompat
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope

//--------------------------------------------------
// Business Objects
//--------------------------------------------------
import ca.hccis.squash.bo.CalendarEventBO
import ca.hccis.squash.db.FirestoreRepository

//--------------------------------------------------
// Repository and Entities
//--------------------------------------------------
import ca.hccis.squash.db.SquashSkillsRepository
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import ca.hccis.squash.service.BackgroundMusicService

//--------------------------------------------------
// Utilities
//--------------------------------------------------
import ca.hccis.squash.utility.CisUtility
import kotlinx.coroutines.Dispatchers

//--------------------------------------------------
// Kotlin Coroutine + Flow Support
//--------------------------------------------------
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


/**
 * SquashSkillsViewModel
 *
 * This ViewModel provides a lifecycle-aware data layer between
 * Jetpack Compose UI screens and the repository.
 *
 * It ensures:
 * - UI remains responsive during database and API operations
 * - data survives configuration changes (rotation, etc.)
 * - business logic remains separate from UI code
 *
 * @property repository Handles database and API data operations.
 */
class SquashSkillsViewModel(private val repository: SquashSkillsRepository,
                            private val firestoreRepository: FirestoreRepository = FirestoreRepository() // [FIRESTORE ADDITION]
) : ViewModel() {

    //--------------------------------------------------
    // Application State Variables
    //--------------------------------------------------

    /**
     * Tracks whether the device is currently in airplane mode.
     *
     * This value is used to prevent API synchronization when the
     * device has no network connectivity.
     */
    var isInAirplaneMode: Boolean = false // Default to normal connectivity


    /**
     * Updates the airplane mode state.
     *
     * @param isEnabled true if airplane mode is enabled
     */
    fun setIsInAirplaneMode(isEnabled: Boolean) {
        CisUtility.log("BJTEST", "Setting the airplane mode to $isEnabled")
        isInAirplaneMode = isEnabled
    }


    //--------------------------------------------------
    // Observable Data
    //--------------------------------------------------

    /**
     * Flow stream containing all assessments stored in the Room database.
     *
     * Flow allows the UI to automatically react to database updates.
     * When the data changes, Compose recomposes the UI automatically.
     */
    val allAssessments: Flow<List<SkillsAssessmentSquashTechnical>> = repository.allAssessments


    //--------------------------------------------------
    // Database Operations
    //--------------------------------------------------

    /**
     * Inserts a new assessment into the database.
     *
     * Uses viewModelScope so the operation runs asynchronously
     * and does not block the UI thread.
     *
     * @param skillsAssessmentSquashTechnical assessment to insert
     */
    fun insert(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) =

        viewModelScope.launch {
            repository.insert(skillsAssessmentSquashTechnical)
        }


    /**
     * Updates an existing assessment in the database.
     *
     * @param skillsAssessmentSquashTechnical assessment containing updated data
     */
    fun update(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) =
        viewModelScope.launch {
            repository.update(skillsAssessmentSquashTechnical)
        }


    /**
     * Deletes an assessment from the database.
     *
     * @param skillsAssessmentSquashTechnical assessment to remove
     */
    fun delete(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) =
        viewModelScope.launch {
            repository.delete(skillsAssessmentSquashTechnical)
        }


    //--------------------------------------------------
    // API Synchronization
    //--------------------------------------------------

    /**
     * Synchronizes assessments with the remote REST API.
     *
     * If airplane mode is enabled, the sync will be prevented
     * and the user will be notified with a Toast message.
     *
     * If successful, data retrieved from the API is saved
     * into the Room database through the repository.
     *
     * @param context Required for displaying Toast messages
     */
    fun syncWithApi(context: Context) = viewModelScope.launch {

        CisUtility.log("BJTEST", "Starting syncWithApi airplane enabled: $isInAirplaneMode")

        try {

            if (checkAirplaneMode(context)) {

                // Device has connectivity — perform API sync
                CisUtility.log("BJTEST", "Syncing with API")

                withContext(Dispatchers.IO) {
                    repository.fetchAndSaveFromApi()
                }

                /*
Why updateAll(context) doesn’t always work
1. Emulator widget updates are unreliable
Sometimes ignores widget refresh requests
Can delay updates until the launcher “wakes up”
This is the #1 cause of “works sometimes”
                 */

                //When syncing, update the widget
                SquashHighScoreWidget().updateAll(context)

                Toast.makeText(
                    context,
                    "Sync triggered successfully",
                    Toast.LENGTH_SHORT
                ).show()

            }


        } catch (e: Exception) {

            Toast.makeText(
                context,
                "Exception occured during sync",
                Toast.LENGTH_SHORT
            ).show()

            // Handle and log any errors encountered during sync
            CisUtility.log("BJTEST", "Exception during API sync")

            e.printStackTrace()
        }
    }

    fun checkAirplaneMode(context: Context): Boolean {
        if (isInAirplaneMode) {
            // Prevent sync and notify user
            Toast.makeText(
                context,
                "Functionality limited in airplane mode",
                Toast.LENGTH_LONG
            ).show()

            CisUtility.log("BJTEST", "Cannot sync in airplane mode")
            return false;
        } else {
            return true;
        }
    }


    //--------------------------------------------------
    // Google Calendar Integration
    //--------------------------------------------------

    /**
     * Adds a squash assessment event to the user's Google Calendar.
     *
     * The method first checks if WRITE_CALENDAR permission
     * has been granted before attempting to create the event.
     *
     * @param assessment The assessment containing event details
     * @param context Required for permission checks and Toast messages
     */
    fun setCalendarEvent(
        assessment: SkillsAssessmentSquashTechnical,
        context: Context
    ) {

        // Check if the app has permission to write to the calendar
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_CALENDAR
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            //--------------------------------------------------
            // Permission Granted
            //--------------------------------------------------

            // Add event to Google Calendar
            CalendarEventBO.addCalendarEvent(context, assessment)


        } else {

            //--------------------------------------------------
            // Permission Denied
            //--------------------------------------------------

            Log.e("Permissions", "Cannot add event - Calendar permissions not granted.")

            Toast.makeText(
                context,
                "Cannot add event - Calendar permissions not granted.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun playMusic(start: Boolean, context: Context) {
        val intent = Intent(context, BackgroundMusicService::class.java)
        if (start) {
            context.startService(intent)
        } else {
            context.stopService(intent)
        }
    }

    /**
     * [FIRESTORE ADDITION] - Syncs all current Room assessments with Firestore.
     * Triggered by the Cloud FAB in SquashSkillsFabs. Passes the full assessment
     * list from the UI down through FirestoreRepository.syncToFirestore().
     *
     * @author Xavier Fudge
     * @date 2026-03-09
     */
    fun syncToFirestore(assessments: List<SkillsAssessmentSquashTechnical>, context:Context) =
        viewModelScope.launch {
            try {
                firestoreRepository.syncToFirestore(assessments)
                Toast.makeText(context, "Synced to Firestore. Note only open till Mary 2026.  ", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Firestore sync Failed.  Note on open till Mary 2026.  ", Toast.LENGTH_LONG).show()
            }
        }

    /**
     * [FIRESTORE ADDITION] - Merges Firestore records into the local Room database.
     * Utilizes OnConflictStrategy.IGNORE so existing local records are preserved,
     * and only new records from Firestore are inserted. Triggered by the CloudDownload FAB.
     *
     * @author Xavier Fudge
     * @date 2026-03-09
     */
    fun restoreFromFirestore(context:Context) = viewModelScope.launch {
        try {
            val assessments = firestoreRepository.restoreFromFirestore()
            repository.mergeFromFirestore(assessments)
            Toast.makeText(context, "Merged from Firestore.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Firestore Merge Failed:", Toast.LENGTH_LONG).show()
        }
    }

}


/**
 * SquashSkillsViewModelFactory
 *
 * Factory class used to create instances of SquashSkillsViewModel.
 *
 * Android requires a factory when a ViewModel constructor
 * needs parameters (such as a repository).
 *
 * This allows dependency injection of the repository when
 * the ViewModel is created.
 *
 * @param repository repository instance used by the ViewModel
 */
class SquashSkillsViewModelFactory(
    private val repository: SquashSkillsRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(SquashSkillsViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return SquashSkillsViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
