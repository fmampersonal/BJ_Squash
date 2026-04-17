/**
 * MainActivity.kt
 *
 * Entry point of the Squash Skills Android application.
 *
 * Responsibilities of this activity include:
 * - Initializing the database and repository
 * - Creating the ViewModel
 * - Registering broadcast receivers (airplane mode detection)
 * - Creating notification channels
 * - Handling runtime permissions (calendar access)
 * - Launching the Jetpack Compose UI
 *
 * This activity acts primarily as an application bootstrap class
 * that prepares dependencies and then loads the Compose navigation system.
 */

package ca.hccis.squash

//--------------------------------------------------
// Android Framework Imports
//--------------------------------------------------
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast

//--------------------------------------------------
// AndroidX Activity + Compose Support
//--------------------------------------------------
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

//--------------------------------------------------
// Window Size Support (Responsive Layouts)
//--------------------------------------------------
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass

//--------------------------------------------------
// Permission Utilities
//--------------------------------------------------
import androidx.core.content.ContextCompat

//--------------------------------------------------
// ViewModel Support
//--------------------------------------------------
import androidx.lifecycle.ViewModelProvider

//--------------------------------------------------
// Business Objects
//--------------------------------------------------
import ca.hccis.squash.bo.NotificationBO
import ca.hccis.squash.bo.SplashScreenBO

//--------------------------------------------------
// Broadcast Receiver
//--------------------------------------------------
import ca.hccis.squash.broadcast.receiver.AirplaneModeReceiver

//--------------------------------------------------
// Database + Repository
//--------------------------------------------------
import ca.hccis.squash.db.SquashSkillsDatabase
import ca.hccis.squash.db.SquashSkillsRepository

//--------------------------------------------------
// Entities
//--------------------------------------------------

//--------------------------------------------------
// Networking
//--------------------------------------------------
import ca.hccis.squash.network.ApiClient

//--------------------------------------------------
// Navigation
//--------------------------------------------------
import ca.hccis.squash.screens.MainNavigation


//--------------------------------------------------
// Theme
//--------------------------------------------------
import ca.hccis.squash.ui.theme.SquashAppTheme

//--------------------------------------------------
// ViewModel
//--------------------------------------------------
import ca.hccis.squash.viewmodel.SquashSkillsViewModel
import ca.hccis.squash.viewmodel.SquashSkillsViewModelFactory


/**
 * MainActivity
 *
 * The main Android activity that launches the application UI.
 * It sets up required system components before loading the Compose navigation system.
 */
class MainActivity : ComponentActivity() {

    //--------------------------------------------------
    // Broadcast Receiver
    //--------------------------------------------------

    /**
     * Broadcast receiver used to detect changes to airplane mode.
     *
     * The `lateinit` keyword indicates that this variable will
     * be initialized later during runtime before it is used.
     *
     * Reference:
     * GeeksForGeeks - Kotlin lateinit explanation
     */
    private lateinit var airplaneModeReceiver: AirplaneModeReceiver


    /**
     * Called when the activity is first created.
     *
     * This method performs all application initialization tasks.
     */
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //--------------------------------------------------
        // Splash Screen
        //--------------------------------------------------

        // Displays a splash screen while the app initializes
        SplashScreenBO.handleSplashScreen(this)


        //--------------------------------------------------
        // Runtime Permission Request
        //--------------------------------------------------

