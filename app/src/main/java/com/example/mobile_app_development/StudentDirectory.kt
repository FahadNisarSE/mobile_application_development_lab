package com.example.mobile_app_development

// Lab 04 · Collections and Dynamic Lists · reference solution
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class Student(
    val id: Int,
    val name: String,
    val registration: String,
    val programme: String
)

val sampleStudents = listOf(
    Student(1, "Ayesha Nisar", "SE-001", "SE"),
    Student(2, "Ali Raza", "SE-002", "SE"),
    Student(3, "Fatima Khan", "CS-003", "CS"),
    Student(4, "Hamza Iqbal", "IT-004", "IT"),
    Student(5, "Zainab Ahmed", "SE-005", "SE"),
    Student(6, "Usman Tariq", "CS-006", "CS"),
    Student(7, "Maryam Javed", "SE-007", "SE"),
    Student(8, "Bilal Hussain", "IT-008", "IT"),
    Student(9, "Hira Shah", "CS-009", "CS"),
    Student(10, "Saad Malik", "SE-010", "SE"),
    Student(11, "Noor Fatima", "CS-011", "CS"),
    Student(12, "Ahmed Qureshi", "IT-012", "IT")
)

fun programmeName(code: String) = when (code) {
    "SE" -> "Software Engineering"
    "CS" -> "Computer Science"
    else -> "Information Technology"
}

@Composable
fun StudentRow(
    student: Student,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(student.name, style = MaterialTheme.typography.titleMedium)
                    Text("${student.registration} · ${student.programme}")
                }
                TextButton(onClick = onToggleSaved) {
                    Text(if (isSaved) "★ Saved" else "☆ Save")
                }
            }
            if (expanded) {
                Text(
                    "${programmeName(student.programme)} · ID ${student.id}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun EmptyState(onClearFilters: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("No students match your search.", style = MaterialTheme.typography.titleMedium)
        Text("Try another name or programme.")
        OutlinedButton(onClick = onClearFilters) {
            Text("Clear filters")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDirectory(students: List<Student>, modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    var programme by rememberSaveable { mutableStateOf("All") }
    var savedIds by rememberSaveable { mutableStateOf(setOf<Int>()) }

    val visible = students.filter { student ->
        (programme == "All" || student.programme == programme) &&
                student.name.contains(query.trim(), ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Student directory", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search by name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "SE", "CS", "IT").forEach { option ->
                FilterChip(
                    selected = programme == option,
                    onClick = { programme = option },
                    label = { Text(option) }
                )
            }
        }
        Text("Showing ${visible.size} of ${students.size} · Saved: ${savedIds.size}")

        if (visible.isEmpty()) {
            EmptyState(onClearFilters = {
                query = ""
                programme = "All"
            })
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = visible, key = { student -> student.id }) { student ->
                    StudentRow(
                        student = student,
                        isSaved = student.id in savedIds,
                        onToggleSaved = {
                            savedIds = if (student.id in savedIds) {
                                savedIds - student.id
                            } else {
                                savedIds + student.id
                            }
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun StudentDirectoryPreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Surface {
            StudentDirectory(students = sampleStudents)
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun EmptyStatePreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Surface {
            EmptyState(onClearFilters = { })
        }
    }
}