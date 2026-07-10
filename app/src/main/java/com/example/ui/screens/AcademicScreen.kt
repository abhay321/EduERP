package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.ErpLocalizer
import com.example.ui.ErpViewModel
import com.example.ui.ErpLanguage
import com.example.data.TimetableItem
import com.example.data.Homework
import com.example.data.ExamResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicScreen(viewModel: ErpViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val timetableList by viewModel.timetableItems.collectAsState()
    val homeworks by viewModel.homeworkList.collectAsState()
    val marksRecords by viewModel.examResults.collectAsState()
    val studentsList by viewModel.students.collectAsState()
    val context = LocalContext.current

    var activeAcadTab by remember { mutableStateOf(0) } // 0 = Timetable, 1 = Homework, 2 = Marks & Grading

    // Homework Upload states
    var hwTitle by remember { mutableStateOf("") }
    var hwDesc by remember { mutableStateOf("") }
    var hwSubject by remember { mutableStateOf("Mathematics") }
    var hwClass by remember { mutableStateOf("Class 10-A") }
    var hwDueDate by remember { mutableStateOf("2026-07-15") }
    var hwMaxMarks by remember { mutableStateOf("50") }

    // Marks Entry states
    var selectedStudentForMarks by remember { mutableStateOf<Int?>(null) }
    var marksSubject by remember { mutableStateOf("Mathematics") }
    var marksExamType by remember { mutableStateOf("INTERNAL") }
    var marksObtained by remember { mutableStateOf("") }
    var marksMax by remember { mutableStateOf("100") }

    LaunchedEffect(studentsList) {
        if (studentsList.isNotEmpty() && selectedStudentForMarks == null) {
            selectedStudentForMarks = studentsList.first().id
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeAcadTab) {
            Tab(
                selected = activeAcadTab == 0,
                onClick = { activeAcadTab = 0 },
                text = { Text("Timetable", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeAcadTab == 1,
                onClick = { activeAcadTab = 1 },
                text = { Text("Homework Hub", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeAcadTab == 2,
                onClick = { activeAcadTab = 2 },
                text = { Text("Marks & Grades", style = MaterialTheme.typography.labelMedium) }
            )
        }

        when (activeAcadTab) {
            0 -> {
                // Class Allocation Timetable
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Interactive Weekly Timetable",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Allocated lectures and classrooms with built-in clash detection constraints.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (timetableList.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No timetable allocated.")
                            }
                        }
                    } else {
                        items(timetableList) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = item.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Classroom: ${item.classroom} | Class: ${item.className}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${item.dayOfWeek}: ${item.startTime} - ${item.endTime}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Homework uploads list and submission hub
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Homework & Assignment Management",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Upload academic briefs and due dates to keep students synchronized.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Upload Form (Expanding Card)
                    item {
                        var isFormExpanded by remember { mutableStateOf(false) }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isFormExpanded = !isFormExpanded },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Upload New Homework Assignment", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Icon(if (isFormExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                                }

                                AnimatedVisibility(visible = isFormExpanded) {
                                    Column(
                                        modifier = Modifier.padding(top = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = hwTitle,
                                            onValueChange = { hwTitle = it },
                                            label = { Text("Assignment Title") },
                                            modifier = Modifier.fillMaxWidth().testTag("hw_title_input")
                                        )

                                        OutlinedTextField(
                                            value = hwDesc,
                                            onValueChange = { hwDesc = it },
                                            label = { Text("Task Description / Directions") },
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = hwSubject,
                                                onValueChange = { hwSubject = it },
                                                label = { Text("Subject") },
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = hwClass,
                                                onValueChange = { hwClass = it },
                                                label = { Text("Class") },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = hwDueDate,
                                                onValueChange = { hwDueDate = it },
                                                label = { Text("Due Date") },
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = hwMaxMarks,
                                                onValueChange = { hwMaxMarks = it },
                                                label = { Text("Max Marks") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                if (hwTitle.isBlank() || hwDesc.isBlank()) {
                                                    Toast.makeText(context, "Please complete homework description", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    viewModel.uploadHomework(
                                                        title = hwTitle,
                                                        description = hwDesc,
                                                        subject = hwSubject,
                                                        className = hwClass,
                                                        dueDate = hwDueDate,
                                                        maxMarks = hwMaxMarks.toIntOrNull() ?: 50
                                                    )
                                                    Toast.makeText(context, "Assignment uploaded successfully!", Toast.LENGTH_LONG).show()
                                                    hwTitle = ""
                                                    hwDesc = ""
                                                    isFormExpanded = false
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().testTag("submit_homework_btn")
                                        ) {
                                            Text("Publish Assignment")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Existing Homeworks listing
                    item {
                        Text("Active Assignments", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }

                    if (homeworks.isEmpty()) {
                        item {
                            Text("No pending homework found in the database.", color = Color.Gray)
                        }
                    } else {
                        items(homeworks) { hw ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(hw.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("Subject: ${hw.subject} | Class: ${hw.className}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Max: ${hw.maxMarks}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(hw.description, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Due Date: ${hw.dueDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                        TextButton(onClick = {
                                            Toast.makeText(context, "Downloaded reference PDF attachments.", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(Icons.Default.Attachment, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Attachment.pdf", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Marks Entry & GPA Report Cards
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Examinations & Grading Portal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Submit marks directly into the student ledger and view GPA/CGPA results instantly.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Marks Entry Form
                    item {
                        var showMarksForm by remember { mutableStateOf(false) }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showMarksForm = !showMarksForm },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Grade New Exam Result", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Icon(if (showMarksForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                                }

                                AnimatedVisibility(visible = showMarksForm) {
                                    Column(
                                        modifier = Modifier.padding(top = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Student Dropdown
                                        var dropdownExpanded by remember { mutableStateOf(false) }
                                        val activeName = studentsList.find { it.id == selectedStudentForMarks }?.name ?: "Select Student"
                                        ExposedDropdownMenuBox(
                                            expanded = dropdownExpanded,
                                            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                                        ) {
                                            OutlinedTextField(
                                                value = activeName,
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Select Student") },
                                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                                modifier = Modifier.fillMaxWidth().menuAnchor()
                                            )
                                            ExposedDropdownMenu(
                                                expanded = dropdownExpanded,
                                                onDismissRequest = { dropdownExpanded = false }
                                            ) {
                                                studentsList.forEach { stu ->
                                                    DropdownMenuItem(
                                                        text = { Text(stu.name) },
                                                        onClick = {
                                                            selectedStudentForMarks = stu.id
                                                            dropdownExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = marksSubject,
                                                onValueChange = { marksSubject = it },
                                                label = { Text("Subject") },
                                                modifier = Modifier.weight(1.5f)
                                            )
                                            OutlinedTextField(
                                                value = marksExamType,
                                                onValueChange = { marksExamType = it },
                                                label = { Text("Exam Type") },
                                                placeholder = { Text("INTERNAL/SEMESTER") },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = marksObtained,
                                                onValueChange = { marksObtained = it },
                                                label = { Text("Marks Obtained") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = marksMax,
                                                onValueChange = { marksMax = it },
                                                label = { Text("Max Marks") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                val obtainedVal = marksObtained.toDoubleOrNull()
                                                val maxVal = marksMax.toDoubleOrNull()
                                                if (obtainedVal == null || maxVal == null || selectedStudentForMarks == null) {
                                                    Toast.makeText(context, "Invalid input data", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    viewModel.addExamResult(
                                                        studentId = selectedStudentForMarks!!,
                                                        subject = marksSubject,
                                                        examType = marksExamType,
                                                        marks = obtainedVal,
                                                        max = maxVal
                                                    )
                                                    Toast.makeText(context, "Marks published successfully!", Toast.LENGTH_LONG).show()
                                                    marksObtained = ""
                                                    showMarksForm = false
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().testTag("publish_marks_btn")
                                        ) {
                                            Text("Publish Marks")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Existing Marks & GPA Listing
                    item {
                        Text("Student Ledger Grades", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }

                    if (marksRecords.isEmpty()) {
                        item {
                            Text("No academic grades logged yet.", color = Color.Gray)
                        }
                    } else {
                        items(marksRecords) { res ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(res.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${res.subject} (${res.examType})", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        Text("Score: ${res.marksObtained.toInt()}/${res.maxMarks.toInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(45.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = res.grade,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
