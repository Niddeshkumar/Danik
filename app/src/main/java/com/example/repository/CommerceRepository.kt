package com.example.repository

import android.content.Context
import com.example.data.*
import com.example.models.*
import com.example.network.GeminiClient
import com.example.network.MockDataGenerator
import com.example.network.RetrofitClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext

sealed class Resource<out T> {
    object Loading : Resource<Nothing>()
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val exception: Throwable, val message: String) : Resource<Nothing>()
}

class CommerceRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val dashboardDao = db.dashboardDao()
    private val insightsDao = db.insightsDao()
    private val preferences = UserPreferences(context)
    private val retrofitClient = RetrofitClient(context)

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    val currentCurrency: Flow<String> = preferences.currency
    val currentLanguage: Flow<String> = preferences.language
    val currentTheme: Flow<String> = preferences.theme
    val currentUsername: Flow<String> = preferences.username
    val currentEmail: Flow<String> = preferences.email
    val currentBusinessName: Flow<String> = preferences.businessName
    val jwtToken: Flow<String?> = preferences.jwtToken
    val apiUrl: Flow<String> = preferences.apiUrl

    // Alerts Preferences
    val alertLowStock: Flow<Boolean> = preferences.alertLowStock
    val alertRevenueDrop: Flow<Boolean> = preferences.alertRevenueDrop
    val alertOrdersSpike: Flow<Boolean> = preferences.alertOrdersSpike
    val alertHighValueCustomer: Flow<Boolean> = preferences.alertHighValueCustomer

    // Notifications state stored in-memory (simulated push notifications)
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    init {
        // Initialize with default notifications
        _notifications.value = listOf(
            NotificationItem("N1", "low_inventory", "Restock Alert", "PostSound Headphones is down to 14 units.", System.currentTimeMillis() - 3600000),
            NotificationItem("N2", "orders_spike", "Sales Spike!", "Received 15 orders in the last 30 minutes (2x normal pace).", System.currentTimeMillis() - 7200000),
            NotificationItem("N3", "revenue_drop", "Revenue Drop Alert", "Today's revenue is 12% lower compared to last Thursday.", System.currentTimeMillis() - 86400000)
        )
    }

    suspend fun addNotification(item: NotificationItem) {
        val currentList = _notifications.value.toMutableList()
        currentList.add(0, item)
        _notifications.value = currentList
    }

    suspend fun markNotificationAsRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }

    suspend fun clearNotifications() {
        _notifications.value = emptyList()
    }

    // AUTH ACTIONS
    fun login(email: String, password: String): Flow<Resource<LoginResponse>> = flow {
        emit(Resource.Loading)
        try {
            // In real app: call retrofitClient.getApiService().login(...)
            // Let's simulate API call for demo ease with mock response
            kotlinx.coroutines.delay(1200)
            
            val response = LoginResponse(
                token = "jwt_mock_token_key_abc123",
                email = email,
                username = email.substringBefore("@"),
                businessName = "Apex Retail Inc."
            )
            
            preferences.saveToken(response.token)
            preferences.saveProfile(response.username, response.email, response.businessName)
            
            emit(Resource.Success(response))
        } catch (e: Exception) {
            emit(Resource.Error(e, e.localizedMessage ?: "Login failed"))
        }
    }.flowOn(Dispatchers.IO)

    fun register(username: String, email: String, password: String, bizName: String): Flow<Resource<LoginResponse>> = flow {
        emit(Resource.Loading)
        try {
            kotlinx.coroutines.delay(1200)
            
            val response = LoginResponse(
                token = "jwt_mock_token_key_abc123",
                email = email,
                username = username,
                businessName = bizName
            )
            
            preferences.saveToken(response.token)
            preferences.saveProfile(response.username, response.email, response.businessName)
            
            emit(Resource.Success(response))
        } catch (e: Exception) {
            emit(Resource.Error(e, e.localizedMessage ?: "Registration failed"))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun logout() {
        preferences.clearSession()
        dashboardDao.clearCache()
        insightsDao.clearCache()
    }

    // DASHBOARD DATA WITH ROOM OFFLINE CACHING
    fun getDashboardData(forceRefresh: Boolean = false): Flow<Resource<DashboardMetrics>> = flow {
        emit(Resource.Loading)

        // 1. Emits current cached data first
        val cached = dashboardDao.getCachedDashboard().first()
        if (cached != null) {
            try {
                val metricsAdapter = moshi.adapter(DashboardMetrics::class.java)
                val metrics = metricsAdapter.fromJson(cached.jsonContent)
                if (metrics != null) {
                    emit(Resource.Success(metrics))
                }
            } catch (e: Exception) {
                // Ignore parsing errors and proceed to fetch
            }
        }

        // 2. Decide if we need to fetch from network / regenerate mock
        val shouldFetch = forceRefresh || cached == null || (System.currentTimeMillis() - cached.lastUpdated > 300000) // 5 min cache

        if (shouldFetch) {
            try {
                // Check if physical server configured, if not, generate mock
                val metrics = withContext(Dispatchers.IO) {
                    val token = preferences.jwtToken.first()
                    if (token != null && preferences.apiUrl.first() != "https://api.commerceinsight.ai") {
                        try {
                            retrofitClient.getApiService().getDashboardData("Bearer $token")
                        } catch (e: Exception) {
                            // Fallback on network error
                            MockDataGenerator.generateDashboardMetrics()
                        }
                    } else {
                        MockDataGenerator.generateDashboardMetrics()
                    }
                }

                // Cache the newly fetched metrics
                val metricsAdapter = moshi.adapter(DashboardMetrics::class.java)
                val jsonContent = metricsAdapter.toJson(metrics)
                dashboardDao.cacheDashboard(CachedDashboard(jsonContent = jsonContent))

                emit(Resource.Success(metrics))
            } catch (e: Exception) {
                if (cached == null) {
                    emit(Resource.Error(e, "No offline data available. Please connect to internet."))
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    // AI BUSINESS INSIGHTS GENERATION WITH GEMINI AND ROOM CACHING
    fun getAiInsights(forceRefresh: Boolean = false): Flow<Resource<List<InsightCard>>> = flow {
        emit(Resource.Loading)

        // 1. Emits cached insights if available
        val cached = insightsDao.getCachedInsights().first()
        if (cached != null) {
            try {
                val listType = Types.newParameterizedType(List::class.java, InsightCard::class.java)
                val adapter = moshi.adapter<List<InsightCard>>(listType)
                val insights = adapter.fromJson(cached.jsonContent)
                if (insights != null) {
                    emit(Resource.Success(insights))
                }
            } catch (e: Exception) {
                // Ignore parsing error
            }
        }

        // 2. Fetch fresh insights if forced or empty
        val shouldFetch = forceRefresh || cached == null || (System.currentTimeMillis() - cached.lastUpdated > 600000) // 10 min cache

        if (shouldFetch) {
            try {
                // Get current dashboard numbers to send as context to Gemini
                val dashboardData = dashboardDao.getCachedDashboard().first()
                val dataList = if (dashboardData != null) {
                    val adapter = moshi.adapter(DashboardMetrics::class.java)
                    val metrics = adapter.fromJson(dashboardData.jsonContent)
                    if (metrics != null) {
                        val products = metrics.topProducts.joinToString(", ") { it.name }
                        listOf(metrics.monthlyRevenue, metrics.monthlyOrders.toDouble(), metrics.netProfit, metrics.profitMargin, metrics.lowStockCount.toDouble(), products)
                    } else {
                        listOf(158700.0, 1150.0, 49500.0, 31.2, 8.0, "ProSound Headphones, FitPulse Smartwatch")
                    }
                } else {
                    listOf(158700.0, 1150.0, 49500.0, 31.2, 8.0, "ProSound Headphones, FitPulse Smartwatch")
                }
                val rev = dataList[0] as Double
                val ord = dataList[1] as Double
                val prof = dataList[2] as Double
                val marg = dataList[3] as Double
                val low = dataList[4] as Double
                val productsStr = dataList[5] as String

                val insights = GeminiClient.analyzeBusinessMetrics(
                    revenue = rev as Double,
                    orders = (ord as Double).toInt(),
                    profit = prof as Double,
                    margin = marg as Double,
                    lowStock = (low as Double).toInt(),
                    bestSellers = productsStr as String
                )

                // Cache fresh insights
                val listType = Types.newParameterizedType(List::class.java, InsightCard::class.java)
                val adapter = moshi.adapter<List<InsightCard>>(listType)
                val jsonContent = adapter.toJson(insights)
                insightsDao.cacheInsights(CachedInsights(jsonContent = jsonContent))

                emit(Resource.Success(insights))
            } catch (e: Exception) {
                if (cached == null) {
                    emit(Resource.Error(e, "Failed to analyze business metrics. Check network connection."))
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    // SAVE SETTINGS
    suspend fun saveSettings(theme: String, currency: String, language: String, apiUrl: String) {
        preferences.saveTheme(theme)
        preferences.saveCurrency(currency)
        preferences.saveLanguage(language)
        preferences.saveApiUrl(apiUrl)
    }

    suspend fun saveProfile(user: String, emailVal: String, bizName: String) {
        preferences.saveProfile(user, emailVal, bizName)
    }

    suspend fun saveAlertSettings(lowStock: Boolean, revenueDrop: Boolean, ordersSpike: Boolean, highValue: Boolean) {
        preferences.saveAlertSettings(lowStock, revenueDrop, ordersSpike, highValue)
    }
}
