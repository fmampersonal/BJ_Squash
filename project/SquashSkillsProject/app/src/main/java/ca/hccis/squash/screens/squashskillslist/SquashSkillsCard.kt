/**
 * Squash Skills Card
 *
 * Displays a card containing detailed information about a entity in a formatted way.
 * Provides options to edit or delete the entity.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 * @modified BJM 2026-01-15
 */

package ca.hccis.squash.screens.squashskillslist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import ca.hccis.squash.utility.Dimensions

/**
 * SQuash Skills
 *
 * Displays a formatted summary of a entity's details in a card layout.
 * It allows for editing or deleting the entity with confirmation for deletion.
 *
 * @param assessment The entity object containing the data to be displayed.
 * @param onEdit The callback function to be invoked when the edit button is clicked.
 *               Passes the current entity for editing.
 * @param onDelete The callback function to be invoked when the delete button is clicked.
 *                 Passes the current entity for deletion.
 */
@Composable
fun SquashSkillsCard(
    assessment: SkillsAssessmentSquashTechnical,
    onEdit: (SkillsAssessmentSquashTechnical) -> Unit, // Callback to handle the edit action
    onQrCode: (SkillsAssessmentSquashTechnical) -> Unit, // Callback to handle the QR Code action
    onDelete: (SkillsAssessmentSquashTechnical) -> Unit, // Callback to handle the delete action
    onShare: (SkillsAssessmentSquashTechnical)  -> Unit
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    // Card containing entity details
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth() // Ensures the card spans the full width of the container
            .clickable { onEdit(assessment) } // Trigger edit when the card is tapped
            .padding(vertical = Dimensions.space8), // Adds vertical spacing between cards
        elevation = CardDefaults.cardElevation(defaultElevation = Dimensions.space4) // Slight elevation for a shadow effect
    ) {
        Column(
            modifier = Modifier.padding(Dimensions.space8)
        ) {
            // Build the formatted string for the entity details
            val assessmentDetails = assessment.toString()

            // Action buttons for editing and deleting
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {


                // Display the bus pass details inside the card
                Text(
                    text = assessment.athleteName ?: "Unknown",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )

                Text(
                    text = assessment.technicalScore.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }

            // Action buttons for editing and deleting
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {


                // Display the bus pass details inside the card
                Text(
                    text = assessment.assessmentDate ?: "Unknown",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )

                Text(
                    text = assessment.assessorName ?: "Unknown",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }



            // Action buttons for editing and deleting
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Edit button
                IconButton(onClick = { onEdit(assessment) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }

                // Delete button
                IconButton(onClick = { showDeleteConfirmation = true } ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }

                // QR Code button
                IconButton(onClick = { onQrCode(assessment) } ) {
                    Icon(Icons.Default.QrCode, contentDescription = "Create QR Code")
                }

                // Share button
                IconButton(onClick = { onShare(assessment) } ) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }

            }
        }

        // Show delete confirmation dialog
        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                title = { Text("Delete") },
                text = { Text("Are you sure you want to delete this entity?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDelete(assessment)
                            showDeleteConfirmation = false
                        }
                    ) {
                        Text("Delete", color=MaterialTheme.colorScheme.tertiary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }
    }
}
