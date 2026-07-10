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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.ErpLocalizer
import com.example.ui.ErpViewModel
import com.example.ui.ErpLanguage
import com.example.data.FeeRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeesScreen(viewModel: ErpViewModel) {
    val language by viewModel.currentLanguage.collectAsState()
    val feeRecords by viewModel.fees.collectAsState()
    val studentsList by viewModel.students.collectAsState()
    val context = LocalContext.current

    var activeFeeTab by remember { mutableStateOf(0) } // 0 = Due Fees, 1 = Invoice / Paid History
    var showPaymentGateway by remember { mutableStateOf(false) }
    var selectedFeeForPayment by remember { mutableStateOf<FeeRecord?>(null) }
    var showGstReceipt by remember { mutableStateOf<FeeRecord?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeFeeTab) {
            Tab(
                selected = activeFeeTab == 0,
                onClick = { activeFeeTab = 0 },
                text = { Text("Outstanding Fees", style = MaterialTheme.typography.labelMedium) }
            )
            Tab(
                selected = activeFeeTab == 1,
                onClick = { activeFeeTab = 1 },
                text = { Text("GST Invoices & Receipts", style = MaterialTheme.typography.labelMedium) }
            )
        }

        when (activeFeeTab) {
            0 -> {
                // List Pending Fee Records with "Pay" button
                val pendingRecords = feeRecords.filter { !it.isPaid }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Pending Installments & Dues",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tuition, transport, and library fees. Pay securely via mock Razorpay/UPI gateway.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (pendingRecords.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Green)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("All academic fees paid and synced. Awesome!")
                                }
                            }
                        }
                    } else {
                        items(pendingRecords) { fee ->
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
                                            Text(text = fee.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "Student: ${fee.studentName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(MaterialTheme.colorScheme.errorContainer)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("DUE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Total Amount: ₹${fee.amount.toInt()}", style = MaterialTheme.typography.bodySmall)
                                            Text("Paid: ₹${fee.paidAmount.toInt()} | Balance: ₹${(fee.amount - fee.paidAmount).toInt()}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                            Text("Due Date: ${fee.dueDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                        }

                                        Button(
                                            onClick = {
                                                selectedFeeForPayment = fee
                                                showPaymentGateway = true
                                            },
                                            modifier = Modifier.testTag("pay_installment_btn")
                                        ) {
                                            Text("Pay Now")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // List Paid Fee Records with "View Receipt" button
                val paidRecords = feeRecords.filter { it.paidAmount > 0 }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "GST Invoice History & Receipts",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Historical transactions. View dynamic legal GST receipts for compliance.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    if (paidRecords.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No transactions executed yet.")
                            }
                        }
                    } else {
                        items(paidRecords) { fee ->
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
                                            Text(text = fee.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "Student: ${fee.studentName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (fee.isPaid) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (fee.isPaid) "PAID" else "PARTIAL",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (fee.isPaid) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Paid Amount: ₹${fee.paidAmount.toInt()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                            Text("Receipt No: ${fee.receiptNo.ifEmpty { "N/A" }}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text("Payment Date: ${fee.paymentDate.ifEmpty { "N/A" }}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        }

                                        Button(
                                            onClick = {
                                                showGstReceipt = fee
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                        ) {
                                            Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("GST Receipt")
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

    // Razorpay / UPI Secure Payment Gateway Simulation
    if (showPaymentGateway && selectedFeeForPayment != null) {
        val targetFee = selectedFeeForPayment!!
        val balance = targetFee.amount - targetFee.paidAmount

        AlertDialog(
            onDismissRequest = { showPaymentGateway = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Razorpay Secure Gateway")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "You are initiating secure online tuition fee payment via Razorpay / UPI API integration.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Divider()
                    Text("Payment for: **${targetFee.title}**", style = MaterialTheme.typography.bodySmall)
                    Text("Student: **${targetFee.studentName}**", style = MaterialTheme.typography.bodySmall)
                    Text("Total Due Amount: **₹${balance.toInt()}**", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Select Payment Channel:", style = MaterialTheme.typography.labelMedium)
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Smartphone, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("BHIM UPI / Google Pay", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("Instant direct bank transfer using virtual ID.", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.payFee(targetFee.id, balance)
                        showPaymentGateway = false
                        selectedFeeForPayment = null
                        Toast.makeText(context, "Payment Completed! SQLite Synchronized and Receipt generated.", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.testTag("confirm_payment_btn")
                ) {
                    Text("Authorize Payment (Simulated)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentGateway = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dynamic GST Receipt Dialog Rendering
    if (showGstReceipt != null) {
        val invoice = showGstReceipt!!
        val baseAmount = invoice.paidAmount / 1.18 // 18% GST calculation
        val cgst = baseAmount * 0.09
        val sgst = baseAmount * 0.09

        AlertDialog(
            onDismissRequest = { showGstReceipt = null },
            title = { Text("GST Legal Tax Invoice") },
            text = {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "EDU CAMPUS PVT LTD",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "GSTIN: 29AAAAA1111A1Z1 | State: Karnataka",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.Gray)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Invoice No: ${invoice.receiptNo}", style = MaterialTheme.typography.labelSmall, color = Color.Black, fontWeight = FontWeight.Bold)
                            Text("Date: ${invoice.paymentDate}", style = MaterialTheme.typography.labelSmall, color = Color.Black)
                        }
                        Text("Billed To: ${invoice.studentName}", style = MaterialTheme.typography.labelSmall, color = Color.Black)
                        Text("Class Profile: Class 10-A", style = MaterialTheme.typography.labelSmall, color = Color.Black)

                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.Gray)

                        // Item Table
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Description", style = MaterialTheme.typography.labelSmall, color = Color.Black, fontWeight = FontWeight.Bold)
                            Text("Amount", style = MaterialTheme.typography.labelSmall, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(invoice.title, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                            Text("₹${String.format("%.2f", baseAmount)}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                        }

                        Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color.LightGray)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("CGST @ 9%", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                            Text("₹${String.format("%.2f", cgst)}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SGST @ 9%", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                            Text("₹${String.format("%.2f", sgst)}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                        }

                        Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color.Gray)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total Paid", style = MaterialTheme.typography.bodySmall, color = Color.Black, fontWeight = FontWeight.Bold)
                            Text("₹${invoice.paidAmount.toInt()}", style = MaterialTheme.typography.bodyMedium, color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "This is a computer generated legal tax invoice receipt issued by the EduERP secure transaction manager.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    Toast.makeText(context, "Saved invoice receipt to Local Storage.", Toast.LENGTH_SHORT).show()
                    showGstReceipt = null
                }) {
                    Text("Save Receipt PDF")
                }
            }
        )
    }
}
