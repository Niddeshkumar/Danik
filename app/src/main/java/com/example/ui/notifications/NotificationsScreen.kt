package com.example.ui.notifications

import android.app.Application
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.models.NotificationItem
import com.example.repository.CommerceRepository
import com.example.ui.theme.TextGray
import com.example.ui.theme.TrendGreen
import com.example.ui.theme.TrendRed
import com.example.ui.theme.AccentOrange
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class NotificationsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CommerceRepository(application)
    val notifications: StateFlow<List<NotificationItem>> = repository.notifications

    fun markAsRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }

    fun simulateAlert(type: String) {
        viewModelScope.launch {
            val alert = when (type) {
                "revenue_drop" -> NotificationItem(
                    id = "SIM_${System.currentTimeMillis()}",
                    type = "revenue_drop",
                    title = "Revenue Drop Alert",
                    message = "Warning: Revenue dropped by 18% below your daily performance baseline.",
                    timestamp = System.currentTimeMillis()
                )
                "low_inventory" -> NotificationItem(
                    id = "SIM_${System.currentTimeMillis()}",
                    type = "low_inventory",
                    title = "Critical Low Stock",
                    message = "VoltGrid Power Bank is currently OUT OF STOCK (0 left).",
                    timestamp = System.currentTimeMillis()
                )
                "orders_spike" -> NotificationItem(
                    id = "SIM_${System.currentTimeMillis()}",
                    type = "orders_spike",
                    title = "Orders Spiking!",
                    message = "High Velocity: 45 orders processed in the past hour.",
                    timestamp = System.currentTimeMillis()
                )
                "high_value_customer" -> NotificationItem(
                    id = "SIM_${System.currentTimeMillis()}",
                    type = "high_value_customer",
                    title = "High-Value Customer Registered",
                    message = "VIP Sarah Jenkins spent $4,250 today in a single transaction.",
                    timestamp = System.currentTimeMillis()
                )
                "refund_rate" -> NotificationItem(
                    id = "SIM_${System.currentTimeMillis()}",
                    type = "refund_rate",
                    title = "Refund Rate Spike",
                    message = "Caution: Refund rate for Beauty Serum has risen to 4.8%.",
                    timestamp = System.currentTimeMillis()
                )
                else -> NotificationItem(
                    id = "SIM_${System.currentTimeMillis()}",
                    type = "general",
                    title = "General Broadcast",
                    message = "CommerceInsight database sync successfully validated.",
                    timestamp = System.currentTimeMillis()
                )
            }
            repository.addNotification(alert)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel = viewModel()) {
    val notifications by viewModel.notifications.collectAsState()
    val context = LocalContext.current

    var showSimDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alerts & Notifications", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                actions = {
                    if (notifications.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.clearAll() },
                            modifier = Modifier.testTag("clear_notifications_button")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear All")
                        }
                    }
                    IconButton(
                        onClick = { showSimDialog = true },
                        modifier = Modifier.testTag("simulate_notification_button")
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = "Simulate Alert Trigger")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            if (notifications.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = "No notifications icon",
                            modifier = Modifier.size(64.dp),
                            tint = TextGray.copy(alpha = 0.5f)
                        )
                        Text("All clear!", fontWeight = FontWeight.Bold, color = TextGray)
                        Text("No active server alert signals detected.", fontSize = 12.sp, color = TextGray.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { showSimDialog = true }) {
                            Text("Simulate Live Alert")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(notifications) { notification ->
                        NotificationCard(
                            item = notification,
                            onMarkRead = { viewModel.markAsRead(notification.id) }
                        )
                    }
                }
            }

            if (showSimDialog) {
                AlertDialog(
                    onDismissRequest = { showSimDialog = false },
                    title = { Text("Simulate Server Signals") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Manually inject simulated e-commerce telemetry updates to check visual alerts.", fontSize = 12.sp, color = TextGray)

                            AlertSimulationButton("Revenue Drop Alarm", "revenue_drop", TrendRed) {
                                viewModel.simulateAlert("revenue_drop")
                                showSimDialog = false
                            }
                            AlertSimulationButton("Low Stock Sentinel", "low_inventory", AccentOrange) {
                                viewModel.simulateAlert("low_inventory")
                                showSimDialog = false
                            }
                            AlertSimulationButton("Orders Spike Event", "orders_spike", TrendGreen) {
                                viewModel.simulateAlert("orders_spike")
                                showSimDialog = false
                            }
                            AlertSimulationButton("VIP High-Value Customer", "high_value_customer", MaterialTheme.colorScheme.primary) {
                                viewModel.simulateAlert("high_value_customer")
                                showSimDialog = false
                            }
                            AlertSimulationButton("Refund Rate Spike", "refund_rate", TrendRed) {
                                viewModel.simulateAlert("refund_rate")
                                showSimDialog = false
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showSimDialog = false }) {
                            Text("Close")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AlertSimulationButton(
    title: String,
    type: String,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("simulate_alert_btn_$type"),
        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.15f), contentColor = color)
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun NotificationCard(
    item: NotificationItem,
    onMarkRead: () -> Unit
) {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())

    val (color, icon) = when (item.type) {
        "revenue_drop" -> TrendRed to Icons.Default.TrendingDown
        "low_inventory" -> AccentOrange to Icons.Default.Warehouse
        "orders_spike" -> TrendGreen to Icons.Default.FlashOn
        "high_value_customer" -> MaterialTheme.colorScheme.primary to Icons.Default.Person
        "refund_rate" -> TrendRed to Icons.Default.Undo
        else -> MaterialTheme.colorScheme.secondary to Icons.Default.Notifications
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notification_card_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, modifier = Modifier.size(20.dp), tint = color)
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(sdf.format(Date(item.timestamp)), fontSize = 10.sp, color = TextGray)
                }
                Text(item.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))

                if (!item.isRead) {
                    TextButton(
                        onClick = onMarkRead,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Dismiss Alarm", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
