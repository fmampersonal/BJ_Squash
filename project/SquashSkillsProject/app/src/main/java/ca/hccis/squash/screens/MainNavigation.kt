/**
 * MainNavigation.kt
 *
 * Handles navigation between screens in the Squash Skills application.
 *
 * This file defines:
 * 1. An enum `Screen` which represents the navigation routes used by the app.
 * 2. A composable function `MainNavigation` that sets up the Navigation
 *    architecture using Jetpack Compose Navigation.
 *
 * The navigation controller determines which composable screen should be
 * displayed based on the current route.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 */

package ca.hccis.squash.screens

import SquashHighScoreWidget
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.getString
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ca.hccis.squash.R
import ca.hccis.squash.bo.NotificationBO
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import ca.hccis.squash.screens.chatpage.GeminiScreen
import ca.hccis.squash.screens.squashskillsadd.AddSquashSkillScreen
import ca.hccis.squash.screens.squashskillslist.SquashSkillsListScreen
import ca.hccis.squash.screens.squashskillsqr.QrCodeSquashSkillsScreen
import ca.hccis.squash.utility.CisUtility
import ca.hccis.squash.viewmodel.SquashSkillsViewModel
import androidx.core.content.edit
import java.time.LocalDate


/**
 * Enum representing the navigation routes available in the application.
 *
 * Each enum value represents a unique destination (screen)
 * that the NavController can navigate to.
 *
 * @property route The route string used by the navigation controller.
 */
enum class Screen(val route: String) {
    MainScreen("main_screen"),
    AddSquashSkill("add_squash_skill"),
    QrCodeBusPass("qr_code_bus_pass"),
    GeminiPage("gemini_page")
}

/**
 * MainNavigation
 *
 * This composable function sets up the navigation system for the application.
 *
 * It uses a NavHost with routes defined in the Screen enum and determines
 * which composable screen to display depending on navigation events.
 *
 * Responsibilities:
 * - Observe database changes through the ViewModel
 * - Pass data to screens
 * - Handle navigation between screens
 * - Trigger actions such as API sync, delete, edit, and share
 *
 * @param squashSkillsViewModel ViewModel responsible for database and API operations
 * @param notificationBO Business object used to trigger notifications
 * @param windowSize Used to adapt UI layout depending on screen size
 */
