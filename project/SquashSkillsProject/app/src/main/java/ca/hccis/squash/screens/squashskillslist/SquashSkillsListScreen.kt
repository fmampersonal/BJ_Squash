/**
 * SquashSkillsList.kt
 *
 * Displays the main screen of the  application.
 *
 * This screen includes a top app bar, a floating action button (FAB) for navigating
 * to the "Add" screen, and a list of assessments.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 * @modified BJM 20260115 Squash related
 */

package ca.hccis.squash.screens.squashskillslist

// Layout composables used to arrange UI elements vertically and horizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

// Material3 UI components used for structure and styling
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

// Classes used for responsive design depending on screen width
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

// Compose runtime utilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

// UI alignment and layout modifiers
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Entity representing a squash skills assessment
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical

// Coroutine support for asynchronous operations
import kotlinx.coroutines.launch


/**
 * HomeScreen
 *
 * The main screen of the application that displays the list of entities
 * and includes floating action buttons to perform actions such as
 * adding new assessments, syncing data, chatting, etc.
 *
 * @param assessments The list of assessments to display in the list.
 * @param onAddPassClick Callback triggered when the Add FAB is clicked.
 * @param onSyncClick Callback triggered when the Sync FAB is clicked.
 * @param onEdit Callback triggered when the user chooses to edit an assessment.
 * @param onQrCode Callback triggered when the user generates a QR code.
 * @param onDelete Callback triggered when an assessment is deleted.
 * @param onUndoDelete Callback triggered when a delete action is undone.
 * @param onShare Callback triggered when the user shares an assessment.
 * @param onChatClick Callback triggered when the chat feature is opened.
 * @param windowSize Provides screen size information for responsive layouts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquashSkillsListScreen(
    assessments: List<SkillsAssessmentSquashTechnical>, // List of assessments to display
    onAddPassClick: () -> Unit, // Callback for navigating to add assessment screen
    onSyncClick: () -> Unit, // Callback to synchronize data with an API
    onEdit: (SkillsAssessmentSquashTechnical) -> Unit, // Callback for editing an assessment
    onQrCode: (SkillsAssessmentSquashTechnical) -> Unit, // Callback for generating QR code
    onDelete: (SkillsAssessmentSquashTechnical) -> Unit, // Callback for deleting an assessment
    onUndoDelete: (SkillsAssessmentSquashTechnical) -> Unit, // Callback for undoing a delete
    onShare: (SkillsAssessmentSquashTechnical) -> Unit, // Callback for sharing an assessment
    onChatClick: () -> Unit, // Callback to open chat screen
    onSyncToFirestoreClick: () -> Unit, // Callback for syncing to Firestore
    onRestoreFromFirestoreClick: () -> Unit,
    windowSize: WindowSizeClass // Used to determine layout based on screen size

) {

    //******************************************************************************************
    // This object manages the Snackbar UI state.
    // It controls when a snackbar message appears and whether an action was taken.
    //******************************************************************************************
    val snackbarHostState = remember { SnackbarHostState() }

    // Coroutine scope used to run asynchronous tasks such as displaying snackbars
    val coroutineScope = rememberCoroutineScope()

    // Scaffold provides the main layout structure for the screen
    // It supports common UI patterns such as top bars, floating buttons, and snackbars
    Scaffold(

        // Top App Bar displayed at the top of the screen
        topBar = {

            TopAppBar(
                // Title displayed in the top app bar
                title = { Text("Assessment List") },

                // Defines the color scheme for the top app bar
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary, // Background color
                    titleContentColor = MaterialTheme.colorScheme.onPrimary, // Title text color
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },


        // Floating Action Buttons (FABs)
        floatingActionButton = {

            // Layout of FABs depends on the screen width (responsive UI)

            when (windowSize.widthSizeClass) {

                // For large screens such as tablets or landscape layouts
                WindowWidthSizeClass.Expanded -> {

                    // Use a horizontal row layout
                    Row(modifier = Modifier.fillMaxWidth()) {

                        // Push buttons to the right side of the screen
                        Spacer(Modifier.weight(1f))

                        // Custom composable that displays the set of FABs
                        SquashSkillsFabs(
                            onChatClick = onChatClick,
                            onSyncClick = onSyncClick,
                            onAddPassClick = onAddPassClick,
                            onSyncToFirestoreClick = onSyncToFirestoreClick,
                            onRestoreFromFirestoreClick = onRestoreFromFirestoreClick
                        )
                    }
                }
            }


            // Layout configuration for smaller screens
            when (windowSize.widthSizeClass) {

                // Reference article for Compose layouts
                // https://dev.to/bestremoteteam/complete-guide-to-layouts-in-compose-android-jetpack-compose-223n

                // For phones or narrow screens
                WindowWidthSizeClass.Compact -> {

                    // Use a vertical column layout for the FABs
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {

                        // Display the floating action buttons
                        SquashSkillsFabs(
                            onChatClick = onChatClick,
                            onSyncClick = onSyncClick,
                            onAddPassClick = onAddPassClick,
                            onSyncToFirestoreClick = onSyncToFirestoreClick,
                            onRestoreFromFirestoreClick = onRestoreFromFirestoreClick
                        )
                    }
                }
            }
        },

        // Snackbar host is responsible for displaying snackbar messages
        // Snackbars usually appear near the bottom of the screen
        snackbarHost = { SnackbarHost(snackbarHostState) }

    ) { paddingValues ->

        // Display the list of squash assessments
        // Padding values come from the Scaffold to avoid overlapping the app bar or FABs
        SquashSkillsList(
            assessments = assessments,
            modifier = Modifier.padding(paddingValues),

            // Callback triggered when the user edits an assessment
            onEdit = onEdit,

            // Callback triggered when a QR code is requested
            onQrCode = onQrCode,

            // Delete handler
            onDelete = { assessment ->

                // Perform the delete action in the parent view model or data layer
                onDelete(assessment)

                // Show a snackbar message allowing the user to undo the deletion
                coroutineScope.launch {

                    val result = snackbarHostState.showSnackbar(
                        message = "Assessment deleted", // Message shown in snackbar
                        actionLabel = "Undo", // Button label shown in snackbar
                        duration = SnackbarDuration.Short // Snackbar display time
                    )

                    // If the user clicks the Undo button
                    if (result == SnackbarResult.ActionPerformed) {

                        // Restore the deleted assessment
                        onUndoDelete(assessment)
                    }
                }
            },

            // Callback for sharing an assessment
            onShare = onShare
        )

    }
}