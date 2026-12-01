package com.example.mobile_app_development

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import android.content.res.Configuration
import kotlin.math.roundToInt

// Step 8: the task model
private data class StudyTask(
    val id: Int,
    val title: String,
    val course: String,
    val priority: String,
    val minutes: Int,
    val completed: Boolean = false
)

@Composable
fun StudyPlannerScreen(modifier: Modifier = Modifier) {
    // Step 4: task title (draft)
    var title by rememberSaveable { mutableStateOf("") }

    // Step 5: course dropdown
    var course by rememberSaveable { mutableStateOf("Mobile Development") }
    var menuOpen by remember { mutableStateOf(false) }

    // Step 6: priority radio buttons
    var priority by rememberSaveable { mutableStateOf("Normal") }

    // Step 7: time estimate slider
    var estimate by rememberSaveable { mutableStateOf(30f) }

    // Step 8: task list and validation
    val tasks = remember { mutableStateListOf<StudyTask>() }
    var nextId by remember { mutableStateOf(1) }
    var attemptedAdd by rememberSaveable { mutableStateOf(false) }
    val titleError = attemptedAdd && title.isBlank()

    // Step 10: filter and remaining time
    var showCompleted by rememberSaveable { mutableStateOf(true) }
    val remaining = tasks.filterNot { it.completed }
    val remainingMinutes = remaining.sumOf { it.minutes }
    val visibleTasks = if (showCompleted) tasks.toList() else remaining

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Step 1: heading
        Text("Study Task Planner", style = MaterialTheme.typography.headlineSmall)

        // Step 10: work remaining
        Text("${remaining.size} remaining · $remainingMinutes min")

        // Steps 4 and 8: title field with validation
        OutlinedTextField(
            value = title,
            onValueChange = { newTitle -> title = newTitle },
            label = { Text("Task title") },
            singleLine = true,
            isError = titleError,
            supportingText = { if (titleError) Text("Enter a task title.") },
            modifier = Modifier.fillMaxWidth()
        )

        // Step 5: course dropdown
        Box {
            OutlinedButton(onClick = { menuOpen = true }) {
                Text("Course: $course")
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false }
            ) {
                listOf("Mobile Development", "Software Testing", "Other")
                    .forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                course = option
                                menuOpen = false
                            }
                        )
                    }
            }
        }

        // Step 6: priority radio buttons
        Text("Priority")
        Column(Modifier.selectableGroup()) {
            listOf("Normal", "High").forEach { option ->
                val selected = priority == option
                Row(
                    modifier = Modifier.fillMaxWidth().selectable(
                        selected = selected,
                        onClick = { priority = option },
                        role = Role.RadioButton
                    ).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected, onClick = null)
                    Text(option, Modifier.padding(start = 8.dp))
                }
            }
        }

        // Step 7: time estimate slider
        Text("Estimated time: ${estimate.roundToInt()} min")
        Slider(
            value = estimate,
            onValueChange = { estimate = it },
            valueRange = 15f..120f,
            steps = 6
        )

        // Step 8: add a task
        Button(onClick = {
            attemptedAdd = true
            if (title.isNotBlank()) {
                tasks.add(
                    StudyTask(
                        id = nextId,
                        title = title.trim(),
                        course = course,
                        priority = priority,
                        minutes = estimate.roundToInt()
                    )
                )
                nextId += 1
                title = ""
                attemptedAdd = false
            }
        }) {
            Text("Add task")
        }

        // Step 10: show completed switch and empty message
        Row(
            modifier = Modifier.fillMaxWidth().toggleable(
                value = showCompleted,
                role = Role.Switch,
                onValueChange = { showCompleted = it }
            ).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show completed")
            Switch(checked = showCompleted, onCheckedChange = null)
        }

        if (visibleTasks.isEmpty()) {
            Text(if (tasks.isEmpty()) "No tasks yet." else "No tasks match this view.")
        }

        // Steps 9 and 10: task rows (complete and delete), filtered
        visibleTasks.forEach { task ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).toggleable(
                        value = task.completed,
                        role = Role.Checkbox,
                        onValueChange = { checked ->
                            val index = tasks.indexOfFirst { it.id == task.id }
                            if (index >= 0) {
                                tasks[index] = task.copy(completed = checked)
                            }
                        }
                    ).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = task.completed, onCheckedChange = null)
                    Column(Modifier.padding(start = 8.dp)) {
                        Text(task.title)
                        Text(
                            "${task.course} · ${task.priority} · ${task.minutes} min",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                TextButton(onClick = {
                    val index = tasks.indexOfFirst { it.id == task.id }
                    if (index >= 0) tasks.removeAt(index)
                }) {
                    Text("Delete")
                }
            }
        }
    }
}

// Step 2: Pixel preview
@Preview(
    name = "Study Planner — Pixel 4 Light",
    device = "id:pixel_4",
    showSystemUi = true,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    fontScale = 1f
)
@Composable
private fun StudyPlannerPreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Surface {
            Scaffold { padding ->
                StudyPlannerScreen(Modifier.padding(padding))
            }
        }
    }
}