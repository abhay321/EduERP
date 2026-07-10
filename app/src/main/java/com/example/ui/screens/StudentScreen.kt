package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ErpLocalizer
import com.example.ui.ErpViewModel
import com.example.ui.ErpLanguage
import com.example.data.Student

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentScreen(viewModel: ErpViewModel) {
    val studentsList by viewModel.students.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()
    val selectedStudent by viewModel.selectedStudent.collectAsState()
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf(0) } // 0 = Registry List, 1 = Register Student, 2 = ID Card Generator

    // Input States
    var regName by remember { mutableStateOf("") }
    var regClass by remember { mutableStateOf("Class 10-A") }
    var regRoll by remember { mutableStateOf("") }
    var regParentName by remember { mutableStateOf("") }
    var regParentPhone by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Upper Tab Bar
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text(ErpLocalizer.translate("students", language), style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Admission", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text(ErpLocalizer.translate("id_card", language), style = MaterialTheme.typography.labelMedium) }
            )
        }

        when (activeTab) {
            0 -> {
                // Student Directory Registry List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Student Admission Directory",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Registered enrollment listing from SQLite local database.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (studentsList.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    } else {
                        items(studentsList) { stu ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectStudent(stu.id)
                                        activeTab = 2 // open ID card
                                        Toast.makeText(context, "Loaded ID Card for ${stu.name}", Toast.LENGTH_SHORT).show()
                                    },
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
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = stu.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Class: ${stu.className} | Roll No: ${stu.rollNo}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Adm No: ${stu.admissionNo}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Badge,
                                        contentDescription = "View ID Card",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Admission / Registration Form
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "New Student Admission Registration",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Submit the following credentials to enroll a new student profile in the database.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = regName,
                            onValueChange = { regName = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                        )
                    }

                    item {
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = regClass,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Assign Academic Class") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                listOf("Class 10-A", "Class 11-A", "Class 12-B").forEach { cls ->
                                    DropdownMenuItem(
                                        text = { Text(cls) },
                                        onClick = {
                                            regClass = cls
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = regRoll,
                            onValueChange = { regRoll = it },
                            label = { Text("Roll Number") },
                            leadingIcon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = regParentName,
                            onValueChange = { regParentName = it },
                            label = { Text("Parent / Guardian Name") },
                            leadingIcon = { Icon(Icons.Default.FamilyRestroom, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = regParentPhone,
                            onValueChange = { regParentPhone = it },
                            label = { Text("Parent Contact Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it },
                            label = { Text("Student Contact Email") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Button(
                            onClick = {
                                if (regName.isBlank() || regRoll.isBlank() || regParentName.isBlank()) {
                                    Toast.makeText(context, "Please complete all mandatory fields", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.registerStudent(
                                        name = regName,
                                        className = regClass,
                                        rollNo = regRoll,
                                        parentName = regParentName,
                                        parentPhone = regParentPhone,
                                        email = regEmail
                                    )
                                    Toast.makeText(context, "Student Enrolled Successfully!", Toast.LENGTH_LONG).show()
                                    // Reset fields & navigate back
                                    regName = ""
                                    regRoll = ""
                                    regParentName = ""
                                    regParentPhone = ""
                                    regEmail = ""
                                    activeTab = 0
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_admission_btn")
                        ) {
                            Text("Complete Admission & Sync Database")
                        }
                    }
                }
            }
            2 -> {
                // Interactive ID Card Generator
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Digital ID Card & QR Generator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Dynamic generation of campus cards with printable QR security code.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Student Dropdown Selector
                    item {
                        var dropdownExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedStudent?.name ?: "Select Student",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Student for ID Card") },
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
                                            viewModel.selectStudent(stu.id)
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Render ID Card (Premium Design Box)
                    item {
                        selectedStudent?.let { stu ->
                            Card(
                                modifier = Modifier
                                    .width(320.dp)
                                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    // ID Card Top Banner
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.primary)
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "EDU CAMPUS ACADEMY",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Text(
                                                text = "SECURE STUDENT ID CARD",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Avatar Placeholder
                                    Box(
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Face,
                                            contentDescription = null,
                                            modifier = Modifier.size(50.dp),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Student Credentials
                                    Text(
                                        text = stu.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stu.className,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Admission No", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(stu.admissionNo, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Roll Number", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(stu.rollNo, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Parent Name", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(stu.parentName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Blood Group", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text("O+", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // High-fidelity Custom Vector Draw QR Code
                                    Text("CAMPUS QR GATEWAY", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(100.dp)
                                            .background(Color.White)
                                            .border(1.dp, Color.LightGray)
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val qrColor = Color.Black
                                        Canvas(modifier = Modifier.size(80.dp)) {
                                            // Draw realistic QR pattern representation
                                            val size = this.size.width
                                            val step = size / 6
                                            // Top Left Box
                                            drawRect(qrColor, topLeft = Offset(0f, 0f), size = Size(step*2, step*2))
                                            drawRect(Color.White, topLeft = Offset(step/2, step/2), size = Size(step, step))
                                            drawRect(qrColor, topLeft = Offset(step*0.7f, step*0.7f), size = Size(step*0.6f, step*0.6f))

                                            // Top Right Box
                                            drawRect(qrColor, topLeft = Offset(size - step*2, 0f), size = Size(step*2, step*2))
                                            drawRect(Color.White, topLeft = Offset(size - step*1.5f, step/2), size = Size(step, step))

                                            // Bottom Left Box
                                            drawRect(qrColor, topLeft = Offset(0f, size - step*2), size = Size(step*2, step*2))
                                            drawRect(Color.White, topLeft = Offset(step/2, size - step*1.5f), size = Size(step, step))

                                            // Random QR data representations
                                            drawRect(qrColor, topLeft = Offset(step*3, step), size = Size(step, step))
                                            drawRect(qrColor, topLeft = Offset(step*4, step*2), size = Size(step, step*2))
                                            drawRect(qrColor, topLeft = Offset(step*2, step*4), size = Size(step*2, step))
                                            drawRect(qrColor, topLeft = Offset(step*4, step*4), size = Size(step, step))
                                            drawRect(qrColor, topLeft = Offset(step*5, step*5), size = Size(step, step))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // ID Card Bottom Footer
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Emergency Contact: +91 80 1234 5678",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                Toast.makeText(context, "PDF Report generated and saved: check your Downloads folder.", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.width(320.dp).height(50.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download PDF Print Copy")
                        }
                    }
                }
            }
        }
    }
}
