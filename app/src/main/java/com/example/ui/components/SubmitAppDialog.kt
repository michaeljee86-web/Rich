package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SubmitAppDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, developer: String, category: String, type: String, description: String, size: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var developer by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Productivity") }
    var type by remember { mutableStateOf("App") }
    var description by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("45 MB") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Developer Sandbox - Register App", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("App Title") },
                    modifier = Modifier.fillMaxWidth().testTag("new_app_title_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = developer,
                    onValueChange = { developer = it },
                    label = { Text("Developer Name") },
                    modifier = Modifier.fillMaxWidth().testTag("new_app_dev_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Type:", style = MaterialTheme.typography.bodySmall)
                    listOf("App", "Game").forEach { selectedType ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .selectable(
                                    selected = (type == selectedType),
                                    onClick = { type = selectedType }
                                )
                        ) {
                            RadioButton(
                                selected = (type == selectedType),
                                onClick = { type = selectedType }
                            )
                            Text(selectedType, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Action, Productivity, Tools)") },
                    modifier = Modifier.fillMaxWidth().testTag("new_app_category_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("App Description") },
                    modifier = Modifier.fillMaxWidth().height(80.dp).testTag("new_app_desc_input"),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && developer.isNotBlank()) {
                        onSubmit(title, developer, category, type, description, size)
                    }
                },
                modifier = Modifier.testTag("submit_app_confirm_button")
            ) {
                Text("Publish to Store")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
