/**
 * SquashSkillsList.kt
 *
 * Displays a list of bus passes or a message if the list is empty.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 */

package ca.hccis.squash.screens.squashskillslist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ca.hccis.squash.utility.Dimensions
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical

/**
 * SquashSkillsList.kt
 *
 * Displays a list of entities or a message if the list is empty.
 *
 * @Author: BJM
 * @Date: 2026-02-5
 */

@Composable
fun SquashSkillsList(
    assessments: List<SkillsAssessmentSquashTechnical>,
    modifier: Modifier = Modifier,
    onEdit: (SkillsAssessmentSquashTechnical) -> Unit, // Callback to handle the edit action
    onQrCode: (SkillsAssessmentSquashTechnical) -> Unit, // Callback to handle the qr code action
    onDelete: (SkillsAssessmentSquashTechnical) -> Unit, // Callback to handle the delete action
    onShare: (SkillsAssessmentSquashTechnical) -> Unit // Callback to handle the share action
) {
    if (assessments.isEmpty()) {
        // Display a centered message when there are no entities
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize() // Occupy the full available size
        ) {
            Text("No entities added. Click the FAB to add one.") // Message for empty state
        }
    } else {
        // Display the list of entities in a scrollable LazyColumn
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onTertiaryContainer)
                .padding(Dimensions.space16)
        ) {
            // Iterate over the list of entities and display each in a BusPassCard
            items(assessments) { assessment ->
                SquashSkillsCard(
                    assessment = assessment,
                    onEdit = onEdit, // Handle edit action
                    onQrCode = onQrCode,
                    onDelete = onDelete, // Handle delete action
                    onShare = onShare
                )
            }
        }
    }
}
