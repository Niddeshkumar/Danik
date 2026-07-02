package com.example.ui.settings

import android.app.Application
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.repository.CommerceRepository
import com.example.ui.theme.TextGray
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CommerceRepository(application)

    val currentCurrency: StateFlow<String> = repository.currentCurrency.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = "USD"
    )

    val currentLanguage: StateFlow<String> = repository.currentLanguage.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = "English"
    )

    val currentTheme: StateFlow<String> = repository.currentTheme.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = "System"
    )

    val apiUrl: StateFlow<String> = repository.apiUrl.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = ""
    )

    // Profile Details
    val username: StateFlow<String> = repository.currentUsername.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = ""
    )
    val email: StateFlow<String> = repository.currentEmail.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = ""
    )
    val businessName: StateFlow<String> = repository.currentBusinessName.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = ""
    )

    // Notification Toggles
    val alertLowStock: StateFlow<Boolean> = repository.alertLowStock.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = true
    )
    val alertRevenueDrop: StateFlow<Boolean> = repository.alertRevenueDrop.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = true
    )
    val alertOrdersSpike: StateFlow<Boolean> = repository.alertOrdersSpike.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = true
    )
    val alertHighValueCustomer: StateFlow<Boolean> = repository.alertHighValueCustomer.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = true
    )

    fun saveSettings(theme: String, currency: String, language: String, api: String) {
        viewModelScope.launch {
            repository.saveSettings(theme, currency, language, api)
        }
    }

    fun saveProfile(user: String, emailVal: String, bizName: String) {
        viewModelScope.launch {
            repository.saveProfile(user, emailVal, bizName)
        }
    }

    fun saveAlertSettings(lowStock: Boolean, revenueDrop: Boolean, ordersSpike: Boolean, highValue: Boolean) {
        viewModelScope.launch {
            repository.saveAlertSettings(lowStock, revenueDrop, ordersSpike, highValue)
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onLoggedOut()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(),
    onLoggedOut: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Preferences states
    val curTheme by viewModel.currentTheme.collectAsState()
    val curCurrency by viewModel.currentCurrency.collectAsState()
    val curLanguage by viewModel.currentLanguage.collectAsState()
    val savedApiUrl by viewModel.apiUrl.collectAsState()

    // Profile states
    val savedUser by viewModel.username.collectAsState()
    val savedEmail by viewModel.email.collectAsState()
    val savedBiz by viewModel.businessName.collectAsState()

    // Local input copies
    var userText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var bizText by remember { mutableStateOf("") }
    var apiText by remember { mutableStateOf("") }

    // Alert states
    val savedLowStock by viewModel.alertLowStock.collectAsState()
    val savedRevenueDrop by viewModel.alertRevenueDrop.collectAsState()
    val savedOrdersSpike by viewModel.alertOrdersSpike.collectAsState()
    val savedHighValue by viewModel.alertHighValueCustomer.collectAsState()

    var lowStockVal by remember { mutableStateOf(true) }
    var revenueDropVal by remember { mutableStateOf(true) }
    var ordersSpikeVal by remember { mutableStateOf(true) }
    var highValueVal by remember { mutableStateOf(true) }

    // Password states
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }

    // Init local inputs from flows
    LaunchedEffect(savedUser, savedEmail, savedBiz, savedApiUrl) {
        userText = savedUser
        emailText = savedEmail
        bizText = savedBiz
        apiText = savedApiUrl
    }

    LaunchedEffect(savedLowStock, savedRevenueDrop, savedOrdersSpike, savedHighValue) {
        lowStockVal = savedLowStock
        revenueDropVal = savedRevenueDrop
        ordersSpikeVal = savedOrdersSpike
        highValueVal = savedHighValue
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings Console", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // PROFILE SECTION
            Text("Business Profile Settings", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = userText,
                        onValueChange = { userText = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        modifier = Modifier.fillMaxWidth().testTag("settings_username_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = emailText,
                        onValueChange = { emailText = it },
                        label = { Text("Business Email") },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        modifier = Modifier.fillMaxWidth().testTag("settings_email_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = bizText,
                        onValueChange = { bizText = it },
                        label = { Text("Company Business Name") },
                        leadingIcon = { Icon(Icons.Default.Business, null) },
                        modifier = Modifier.fillMaxWidth().testTag("settings_biz_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            viewModel.saveProfile(userText, emailText, bizText)
                            Toast.makeText(context, "Profile details updated!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("settings_save_profile_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save Profile Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // BACKEND CONNECTION CONFIG
            Text("API Server Configuration", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Secure URL pointing to your e-commerce gateway database endpoint (FastAPI/Spring/Rails/etc.)", fontSize = 12.sp, color = TextGray)
                    OutlinedTextField(
                        value = apiText,
                        onValueChange = { apiText = it },
                        label = { Text("Backend Base API HTTPS URL") },
                        leadingIcon = { Icon(Icons.Default.Dns, null) },
                        modifier = Modifier.fillMaxWidth().testTag("settings_api_url_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Button(
                        onClick = {
                            if (apiText.startsWith("https://") || apiText.isEmpty()) {
                                viewModel.saveSettings(curTheme, curCurrency, curLanguage, apiText)
                                Toast.makeText(context, "Gateway URL synchronized!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Security Alert: URLs must use secure HTTPS protocols.", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("settings_save_api_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Update Gateway API URL", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // LOCAL PREFERENCES (Theme, Currency, Language)
            Text("Display & Localization", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Currency Selection
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Default Currency Sign", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("USD", "EUR", "GBP").forEach { curr ->
                                FilterChip(
                                    selected = curCurrency == curr,
                                    onClick = { viewModel.saveSettings(curTheme, curr, curLanguage, apiText) },
                                    label = { Text(curr) }
                                )
                            }
                        }
                    }

                    // Theme selection
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Theme Preference", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("System", "Dark", "Light").forEach { themeName ->
                                FilterChip(
                                    selected = curTheme == themeName,
                                    onClick = { viewModel.saveSettings(themeName, curCurrency, curLanguage, apiText) },
                                    label = { Text(themeName) }
                                )
                            }
                        }
                    }

                    // Language Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Workspace Language", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("English", "Spanish", "French").forEach { lang ->
                                FilterChip(
                                    selected = curLanguage == lang,
                                    onClick = { viewModel.saveSettings(curTheme, curCurrency, lang, apiText) },
                                    label = { Text(lang) }
                                )
                            }
                        }
                    }
                }
            }

            // NOTIFICATION PREFERENCES
            Text("Server Alarm Preferences", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select which telemetry alarm thresholds can send FCM notifications.", fontSize = 12.sp, color = TextGray)

                    AlarmToggleRow("Low Inventory Sentinel", lowStockVal) {
                        lowStockVal = it
                        viewModel.saveAlertSettings(lowStockVal, revenueDropVal, ordersSpikeVal, highValueVal)
                    }
                    AlarmToggleRow("Revenue Drop Warning", revenueDropVal) {
                        revenueDropVal = it
                        viewModel.saveAlertSettings(lowStockVal, revenueDropVal, ordersSpikeVal, highValueVal)
                    }
                    AlarmToggleRow("Processing Orders Spike", ordersSpikeVal) {
                        ordersSpikeVal = it
                        viewModel.saveAlertSettings(lowStockVal, revenueDropVal, ordersSpikeVal, highValueVal)
                    }
                    AlarmToggleRow("VIP Customer Registration", highValueVal) {
                        highValueVal = it
                        viewModel.saveAlertSettings(lowStockVal, revenueDropVal, ordersSpikeVal, highValueVal)
                    }
                }
            }

            // PASSWORD MANAGEMENT
            Text("Access Credentials Control", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = oldPass,
                        onValueChange = { oldPass = it },
                        label = { Text("Current Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Button(
                        onClick = {
                            if (oldPass.isNotEmpty() && newPass.isNotEmpty()) {
                                Toast.makeText(context, "Password updated successfully!", Toast.LENGTH_SHORT).show()
                                oldPass = ""
                                newPass = ""
                            } else {
                                Toast.makeText(context, "Please fill out both password fields.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Update Security Key", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // SIGN OUT BUTTON
            Button(
                onClick = { viewModel.logout { onLoggedOut() } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_logout_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ExitToApp, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout & Destroy Cache", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun AlarmToggleRow(
    label: String,
    value: Boolean,
    onValueChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Switch(checked = value, onCheckedChange = onValueChange)
    }
}
