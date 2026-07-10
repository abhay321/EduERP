package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import com.example.ui.ErpLocalizer
import com.example.ui.ErpViewModel
import com.example.ui.ErpLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiFeaturesScreen(viewModel: ErpViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiAttendanceInsight by viewModel.aiAttendanceInsight.collectAsState()
    val aiPerformancePrediction by viewModel.aiPerformancePrediction.collectAsState()
    val studentsList by viewModel.students.collectAsState()
    val selectedStudentId by viewModel.selectedStudentId.collectAsState()

    var activeAiTab by remember { mutableStateOf(0) } // 0 = Chatbot, 1 = Attendance Insights, 2 = Student Prediction
    var userMsgInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeAiTab) {
            Tab(
                selected = activeAiTab == 0,
                onClick = { activeAiTab = 0 },
                text = { Text("Smart Chatbot", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeAiTab == 1,
                onClick = { activeAiTab = 1 },
                text = { Text("Attendance Diagnostic", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeAiTab == 2,
                onClick = { activeAiTab = 2 },
                text = { Text("Performance Predictor", style = MaterialTheme.typography.labelMedium) }
            )
        }

        when (activeAiTab) {
            0 -> {
                // Interactive Smart Chatbot (retaining context of SQLite stats!)
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text(
                        text = "EduERP AI Co-Pilot",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ask questions regarding enrolled students, financial payments, or draft circular notifications.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Chat messages container
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            reverseLayout = true // Show latest messages at the bottom
                        ) {
                            // Show loading indicator inside chat if AI is typing
                            if (isAiLoading) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                                .padding(12.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Assistant is formulating report...", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }

                            // Show actual messages (reversed because of reverseLayout = true)
                            items(chatHistory.asReversed()) { msg ->
                                val isUser = msg.first == "User"
                                val isSystem = msg.first == "System"
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillParentMaxWidth(0.85f)
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 12.dp,
                                                    topEnd = 12.dp,
                                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                                )
                                            )
                                            .background(
                                                when {
                                                    isUser -> MaterialTheme.colorScheme.primaryContainer
                                                    isSystem -> MaterialTheme.colorScheme.surfaceVariant
                                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                                }
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = msg.first,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = msg.second,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Input Box row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = userMsgInput,
                            onValueChange = { userMsgInput = it },
                            placeholder = { Text("Ask anything about ERP data...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_input"),
                            shape = RoundedCornerShape(24.dp),
                            trailingIcon = {
                                if (userMsgInput.isNotBlank()) {
                                    IconButton(onClick = { userMsgInput = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = null)
                                    }
                                }
                            }
                        )

                        FloatingActionButton(
                            onClick = {
                                if (userMsgInput.isNotBlank()) {
                                    viewModel.askAiAssistant(userMsgInput)
                                    userMsgInput = ""
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.testTag("send_ai_message_btn")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send message")
                        }
                    }
                }
            }
            1 -> {
                // Attendance Diagnostics Insight Evaluator
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "AI Attendance Log Diagnostics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Generate executive diagnostic briefs on student absences, QR scanning, and GPS geo-locks.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    item {
                        Button(
                            onClick = {
                                viewModel.generateAttendanceInsights()
                            },
                            modifier = Modifier.fillMaxWidth().testTag("generate_insights_btn")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyze Attendance database via Gemini")
                        }
                    }

                    if (aiAttendanceInsight.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("AI Executive Report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = aiAttendanceInsight,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Student Performance Predictor / Custom Learning Paths
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Student Grade Trajectory Prediction",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Generate machine learning grade predictions and customized diagnostic learning tracks.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Student Dropdown
                    item {
                        var expanded by remember { mutableStateOf(false) }
                        val activeStudentName = studentsList.find { it.id == selectedStudentId }?.name ?: "Select Student"
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = activeStudentName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Student for Prediction") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                studentsList.forEach { stu ->
                                    DropdownMenuItem(
                                        text = { Text(stu.name) },
                                        onClick = {
                                            viewModel.selectStudent(stu.id)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                selectedStudentId?.let { id ->
                                    viewModel.generatePerformancePrediction(id)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("predict_trajectory_btn")
                        ) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Trajectory Analysis")
                        }
                    }

                    if (aiPerformancePrediction.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("AI Performance Prediction", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = aiPerformancePrediction,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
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
