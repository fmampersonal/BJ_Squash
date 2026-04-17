/**
 * GetAssessmentInformationFormScreen.kt
 *
 * Description: Enhanced the GetInformationForm with additional fields for address, city, preferred route,
 * rural route validity, length of pass, and start date, with error handling and validation for each.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 */

package ca.hccis.squash.screens.components

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import ca.hccis.squash.utility.Dimensions
import androidx.compose.ui.Modifier
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import ca.hccis.squash.ui.form.FormOutlinedTextField
import java.time.LocalDate
import kotlin.text.isBlank
import kotlin.text.toIntOrNull
import kotlin.text.trim
import kotlin.text.trimIndent


/**
 * Composable function to display a form for collecting information about an assessment.
 *
 * The form includes fields for name, address, city, preferred route, pass type, rural route validity,
 * length of pass, and start date. A submit button triggers the `onSubmit` callback with the collected data.
 *
 * @param paddingValues Optional padding values to be applied to the form.
 * @param onSubmit Callback function triggered when the form is submitted. It receives the collected data
 *                 as parameters including `id`, `name`, `address`, `city`, `preferredRoute`,
 *                 `passType`, `validForRuralRoute`, `lengthOfPass`, and `startDate`.
 */
@Composable
fun GetAssessmentInformationForm(
    paddingValues: PaddingValues,
    squashSkill: SkillsAssessmentSquashTechnical? = null,
    onSubmit: (
        assessmentDate: String,
        athleteName: String,
        assessorName: String,
        forehandDrives: Int,
        backhandDrives: Int,
        forehandVolleyMax: Int,
        forehandVolleySum: Int,
        backhandVolleyMax: Int,
        backhandVolleySum: Int
    ) -> Unit
) {
    // State variables for the form fields
    var assessmentDate by remember { mutableStateOf(squashSkill?.assessmentDate ?: "") }
    var athleteName by remember { mutableStateOf(squashSkill?.athleteName ?: "") }
    var assessorName by remember { mutableStateOf(squashSkill?.assessorName ?: "") }
    var forehandDrives by remember { mutableStateOf((squashSkill?.forehandDrives ?: "").toString()) }
    var backhandDrives by remember { mutableStateOf((squashSkill?.backhandDrives ?: "").toString()) }
    var forehandVolleyMax by remember {
        mutableStateOf(
            (squashSkill?.forehandVolleyMax ?: "").toString()
        )
    }
    var forehandVolleySum by remember {
        mutableStateOf(
            (squashSkill?.forehandVolleySum ?: "").toString()
        )
    }
    var backhandVolleyMax by remember {
        mutableStateOf(
            (squashSkill?.backhandVolleyMax ?: "").toString()
        )
    }
    var backhandVolleySum by remember {
        mutableStateOf(
            (squashSkill?.backhandVolleySum ?: "").toString()
        )
    }

    // State variables for validation errors
    var assessmentDateError by remember { mutableStateOf(false) }
    var athleteNameError by remember { mutableStateOf(false) }
    var assessorNameError by remember { mutableStateOf(false) }
    var forehandDrivesError by remember { mutableStateOf(false) }
    var backhandDrivesError by remember { mutableStateOf(false) }
    var forehandVolleyMaxError by remember { mutableStateOf(false) }
    var forehandVolleySumError by remember { mutableStateOf(false) }
    var backhandVolleyMaxError by remember { mutableStateOf(false) }
    var backhandVolleySumError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxWidth()
            .padding(Dimensions.space16)
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Dimensions.space16)
    ) {
        DatePickerField(
            label = "Assessment Date",
            selectedDate = assessmentDate,
            isError = assessmentDateError
        ) { date ->
            assessmentDate = date
            assessmentDateError = !isDateValid(date)
        }
        if (assessmentDateError) InputError("Assessment Date is required and cannot be in the future")

        FormOutlinedTextField(
            value = athleteName,
            onValueChange = {
                athleteName = it
                athleteNameError = !isStringValid(it)
            },
            label = "Athlete Name",
            isError = athleteNameError,
            errorMessage = "Required",
            modifier = Modifier.fillMaxWidth()
        )
     //   if (athleteNameError) InputError("Athlete Name is required")

        FormOutlinedTextField(
            value = assessorName,
            onValueChange = {
                assessorName = it
                assessorNameError = !isStringValid(it)
            },
            label = "Assessor Name",
            isError = assessorNameError,
            errorMessage = "Required",
            modifier = Modifier.fillMaxWidth()
        )

        FormNumberField(
            value = forehandDrives,
            onValueChange = {
                forehandDrives = it
                forehandDrivesError = !isIntValid(it)
            },
            label = "Forehand Drives",
            isError = forehandDrivesError,
            errorMessage = "Must be a positive number",
            modifier = Modifier.fillMaxWidth()
        )

        FormNumberField(
            value = backhandDrives,
            onValueChange = {
                backhandDrives = it
                backhandDrivesError = !isIntValid(it)
            },
            label = "Backhand Drives",
            isError = backhandDrivesError,
            errorMessage = "Must be a positive number",
            modifier = Modifier.fillMaxWidth()
        )

        FormNumberField(
            value = forehandVolleyMax,
            onValueChange = {
                forehandVolleyMax = it
                forehandVolleyMaxError = !isIntValid(it)
            },
            label = "Forehand Volley Max",
            isError = forehandVolleyMaxError,
            errorMessage = "Must be a positive number",
            modifier = Modifier.fillMaxWidth()
        )

        FormNumberField(
            value = forehandVolleySum,
            onValueChange = {
                forehandVolleySum = it
                forehandVolleySumError = !isIntValid(it)
            },
            label = "Forehand Volley Sum",
            isError = forehandVolleySumError,
            errorMessage = "Must be a positive number",
            modifier = Modifier.fillMaxWidth()
        )

        FormNumberField(
            value = backhandVolleyMax,
            onValueChange = {
                backhandVolleyMax = it
                backhandVolleyMaxError = !isIntValid(it)
            },
            label = "Backhand Volley Max",
            isError = backhandVolleyMaxError,
            errorMessage = "Must be a positive number",
            modifier = Modifier.fillMaxWidth()
        )

        FormNumberField(
            value = backhandVolleySum,
            onValueChange = {
                backhandVolleySum = it
                backhandVolleySumError = !isIntValid(it)
            },
            label = "Backhand Volley Sum",
            isError = backhandVolleySumError,
            errorMessage = "Must be a positive number",
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                // Manually set errors for Date and String fields since they are empty by default.
                // In case the user didn't interact with the inputs these errors will not be set.
                // Int fields have a default of 0, so they are already valid by default.
                assessmentDateError = !isDateValid(assessmentDate)
                athleteNameError = !isStringValid(athleteName)
                assessorNameError = !isStringValid(assessorName)

                if (!assessmentDateError && !athleteNameError && !assessorNameError &&
                    !forehandDrivesError && !backhandDrivesError && !forehandVolleyMaxError &&
                    !forehandVolleySumError && !backhandVolleyMaxError && !backhandVolleySumError
                ) {
                    // Only submit the form if all fields are valid

                    onSubmit(
                        assessmentDate,
                        athleteName,
                        assessorName,
                        forehandDrives.toIntOrNull() ?: 0,
                        backhandDrives.toIntOrNull() ?: 0,
                        forehandVolleyMax.toIntOrNull() ?: 0,
                        forehandVolleySum.toIntOrNull() ?: 0,
                        backhandVolleyMax.toIntOrNull() ?: 0,
                        backhandVolleySum.toIntOrNull() ?: 0
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }
        Spacer(modifier = Modifier.height(Dimensions.space16))
    }
}

fun isDateValid(value: String): Boolean {
    return !value.isBlank() && !LocalDate.parse(value.trim()).isAfter(LocalDate.now())
}

fun isStringValid(value: String): Boolean {
    return !value.isBlank()
}

fun isIntValid(value: String): Boolean {
    val number = value.toIntOrNull()
    return number != null && number >= 0
}

/**
 * Preview composable to show the GetAssessmentInformationForm in both dark and light modes.
 */
@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_YES
)
@Preview(
    name = "Light Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_NO
)
@Composable
fun GetAssessmentInformationFormPreview() {
    // Preview with a function to print the form details when submitted
    GetAssessmentInformationForm(
        paddingValues = PaddingValues(),
        squashSkill = SkillsAssessmentSquashTechnical()
    ) { assessmentDate,
        athleteName,
        assessorName,
        forehandDrives,
        backhandDrives,
        forehandVolleyMax,
        forehandVolleySum,
        backhandVolleyMax,
        backhandVolleySum ->

        val result = """
            ASSESSMENT REPORT
            -----------------
            Date: $assessmentDate
            Athlete: $athleteName
            Assessor: $assessorName
            
            DRIVES
            - Forehand: $forehandDrives
            - Backhand: $backhandDrives
            
            VOLLEYS
            - Forehand: Max ($forehandVolleyMax), Total ($forehandVolleySum)
            - Backhand: Max ($backhandVolleyMax), Total ($backhandVolleySum)
        """.trimIndent()

        println(result)
    }
}
