
/**
 * GeminiScreen.kt
 *
 * This screen allows the user to ask questions about squash skills using
 * Google's Gemini AI model. The screen provides an input field where the
 * user can type a question, sends the question to Gemini, and displays
 * the response returned by the AI.
 *
 * The screen uses Jetpack Compose for UI and Kotlin coroutines for
 * asynchronous API communication.
 *
 * Author: Anthony Odu
 * Modified: BJM
 */

package ca.hccis.squash.screens.chatpage

// ----------------------------------------------------
// Layout Components
// ----------------------------------------------------
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

// ----------------------------------------------------
// Keyboard Interaction Support
// ----------------------------------------------------
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions

// ----------------------------------------------------
// Icons
// ----------------------------------------------------
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft

// ----------------------------------------------------
// Material3 UI Components
// ----------------------------------------------------
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

// ----------------------------------------------------
// Compose Runtime (State Management)
// ----------------------------------------------------
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

// ----------------------------------------------------
// UI Utilities
// ----------------------------------------------------
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// ----------------------------------------------------
// Application Config + Gemini API
// ----------------------------------------------------
import ca.hccis.squash.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel

// ----------------------------------------------------
// Coroutines (for async API calls)
// ----------------------------------------------------
import kotlinx.coroutines.launch


/**
 * MainMenuUI
 *
 * Reusable UI component containing:
 * - Instruction text
 * - User input field
 * - Button to send the question to Gemini
 * - Text area to display the response
 *
 * This component is separated from the main screen so that the UI logic
 * is reusable and easier to maintain.
 *
 * @param mainMenuInput Current text typed by the user
 * @param onValueChange Callback triggered when the text field changes
 * @param onProcess Callback executed when the user presses the button
 *                  or keyboard Done action
 * @param result Text returned from Gemini that will be displayed to the user
 */
@Composable
fun MainMenuUI(
    mainMenuInput: String,
    onValueChange: (String) -> Unit,
    onProcess: () -> Unit,
    result: String
) {

    //--------------------------------------------------
    // Instruction Section
    //--------------------------------------------------
    Column(
        modifier = Modifier.fillMaxWidth(0.95f),
        horizontalAlignment = Alignment.Start
    ) {

        // Instruction text explaining how to use the AI feature
        Text(
            "Ask away about squash skills (note you need to add GEMINI_API_KEY=yourkey in local.properties for this to work)",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(6.dp))
    }

    Spacer(modifier = Modifier.height(16.dp))


    //--------------------------------------------------
    // User Input Field
    //--------------------------------------------------
    OutlinedTextField(
        value = mainMenuInput,
        onValueChange = onValueChange,

        label = {
            Text(
                text = "e.g., ask a question about skills",
                style = MaterialTheme.typography.labelSmall
            )
        },

        modifier = Modifier.fillMaxWidth(0.95f),
        singleLine = true,

        // Configure keyboard behavior
        keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Text
        ),

        // When the user presses "Done" on the keyboard,
        // automatically send the question to Gemini
        keyboardActions = KeyboardActions(onDone = { onProcess() })
    )


    //--------------------------------------------------
    // Submit Button
    //--------------------------------------------------
    Button(
        onClick = onProcess,
        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
    ) {
        Text("Ask Gemini", style = MaterialTheme.typography.labelLarge)
    }


    //--------------------------------------------------
    // AI Response Display
    //--------------------------------------------------
    Text(result)
}


/**
 * GeminiScreen
 *
 * Main screen responsible for:
 * - Setting up the Gemini AI model
 * - Managing UI state
 * - Sending prompts to Gemini
 * - Displaying AI responses
 *
 * Uses a Scaffold layout that includes a top app bar and content area.
 *
 * @param modifier Layout modifier applied to the screen
 * @param back Callback used to navigate back to the previous screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiScreen(
    modifier: Modifier = Modifier,
    back: () -> Unit
) {

    //--------------------------------------------------
    // Screen Layout
    //--------------------------------------------------
    Scaffold(

        //--------------------------------------------------
        // Top Navigation Bar
        //--------------------------------------------------
        topBar = {
            TopAppBar(
                title = { Text("Ask AI about squash") },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),

                // Back button allowing the user to return to the previous screen
                navigationIcon = {
                    IconButton(onClick = back) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Back"
                        )
                    }
                },
            )
        }
    ) { paddingValues ->


        //--------------------------------------------------
        // Gemini API Setup
        //--------------------------------------------------

        /**
         * The Gemini API key is stored in local.properties for security.
         *
         * Example local.properties entry:
         * GEMINI_API_KEY=your_api_key_here
         *
         * This value is automatically exposed through BuildConfig.
         */

        val apiKey = BuildConfig.GEMINI_API_KEY

        // Initialize the Gemini generative model
        val generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = apiKey
        )


        //--------------------------------------------------
        // Coroutine Scope
        //--------------------------------------------------

        // Coroutine scope is required because network calls must run
        // asynchronously to avoid blocking the UI thread
        val coroutineScope = rememberCoroutineScope()


        //--------------------------------------------------
        // UI State Variables
        //--------------------------------------------------

        // Holds the text entered by the user
        val mainMenuInput = remember { mutableStateOf("") }

        // Stores the AI response that will be displayed on screen
        val resultState = remember { mutableStateOf("") }


        //--------------------------------------------------
        // Process User Input
        //--------------------------------------------------

        /**
         * Sends the user's question to the Gemini model and
         * updates the UI with the returned response.
         *
         * The prompt includes business rules describing how
         * squash skill scores are calculated so that Gemini
         * can provide meaningful answers.
         */
        val processUserInput = {

            coroutineScope.launch {

                val prompt =
                    """A user entered '${mainMenuInput.value}' answer given the following information
the user enters all of values, the program will calculate the overall points for the assessment. Each skill is entered provides points towards the overall technical score.

Fh and bh drives 15 points each
Fh and bh volley sum 5 points each
Fh and bh volley max 8 points each

Example technical score calculation:

forehandDrives * 15 + backhandDrives 15
+forehandVolleySum * 5 + backhandVolleySum * 5
+forehandVolleyMax * 8 + backhandVolleyMax 8
"""

                // Send prompt to Gemini AI
                val response = generativeModel.generateContent(prompt)

                // Clean formatting artifacts returned by the API
                val responseText: String? =
                    response.text?.replace("```json", "")?.replace("```", "")?.trim()

                // Clear the input field after the question is submitted
                mainMenuInput.value = ""

                // Display the AI response if available
                if (responseText != null) {
                    resultState.value = responseText
                }
            }
        }


        //--------------------------------------------------
        // Main Screen Layout
        //--------------------------------------------------
        Column(
            modifier = modifier.padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Display the reusable UI component
            MainMenuUI(
                mainMenuInput = mainMenuInput.value,
                onValueChange = { mainMenuInput.value = it },
                onProcess = { processUserInput() },
                result = resultState.value
            )

        }
    }
}