@SuppressLint("MutableCollectionMutableState")
@Composable
fun MainNavigation(
    squashSkillsViewModel: SquashSkillsViewModel,
    notificationBO: NotificationBO,
    windowSize: WindowSizeClass,
) {

    /**
     * Navigation controller responsible for switching screens.
     */
    val navController = rememberNavController()

    /**
     * Holds the currently selected assessment.
     * Used when editing or viewing details of an assessment.
     */
    var assessment: SkillsAssessmentSquashTechnical? = null

    /**
     * Collect all assessments from the Room database as Compose state.
     * When the database updates, the UI will automatically refresh.
     */
    val allAssessments = squashSkillsViewModel.allAssessments
        .collectAsState(initial = emptyList()).value

    /**
     * Access Android context for features such as
     * Toast messages and launching Intents.
     */
    val context = LocalContext.current

    //--------------------------------------------------
    // Shared Preferences
    //--------------------------------------------------

    val sharedPref = context.getSharedPreferences(getString(context,R.string.last_assessor_name), Context.MODE_PRIVATE) ?: return

    val lastAssessorName = sharedPref.getString(getString(context, R.string.last_assessor_name), "")
    Log.d("BJM Shared Preferences", "Last assessor name: $lastAssessorName")



    /**
     * Stores the most recently deleted assessment.
     * This allows an undo operation if the user chooses to restore it.
     */
    var recentlyDeletedAssessment: SkillsAssessmentSquashTechnical? = null


    /**
     * NavHost defines all navigation routes for the application.
     *
     * startDestination indicates which screen loads first when the app starts.
     */
    NavHost(navController = navController, startDestination = Screen.MainScreen.route) {

        /**
         * MAIN SCREEN
         *
         * Displays the list of squash skill assessments.
         * Users can:
         * - Add new assessments
         * - Edit existing ones
         * - Delete assessments
         * - Sync with the API
         * - Share assessments
         * - Open the AI chat page
         */
        composable(Screen.MainScreen.route) {

            CisUtility.log("BJTEST", "MainNavigation checking list.")

            SquashSkillsListScreen(
                assessments = allAssessments, // Data observed from Room database

                /**
                 * Triggered when the Floating Action Button (FAB) is pressed.
                 * Navigates to the AddSquashSkill screen.
                 */
                onAddPassClick = {
                    if (squashSkillsViewModel.checkAirplaneMode(context)) {
                        //Service - turn on service
                        squashSkillsViewModel.playMusic(true, context)
                        assessment = SkillsAssessmentSquashTechnical()

                        //Shared Preferences
                        //Set last assessor name based on what is on the assessment filled out.
                        //Assumption that the user will be adding assessments as the same assessor consistently.
                        assessment!!.assessorName = lastAssessorName
                        assessment!!.assessmentDate = LocalDate.now().toString() //also default date to today

                        navController.navigate(Screen.AddSquashSkill.route)
                    }
                },

                /**
                 * Synchronizes local data with the remote API.
                 */
                onSyncClick = {
                    squashSkillsViewModel.syncWithApi(context)
                },

                /**
                 * Triggered when the user chooses to edit an assessment.
                 */
                onEdit = { selectedAssessment ->
                    assessment = selectedAssessment
                    navController.navigate(Screen.AddSquashSkill.route)
                },

                /**
                 * Triggered when the user wants to generate a QR code
                 * for the selected assessment.
                 */
                onQrCode = { selectedAssessment ->
                    assessment = selectedAssessment
                    navController.navigate(Screen.QrCodeBusPass.route)
                },


                /**
                 * Deletes the selected assessment from the database.
                 */
                onDelete = { selectedAssessment ->
                    if (squashSkillsViewModel.checkAirplaneMode(context)) {
                        //TODO FUTURE:  Don't want to allow delete click if airplane mode is ont
                        recentlyDeletedAssessment = assessment
                        squashSkillsViewModel.delete(selectedAssessment)
                    }
                },

                /**
                 * Restores a previously deleted assessment.
                 */
                onUndoDelete = { deletedAssessment ->
                    recentlyDeletedAssessment = null
                    squashSkillsViewModel.insert(deletedAssessment)
                },

                /**
                 * Shares assessment information using Android's share intent.
                 * Allows sending assessment details via email, messaging apps, etc.
                 */
                onShare = { selectedAssessment ->

                    if (squashSkillsViewModel.checkAirplaneMode(context)) {
                        val messageIntro = "Here are the details of the entity:\n"

                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(
                                Intent.EXTRA_TEXT,
                                messageIntro + selectedAssessment.toString()
                            )
                            putExtra(
                                Intent.EXTRA_SUBJECT,
                                "Assessment#" + selectedAssessment.id + " for " + selectedAssessment.athleteName
                            )
                            type = "text/plain"
                        }

                        val shareIntent = Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    }
                },

                /**
                 * Opens the Gemini AI chat screen.
                 */
                onChatClick = {
                    if (squashSkillsViewModel.checkAirplaneMode(context)) {
                        navController.navigate(Screen.GeminiPage.route)
                    }
                },
                // [FIRESTORE ADDITION] - Passes current assessment list to Firestore sync.
                onSyncToFirestoreClick = {
                    squashSkillsViewModel.syncToFirestore(allAssessments, context)
                },
                // [FIRESTORE ADDITION] - Triggers restore from Firestore into Room.
                onRestoreFromFirestoreClick = {
                    squashSkillsViewModel.restoreFromFirestore(context)
                },

                windowSize = windowSize
            )
        }

        /**
         * ADD / EDIT ASSESSMENT SCREEN
         *
         * Allows users to create a new assessment or edit an existing one.
         */
        composable(Screen.AddSquashSkill.route) {

            AddSquashSkillScreen(

                // Pass currently selected assessment
                squashSkill = assessment,

                /**
                 * Called when a new or edited assessment is saved.
                 */
                onSquashSkillAdded = { newAssessment ->

                    //Dont try to add if in Airplane mode
                    if (squashSkillsViewModel.checkAirplaneMode(context)) {

                        if (assessment!!.id == 0) {

                            /**
                             * Insert new assessment.
                             */

                            squashSkillsViewModel.insert(newAssessment)

                            /**
                             * Add a calendar reminder for the assessment.
                             */
                            squashSkillsViewModel.setCalendarEvent(newAssessment, context)

                            sharedPref.edit {
                                putString(getString(context, R.string.last_assessor_name), newAssessment.assessorName)
                                Log.d("BJM Shared Preferences", "Last assessor name (after add): $newAssessment.assessorName")
                            }

                        } else {

                            /**
                             * Update existing assessment.
                             */
                            val assessmentIndex = allAssessments.indexOfFirst {
                                it.id == assessment!!.id
                            }

                            squashSkillsViewModel.update(newAssessment)
                        }

                        //When syncing, update the widget
                        squashSkillsViewModel.syncWithApi(context)


                        /**
                         * Finished adding/editing assessment. Turn off service.
                         */

                        squashSkillsViewModel.playMusic(false, context)

                        /**
                         * Send notification after saving an assessment.
                         */
                        notificationBO.sendNotification(
                            "Assessment for ${newAssessment.athleteName}",
                            "Assessment for ${newAssessment.athleteName} created ${newAssessment.assessmentDate}",
                            "squash_notifications"
                        )

                        /**
                         * Reset selected assessment.
                         */
                        assessment = SkillsAssessmentSquashTechnical()

                        /**
                         * Navigate back to the main screen.
                         */
                        navController.navigateUp()
                    }
                },

                /**
                 * Handles back navigation from the add/edit screen.
                 */
                back = {
                    //Service -  turn off service
                    squashSkillsViewModel.playMusic(false, context)
                    navController.navigateUp()
                }
            )
        }

        /**
         * QR CODE SCREEN (Currently disabled / placeholder)
         */
        composable(Screen.QrCodeBusPass.route) {

            // Future implementation for QR code display
            QrCodeSquashSkillsScreen (
                assessment = assessment,
                back = {
                    navController.navigateUp()
                }
            )
        }

        /**
         * GEMINI CHAT SCREEN
         *
         * Displays the AI chat interface where users can interact
         * with the Gemini AI assistant.
         */
        composable(Screen.GeminiPage.route) {

            GeminiScreen(
                modifier = Modifier.padding(16.dp),
                back = {
                    navController.navigateUp()
                }
            )
        }
    }
}