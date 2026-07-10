package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.ErpLocalizer
import com.example.ui.ErpViewModel
import com.example.ui.ErpLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeBoardScreen(viewModel: ErpViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val noticeList by viewModel.notices.collectAsState()
    val context = LocalContext.current

    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "TEACHERS", "PARENTS", "STUDENTS"
    var showDraftForm by remember { mutableStateOf(false) }

    // Draft notices input state
    var draftTitle by remember { mutableStateOf("") }
    var draftContent by remember { mutableStateOf("") }
    var draftAudience by remember { mutableStateOf("ALL") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = ErpLocalizer.translate("notices", language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Institutional broadcasts, academic circulars, and emergency alerts.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("ALL", "TEACHERS", "PARENTS").forEach { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Draft Announcement Button (Admin role action)
        Card(
            modifier = Modifier.fillMaxWidth().animateContentSize(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDraftForm = !showDraftForm },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Announcement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Draft New Announcement", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Icon(if (showDraftForm) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                }

                AnimatedVisibility(visible = showDraftForm) {
                    Column(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = draftTitle,
                            onValueChange = { draftTitle = it },
                            label = { Text("Circular Title") },
                            modifier = Modifier.fillMaxWidth().testTag("notice_title_input")
                        )

                        OutlinedTextField(
                            value = draftContent,
                            onValueChange = { draftContent = it },
                            label = { Text("Announcement Message Body") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Audience Selection Row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Target Audience: ", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.width(8.dp))
                            listOf("ALL", "TEACHERS", "PARENTS").forEach { aud ->
                                val isAudSelected = draftAudience == aud
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isAudSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        .clickable { draftAudience = aud }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = aud,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isAudSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isAudSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (draftTitle.isBlank() || draftContent.isBlank()) {
                                    Toast.makeText(context, "Please complete fields.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.addNotice(draftTitle, draftContent, draftAudience)
                                    Toast.makeText(context, "Circular Published to Notice Board!", Toast.LENGTH_LONG).show()
                                    draftTitle = ""
                                    draftContent = ""
                                    showDraftForm = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("publish_notice_btn")
                        ) {
                            Icon(Icons.Default.Publish, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Publish Broadcast Circular")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bulletins list
        val filteredNotices = if (selectedFilter == "ALL") {
            noticeList
        } else {
            noticeList.filter { it.targetAudience == selectedFilter || it.targetAudience == "ALL" }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredNotices.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No notifications registered.")
                    }
                }
            } else {
                items(filteredNotices) { bulletin ->
                    NoticeItem(notice = bulletin)
                }
            }
        }
    }
}
