package ca.hccis.squash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.slideIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import bo.SkillsAssessmentSquashTechnicalBO
import ca.hccis.squash.ui.theme.Sprint1InitialApp_NavigationUIActivity_WithComposeTheme
import ca.hccis.squash.util.CisUtility
import entity.SkillsAssessmentSquashTechnical
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var keepSplash = true
    override fun onCreate(savedInstanceState: Bundle?) {

        // Install splash screen and keep it visible while `keepSplash` is true
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepSplash }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Sprint1InitialApp_NavigationUIActivity_WithComposeTheme {
                Sprint1InitialApp_NavigationUIActivity_WithComposeApp()
            }
        }

        // Start coroutine to delay splash screen removal
        lifecycleScope.launch {
            delay(2000) // Wait 3 seconds
            keepSplash = false // Allow splash screen to be dismissed
        }
    }
}

@PreviewScreenSizes
@Composable
fun Sprint1InitialApp_NavigationUIActivity_WithComposeApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            SkillsAssessmentForm(modifier = Modifier.padding(innerPadding))
//            Greeting(
//                name = "CIS2250",
//                modifier = Modifier.padding(innerPadding)
//            )
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    FAVORITES("Favorites", Icons.Default.Favorite),
    PROFILE("Profile", Icons.Default.AccountBox),
}

@Composable
fun SkillsAssessmentForm(
    modifier: Modifier = Modifier
) {
    var id by rememberSaveable { mutableStateOf("") }
    var assessmentDate by rememberSaveable { mutableStateOf(CisUtility.getTodayString("yyyy-MM-dd")) }
    var createdDateTime by rememberSaveable { mutableStateOf(CisUtility.getTodayString("yyyy-MM-dd hh:mm")) }
    var athleteName by rememberSaveable { mutableStateOf("Joe") }
    var assessorName by rememberSaveable { mutableStateOf("Julie") }
    var forehandDrives by rememberSaveable { mutableStateOf("1") }
    var backhandDrives by rememberSaveable { mutableStateOf("2") }
    var forehandVolleyMax by rememberSaveable { mutableStateOf("3") }
    var forehandVolleySum by rememberSaveable { mutableStateOf("4") }
    var backhandVolleyMax by rememberSaveable { mutableStateOf("5") }
    var backhandVolleySum by rememberSaveable { mutableStateOf("6") }

    // State to hold the saved result
    //var savedAssessment by remember { mutableStateOf<SkillsAssessmentSquashTechnical?>(null) }
    // --- List to store all saved assessments ---
    val savedAssessments = remember { mutableStateListOf<SkillsAssessmentSquashTechnical>() }


    Column(
        modifier = modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text("ID") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = assessmentDate,
            onValueChange = { assessmentDate = it },
            label = { Text("Assessment Date") }
        )

        OutlinedTextField(
            value = createdDateTime,
            onValueChange = { createdDateTime = it },
            label = { Text("Created Date/Time") }
        )

        OutlinedTextField(
            value = athleteName,
            onValueChange = { athleteName = it },
            label = { Text("Athlete Name") }
        )

        OutlinedTextField(
            value = assessorName,
            onValueChange = { assessorName = it },
            label = { Text("Assessor Name") }
        )

        OutlinedTextField(
            value = forehandDrives,
            onValueChange = { forehandDrives = it },
            label = { Text("Forehand Drives") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = backhandDrives,
            onValueChange = { backhandDrives = it },
            label = { Text("Backhand Drives") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = forehandVolleyMax,
            onValueChange = { forehandVolleyMax = it },
            label = { Text("Forehand Volley Max") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = forehandVolleySum,
            onValueChange = { forehandVolleySum = it },
            label = { Text("Forehand Volley Sum") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = backhandVolleyMax,
            onValueChange = { backhandVolleyMax = it },
            label = { Text("Backhand Volley Max") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = backhandVolleySum,
            onValueChange = { backhandVolleySum = it },
            label = { Text("Backhand Volley Sum") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        // --- Save Button ---
        Button(

            onClick = {
                val assessment = SkillsAssessmentSquashTechnical(
                    id = savedAssessments.size + 1,
                    assessmentDate = assessmentDate,
                    createdDateTime = createdDateTime,
                    athleteName = athleteName,
                    assessorName = assessorName,
                    forehandDrives = forehandDrives.toIntOrNull(),
                    backhandDrives = backhandDrives.toIntOrNull(),
                    forehandVolleyMax = forehandVolleyMax.toIntOrNull(),
                    forehandVolleySum = forehandVolleySum.toIntOrNull(),
                    backhandVolleyMax = backhandVolleyMax.toIntOrNull(),
                    backhandVolleySum = backhandVolleySum.toIntOrNull(),
                    0
                )

                SkillsAssessmentSquashTechnicalBO.calculateTechnicalScore(assessment)
                savedAssessments.add(assessment) // Add new assessment to the list

            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        // --- Display all saved assessments ---
        if (savedAssessments.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Saved Assessments:",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            savedAssessments.forEachIndexed { index, assessment ->
                Text(
                    text = buildString {
                        append(assessment.toString())
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEFEFEF))
                        .padding(12.dp)
                        .padding(bottom = 8.dp)
                )
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Column(

    ) {
        Text(
            text = "Hello $name!",
            modifier = modifier
        )
        Text(
            text = "Hello2 $name!",
            modifier = modifier
        )
    }

}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Sprint1InitialApp_NavigationUIActivity_WithComposeTheme {
        Greeting("CIS2250")
    }
}