        // Request calendar permissions early to avoid runtime failures
        requestCalendarPermission { isGranted ->
            if (isGranted) {
                Log.d("Permissions", "Calendar permissions granted.")
            } else {
                Toast.makeText(
                    this,
                    "Calendar permissions are required for reminders!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }


        //--------------------------------------------------
        // Database Initialization
        //--------------------------------------------------

        /**
         * Room database instance.
         *
         * This acts as the application's single source of truth
         * for locally stored squash assessment data.
         */
        val database = SquashSkillsDatabase.getInstance(applicationContext)


        //--------------------------------------------------
        // Repository Initialization
        //--------------------------------------------------

        /**
         * Repository coordinates data access between:
         * - Local Room database
         * - Remote REST API
         *
         * It receives:
         * 1. DAO for database operations
         * 2. Retrofit API service for network calls
         */
        val repository = SquashSkillsRepository(
            database.squashSkillsDao,
            ApiClient.api
        )


        //--------------------------------------------------
        // ViewModel Initialization
        //--------------------------------------------------

        val viewModelFactory = SquashSkillsViewModelFactory(repository)

        val squashSkillsViewModel =
            ViewModelProvider(this, viewModelFactory)[SquashSkillsViewModel::class.java]

        //Setting initial status for airplane mode.
        if (isAirplaneModeOn(applicationContext)) {
            Log.d("Network", "Airplane mode is ON")
            squashSkillsViewModel.setIsInAirplaneMode(true)
        } else {
            Log.d("Network", "Airplane mode is OFF")
            squashSkillsViewModel.setIsInAirplaneMode(false)
        }


        //--------------------------------------------------
        // Broadcast Receiver Setup
        //--------------------------------------------------

        // Initialize the receiver
        airplaneModeReceiver = AirplaneModeReceiver()

        // Provide the ViewModel reference to the receiver
        airplaneModeReceiver.setViewModel(squashSkillsViewModel)

        // Register receiver to detect airplane mode changes
        val intentFilter =
            android.content.IntentFilter(android.content.Intent.ACTION_AIRPLANE_MODE_CHANGED)

        registerReceiver(airplaneModeReceiver, intentFilter)


        //--------------------------------------------------
        // Notification Channel Creation
        //--------------------------------------------------

        /**
         * Android requires notification channels for devices
         * running Android 8.0 (API 26) and above.
         *
         * NotificationBO handles the channel creation logic.
         */
        val notificationBO: NotificationBO = NotificationBO(this)
        notificationBO.createNotificationChannel()


        //--------------------------------------------------
        // Compose UI Setup
        //--------------------------------------------------

        enableEdgeToEdge()

        setContent {

            // Determine screen size class for responsive layouts
            val windowSizeClass = calculateWindowSizeClass(this)

            SquashAppTheme {

                // Launch the main navigation graph
                MainNavigation(
                    squashSkillsViewModel,
                    notificationBO,
                    windowSizeClass
                )
            }
        }
    }


    //--------------------------------------------------
    // Activity Lifecycle
    //--------------------------------------------------

    override fun onPause() {
        super.onPause()

        // Log lifecycle event for debugging
        println("BJM onPause of MainActivity is running")
    }


    //--------------------------------------------------
    // Permission Request Launcher
    //--------------------------------------------------

    /**
     * ActivityResultLauncher used to request multiple permissions
     * and handle the result asynchronously.
     */
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val writeGranted = permissions[Manifest.permission.WRITE_CALENDAR] ?: false
        val readGranted = permissions[Manifest.permission.READ_CALENDAR] ?: false

        if (writeGranted && readGranted) {

            Log.d("Permissions", "Calendar permissions granted.")

            Toast.makeText(
                this,
                "Calendar Permission Granted",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            Log.e("Permissions", "Calendar permissions denied.")

            Toast.makeText(
                this,
                "Calendar Permission Denied. Cannot set reminders.",
                Toast.LENGTH_LONG
            ).show()
        }
    }


    //--------------------------------------------------
    // Permission Helper Function
    //--------------------------------------------------

    /**
     * Requests calendar permissions if they have not already been granted.
     *
     * @param callback Returns true if permission exists.
     */
    private fun requestCalendarPermission(callback: (Boolean) -> Unit) {

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_CALENDAR
            ) == PackageManager.PERMISSION_GRANTED &&

            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_CALENDAR
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            Log.d("Permissions", "Calendar permissions already granted.")
            callback(true)

        } else {

            Log.d("Permissions", "Requesting Calendar permissions.")

            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.WRITE_CALENDAR,
                    Manifest.permission.READ_CALENDAR
                )
            )

            callback(false)
        }
    }

    fun isAirplaneModeOn(context: Context): Boolean {
        return Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.AIRPLANE_MODE_ON,
            0
        ) != 0
    }


//    //--------------------------------------------------
//    // Calendar Reminder Function
//    //--------------------------------------------------
//
//    /**
//     * Adds a Bus Pass reminder to the user's Google Calendar.
//     *
//     * The reminder will only be added if WRITE_CALENDAR permission
//     * has been granted.
//     *
//     * @param busPass bus pass containing event information
//     */
//    private fun addBusPassAndSetReminder(busPass: BusPass) {
//
//        if (
//            ContextCompat.checkSelfPermission(
//                this,
//                Manifest.permission.WRITE_CALENDAR
//            ) == PackageManager.PERMISSION_GRANTED
//        ) {
//
//            // Add event to Google Calendar
//            BusPassBO.addBusPassReminder(this, busPass)
//
//            Toast.makeText(
//                this,
//                "Bus Pass Reminder Set in Google Calendar",
//                Toast.LENGTH_SHORT
//            ).show()
//
//        } else {
//
//            Log.e("Permissions", "Cannot add reminder - Calendar permissions not granted.")
//
//            Toast.makeText(
//                this,
//                "Cannot add reminder - Calendar permissions not granted.",
//                Toast.LENGTH_LONG
//            ).show()
//        }
//    }

}
