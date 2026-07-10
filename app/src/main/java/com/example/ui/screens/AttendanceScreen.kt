package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.ErpLocalizer
import com.example.ui.ErpViewModel
import com.example.ui.ErpLanguage
import com.example.ui.ErpRole
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(viewModel: ErpViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val role by viewModel.currentRole.collectAsState()
    val studentList by viewModel.students.collectAsState()
    val attendanceLogs by viewModel.attendance.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var activeSubTab by remember { mutableStateOf(0) } // 0 = Mark Attendance, 1 = QR & GPS Simulation, 2 = Attendance Logs
    var selectedStudentForAtt by remember { mutableStateOf<Int?>(null) }
    var selectedStatus by remember { mutableStateOf("PRESENT") }

    LaunchedEffect(studentList) {
        if (studentList.isNotEmpty() && selectedStudentForAtt == null) {
            selectedStudentForAtt = studentList.first().id
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeSubTab) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Manual Mark", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("QR & GPS Check", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text("Monthly Report", style = MaterialTheme.typography.labelMedium) }
            )
        }

        when (activeSubTab) {
            0 -> {
                // Manual Attendance Marker Form (Teacher / Admin role)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Daily Attendance Registry",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Manual roll-call entry for academic classes and sections.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Student Dropdown
                    item {
                        var expanded by remember { mutableStateOf(false) }
                        val currentSelection = studentList.find { it.id == selectedStudentForAtt }?.name ?: "Select Student"
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = currentSelection,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Student") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                studentList.forEach { stu ->
                                    DropdownMenuItem(
                                        text = { Text(stu.name) },
                                        onClick = {
                                            selectedStudentForAtt = stu.id
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Status Radio Group Selector
                    item {
                        Text("Select Attendance Status", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PRESENT", "ABSENT", "LATE").forEach { status ->
                                val isSelected = selectedStatus == status
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedStatus = status },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) {
                                            when (status) {
                                                "PRESENT" -> MaterialTheme.colorScheme.primaryContainer
                                                "ABSENT" -> MaterialTheme.colorScheme.errorContainer
                                                else -> MaterialTheme.colorScheme.secondaryContainer
                                            }
                                        } else MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    border = CardDefaults.outlinedCardBorder()
                                ) {
                                    Box(
                                        modifier = Modifier.padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = status,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) {
                                                when (status) {
                                                    "PRESENT" -> MaterialTheme.colorScheme.onPrimaryContainer
                                                    "ABSENT" -> MaterialTheme.colorScheme.onErrorContainer
                                                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                                                }
                                            } else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                selectedStudentForAtt?.let { studentId ->
                                    viewModel.markAttendance(
                                        targetId = studentId,
                                        type = "STUDENT",
                                        status = selectedStatus,
                                        method = "MANUAL"
                                    )
                                    val studentName = studentList.find { it.id == studentId }?.name ?: "Student"
                                    Toast.makeText(context, "Marked $studentName as $selectedStatus", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("mark_attendance_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Entry to SQLite")
                        }
                    }
                }
            }
            1 -> {
                // QR & GPS Attendance Simulation
                var isGpsScanning by remember { mutableStateOf(false) }
                var isQrScanning by remember { mutableStateOf(false) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Text(
                            text = "Smart Attendance Simulator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Demonstrate GPS geo-fencing or QR secure scanning models.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // GPS GEO FENCING CARD
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("GPS Location Gatekeeper", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Simulates locking attendance entries to a 100m geo-fence radius around the campus main gate (latitude 12.9716° N, longitude 77.5946° E).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                if (isGpsScanning) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator()
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Reading secure GPS satellite lock...", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            isGpsScanning = true
                                            coroutineScope.launch {
                                                kotlinx.coroutines.delay(2000)
                                                isGpsScanning = false
                                                selectedStudentForAtt?.let { studentId ->
                                                    viewModel.markAttendance(
                                                        targetId = studentId,
                                                        type = "STUDENT",
                                                        status = "PRESENT",
                                                        method = "GPS"
                                                    )
                                                    val name = studentList.find { it.id == studentId }?.name ?: "Student"
                                                    Toast.makeText(context, "GPS Locked! Marked $name as PRESENT inside campus radius.", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Verify Location (Within 100m)")
                                    }
                                }
                            }
                        }
                    }

                    // QR CODE CARD
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Secure QR Code Check-in", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Simulate scanning a student's ID card QR code at the campus entry gate to immediately log attendance.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                if (isQrScanning) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Decoding QR signature keys...", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            isQrScanning = true
                                            coroutineScope.launch {
                                                kotlinx.coroutines.delay(1500)
                                                isQrScanning = false
                                                selectedStudentForAtt?.let { studentId ->
                                                    viewModel.markAttendance(
                                                        targetId = studentId,
                                                        type = "STUDENT",
                                                        status = "PRESENT",
                                                        method = "QR"
                                                    )
                                                    val name = studentList.find { it.id == studentId }?.name ?: "Student"
                                                    Toast.makeText(context, "QR Verified! Logged PRESENT for $name.", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                    ) {
                                        Text("Simulate QR Code Scan")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Attendance Logs / Reports Listing
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Daily Attendance Log Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Real-time logs fetched reactively from the local SQLite store.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (attendanceLogs.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No attendance logged yet.")
                            }
                        }
                    } else {
                        items(attendanceLogs) { log ->
                            val targetStudent = studentList.find { it.id == log.targetId }
                            val targetName = targetStudent?.name ?: "Unknown student"
                            val targetClass = targetStudent?.className ?: "Class 10-A"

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
                                        Text(text = targetName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Class: $targetClass | Method: ${log.attendanceMethod}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Date: ${log.date}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when (log.status) {
                                                    "PRESENT" -> MaterialTheme.colorScheme.primaryContainer
                                                    "ABSENT" -> MaterialTheme.colorScheme.errorContainer
                                                    else -> MaterialTheme.colorScheme.secondaryContainer
                                                }
                                            )
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = log.status,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (log.status) {
                                                "PRESENT" -> MaterialTheme.colorScheme.onPrimaryContainer
                                                "ABSENT" -> MaterialTheme.colorScheme.onErrorContainer
                                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                                            }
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
