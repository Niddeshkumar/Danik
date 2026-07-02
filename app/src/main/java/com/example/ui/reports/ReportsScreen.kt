package com.example.ui.reports

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.ReportItem
import com.example.ui.theme.TextGray
import com.example.ui.theme.TrendGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen() {
    val context = LocalContext.current

    var reportsList by remember {
        mutableStateOf(
            listOf(
                ReportItem("R1", "Q2 Business Revenue Summary", "Sales", "PDF", System.currentTimeMillis() - 7200000, "Generated", "2.4 MB"),
                ReportItem("R2", "July Restock Stock Checklist", "Inventory", "Excel", System.currentTimeMillis() - 86400000, "Generated", "1.1 MB"),
                ReportItem("R3", "Apex Retail Profit Statement", "Financial", "PDF", System.currentTimeMillis() - 259200000, "Generated", "4.8 MB")
            )
        )
    }

    var isGenerating by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    // Dialog state
    var selectedFreq by remember { mutableStateOf("Weekly") }
    var selectedFormat by remember { mutableStateOf("PDF") }
    var selectedType by remember { mutableStateOf("Sales") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports Workspace", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                actions = {
                    IconButton(
                        onClick = { showScheduleDialog = true },
                        modifier = Modifier.testTag("schedule_report_appbar_button")
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = "Schedule Automatic Report")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    isGenerating = true
                },
                modifier = Modifier.testTag("generate_new_report_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Add, contentDescription = "Generate New Report")
                }
            }
        }
    ) { innerPadding ->

        // Handle generation side-effect
        LaunchedEffect(isGenerating) {
            if (isGenerating) {
                kotlinx.coroutines.delay(2000)
                val newReport = ReportItem(
                    id = "R${reportsList.size + 1}",
                    title = "$selectedType Performance Statement",
                    type = selectedType,
                    format = selectedFormat,
                    timestamp = System.currentTimeMillis(),
                    status = "Generated",
                    size = "1.5 MB"
                )
                reportsList = listOf(newReport) + reportsList
                isGenerating = false
                Toast.makeText(context, "Report generated successfully!", Toast.LENGTH_SHORT).show()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Intro banner
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Export & Scheduling", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "Generate full CSV/Excel tables of your sales or structured high-resolution PDF summaries. Schedule daily summaries to be emailed directly to your mailbox automatically.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Title row
                item {
                    Text("Available Downloads", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
                }

                items(reportsList) { report ->
                    ReportCard(
                        report = report,
                        onShare = { shareReport(context, report) },
                        onEmail = { emailReport(context, report) }
                    )
                }
            }

            // Schedule Automatic Dialog
            if (showScheduleDialog) {
                AlertDialog(
                    onDismissRequest = { showScheduleDialog = false },
                    title = { Text("Schedule Automatic Report") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("The system will utilize background triggers to generate and email reports automatically.", fontSize = 12.sp, color = TextGray)

                            Text("Select Analytics Module", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Sales", "Inventory", "Financial").forEach { type ->
                                    FilterChip(
                                        selected = selectedType == type,
                                        onClick = { selectedType = type },
                                        label = { Text(type) }
                                    )
                                }
                            }

                            Text("Frequency Period", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Daily", "Weekly", "Monthly").forEach { freq ->
                                    FilterChip(
                                        selected = selectedFreq == freq,
                                        onClick = { selectedFreq = freq },
                                        label = { Text(freq) }
                                    )
                                }
                            }

                            Text("Export Document Format", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("PDF", "Excel").forEach { fmt ->
                                    FilterChip(
                                        selected = selectedFormat == fmt,
                                        onClick = { selectedFormat = fmt },
                                        label = { Text(fmt) }
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showScheduleDialog = false
                                Toast.makeText(context, "$selectedFreq $selectedType $selectedFormat report scheduled successfully!", Toast.LENGTH_LONG).show()
                            }
                        ) {
                            Text("Schedule")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showScheduleDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ReportCard(
    report: ReportItem,
    onShare: () -> Unit,
    onEmail: () -> Unit
) {
    val formatColor = if (report.format == "PDF") Color(0xFFFF5252) else Color(0xFF00E676)
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(formatColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = report.format,
                    color = formatColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Size: ${report.size} | ${sdf.format(Date(report.timestamp))}",
                    fontSize = 11.sp,
                    color = TextGray
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, "Share Report", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onEmail) {
                    Icon(Icons.Default.Email, "Email Report", tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

private fun shareReport(context: Context, report: ReportItem) {
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "Exporting from CommerceInsight AI: Check out the generated ${report.format} report: ${report.title}.")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Report Via")
    context.startActivity(shareIntent)
}

private fun emailReport(context: Context, report: ReportItem) {
    val emailIntent = Intent(Intent.ACTION_SEND).apply {
        type = "message/rfc822"
        putExtra(Intent.EXTRA_EMAIL, arrayOf("owner@commerceinsight.ai"))
        putExtra(Intent.EXTRA_SUBJECT, "[CommerceInsight AI] ${report.title}")
        putExtra(Intent.EXTRA_TEXT, "Hello Team,\n\nPlease find the attached generated ${report.format} report for your e-commerce analysis.\n\nBest regards,\nCommerceInsight AI")
    }
    try {
        context.startActivity(Intent.createChooser(emailIntent, "Send Email..."))
    } catch (ex: android.content.ActivityNotFoundException) {
        Toast.makeText(context, "There are no email clients installed.", Toast.LENGTH_SHORT).show()
    }
}
