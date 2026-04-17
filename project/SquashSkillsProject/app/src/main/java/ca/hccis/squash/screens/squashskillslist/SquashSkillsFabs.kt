/**
 * Squash Skills Fabs
 *
 * Displays a card containing detailed information about an entity in a formatted way.
 * Provides options to edit or delete the entity.
 *
 * @Author: Anthony Odu
 * @Date: 2025-01-11
 *
 * @modified BJM 2026-01-15 Squash related
 */

package ca.hccis.squash.screens.squashskillslist

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * SquashSkillsFabs
 * Displays the fabs
 */

@Composable
fun SquashSkillsFabs(
    onChatClick: () -> Unit,
    onSyncClick: () -> Unit,
    onAddPassClick: () -> Unit,
    onSyncToFirestoreClick: () -> Unit,
    onRestoreFromFirestoreClick: () -> Unit
) {
    FloatingActionButton(
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        onClick = onChatClick, //Chat
        content = {
            Icon(
                Icons.Default.QuestionMark,
                contentDescription = "Chat Page"
            ) // Chat FAB
        },
        modifier = Modifier
            .padding(all = 6.dp) // Add spacing between FABs
    )
    FloatingActionButton(
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        onClick = onSyncClick, // Sync bus passes with API
        content = {
            Icon(
                Icons.Default.Sync,
                contentDescription = "Sync"
            ) // Sync FAB
        },
        modifier = Modifier
            .padding(all = 6.dp) // Add spacing between FABs
    )
    /**
     * [FIRESTORE ADDITION] - Syncs all local Room assessments with Firestore.
     * Requires: onSyncToFirestoreClick callback wired to SquashSkillsViewModel.syncToFirestore()
     *
     * @author Xavier Fudge
     * @date 2026-03-09
     */
    FloatingActionButton(
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        onClick = onSyncToFirestoreClick,
        content = {
            Icon(
                Icons.Default.Cloud,
                contentDescription = "Sync to Firestore"
            ) // Firestore Sync FAB
        },
        modifier = Modifier.padding(all = 6.dp) // Add spacing between FABs
    )
    /**
     * [FIRESTORE ADDITION] - Restores assessments from Firestore into local Room database.
     * Requires: onRestoreFirestoreClick callback wired to SquashSkillsViewModel.mergeFromFirestore()
     *
     * @author Xavier Fudge
     * @date 2026-03-09
     */
    FloatingActionButton(
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        onClick = onRestoreFromFirestoreClick,
        content = {
            Icon(
                Icons.Default.CloudDownload,
                contentDescription = "Restore from Firestore"
            )
        },
        modifier = Modifier.padding(all = 6.dp) // Add spacing between FABs
    )

    FloatingActionButton(
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        onClick = onAddPassClick, // Navigate to Add Bus Pass screen
        content = {
            Icon(
                Icons.Default.Add,
                contentDescription = "Add"
            ) // Add FAB
        },
        modifier = Modifier
            .padding(all = 6.dp) // Add spacing between FABs
    )

}
