/**
 * AddSquashSkillScreen.kt
 *
 * Provides a screen for adding a new bus pass in the Bus Pass Manager application.
 *
 * This screen includes a form to collect user input for creating a new bus pass.
 * Upon submission, the calculated cost is added, and the new bus pass is passed
 * back to the parent component via a callback.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 * @Modified: 2026-01-15 sgottemsmai Convert AddBusPass to AddSquashSkill
 */

package ca.hccis.squash.screens.squashskillsadd

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import ca.hccis.squash.bo.SkillsAssessmentSquashTechnicalBO
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import ca.hccis.squash.screens.components.GetAssessmentInformationForm
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * AddSquashSkillScreen
 *
 * Displays a form for adding a new bus pass. Collects user input for various
 * fields like name, address, city, and calculates the cost based on the input.
 *
 * @param onSquashSkillAdded A callback triggered after the new bus pass is created and calculated.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSquashSkillScreen(
    squashSkill: SkillsAssessmentSquashTechnical? = null,
    onSquashSkillAdded: (SkillsAssessmentSquashTechnical) -> Unit,
    back: () -> Unit
) {
    Scaffold(
        //containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Add Squash Skill") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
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
        GetAssessmentInformationForm(
            paddingValues = paddingValues,
            squashSkill = squashSkill,
        ) { assessmentDate,
            athleteName,
            assessorName,
            forehandDrives,
            backhandDrives,
            forehandVolleyMax,
            forehandVolleySum,
            backhandVolleyMax,
            backhandVolleySum ->
            val newSquashSkill = squashSkill?.copy(
                assessmentDate = assessmentDate,
                athleteName = athleteName,
                assessorName = assessorName,
                forehandDrives = forehandDrives,
                backhandDrives = backhandDrives,
                forehandVolleyMax = forehandVolleyMax,
                forehandVolleySum = forehandVolleySum,
                backhandVolleyMax = backhandVolleyMax,
                backhandVolleySum = backhandVolleySum
            ) ?: SkillsAssessmentSquashTechnical(
                assessmentDate = assessmentDate,
                athleteName = athleteName,
                assessorName = assessorName,
                forehandDrives = forehandDrives,
                backhandDrives = backhandDrives,
                forehandVolleyMax = forehandVolleyMax,
                forehandVolleySum = forehandVolleySum,
                backhandVolleyMax = backhandVolleyMax,
                backhandVolleySum = backhandVolleySum
            )

            // If created date time is null, set it to the current date time
            newSquashSkill.createdDateTime = newSquashSkill.createdDateTime
                ?: DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(
                    LocalDateTime.now()
                )

            // Calculate the technical score using the business logic and update the SquashSkill
            newSquashSkill.technicalScore =
                SkillsAssessmentSquashTechnicalBO.calculateTechnicalScore(newSquashSkill)

            onSquashSkillAdded(newSquashSkill)
        }
    }
}
