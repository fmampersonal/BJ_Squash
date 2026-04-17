package ca.hccis.squash.screens.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun InputError(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error)
}
