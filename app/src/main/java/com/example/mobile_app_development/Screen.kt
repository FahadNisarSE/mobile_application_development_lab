package com.example.mobile_app_development

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (onBack != null) {
                IconButton (onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = actions,
    )
}

@Composable
fun StudentListScreen(
    onAboutClick: () -> Unit,
    onStudentClick: (id: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(topBar = {
        CampusTopBar(title = "Students",
            actions = { TextButton(onClick = onAboutClick) { Text("About") } }
    ) }) { padding ->
        LazyColumn(contentPadding = padding) {
            items (StudentRepository.students, key = { it.id }) { student ->
                ListItem(
                    headlineContent = { Text(student.name) },
                    supportingContent = { Text(student.program) },
                    modifier = modifier.clickable {
                        onStudentClick(student.id)
                    }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun StudentDetailScreen(studentId: Int, onBack: () -> Unit) {
    val student = StudentRepository.find(studentId)
    Scaffold(topBar = { CampusTopBar(student?.name ?: "Not found", onBack = onBack) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            if (student == null) {
                Text("No student with ID $studentId")
            } else {
                Text("ID: ${student.id}")
                Text("Program: ${student.program}")
                Text("Semester: ${student.semester}")
            }
        }
    }
}

@Composable
fun AboutScreen (onBack: () -> Unit) {
    Scaffold(topBar = { CampusTopBar("About", onBack = onBack) }) { padding ->
        Text(
            "Campus Directory 1.0\nDepartment of Software Engineering",
            modifier = Modifier.padding(padding).padding(16.dp),
        )
    }
}