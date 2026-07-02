package com.example.network

import android.content.Context
import com.example.models.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import com.example.data.UserPreferences

interface CommerceApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): LoginResponse

    @GET("analytics/dashboard")
    suspend fun getDashboardData(@Header("Authorization") token: String): DashboardMetrics
}

object MockDataGenerator {
    fun generateDashboardMetrics(): DashboardMetrics {
        val dailySales = listOf(
            ChartPoint("00:00", 1200.0),
            ChartPoint("04:00", 600.0),
            ChartPoint("08:00", 3500.0),
            ChartPoint("12:00", 7800.0),
            ChartPoint("16:00", 9400.0),
            ChartPoint("20:00", 5200.0),
            ChartPoint("23:59", 2100.0)
        )

        val weeklySales = listOf(
            ChartPoint("Mon", 14200.0, 12500.0),
            ChartPoint("Tue", 16800.0, 15000.0),
            ChartPoint("Wed", 15100.0, 16000.0),
            ChartPoint("Thu", 19500.0, 14200.0),
            ChartPoint("Fri", 22400.0, 18500.0),
            ChartPoint("Sat", 28900.0, 24000.0),
            ChartPoint("Sun", 24300.0, 21000.0)
        )

        val monthlyRevenueTrend = listOf(
            ChartPoint("Jan", 68000.0, 52000.0),
            ChartPoint("Feb", 74000.0, 58000.0),
            ChartPoint("Mar", 89000.0, 62000.0),
            ChartPoint("Apr", 92000.0, 71000.0),
            ChartPoint("May", 115000.0, 84000.0),
            ChartPoint("Jun", 138000.0, 112000.0),
            ChartPoint("Jul", 158700.0, 134000.0)
        )

        val categorySales = listOf(
            CategorySalesItem("Electronics", 58719.0, 37.0),
            CategorySalesItem("Apparel", 39675.0, 25.0),
            CategorySalesItem("Home & Kitchen", 26979.0, 17.0),
            CategorySalesItem("Beauty & Personal", 19043.0, 12.0),
            CategorySalesItem("Sports & Outdoors", 14282.0, 9.0)
        )

        val topProducts = listOf(
            ProductItem("P1", "ProSound Noise-Canceling Headphones", "Electronics", "AudioMax", 249.99, 142, 310, 77496.90, 95),
            ProductItem("P2", "VeloCore Ergo Office Chair", "Home & Kitchen", "PosturePlus", 329.00, 48, 180, 59220.00, 89),
            ProductItem("P3", "FitPulse GPS Smartwatch", "Electronics", "FitPulse", 199.99, 210, 280, 55997.20, 88),
            ProductItem("P4", "HydroFlow Insulated Bottle", "Sports & Outdoors", "HydroFlow", 34.99, 540, 1150, 40238.50, 82),
            ProductItem("P5", "GlowHydra Vitamin C Serum", "Beauty & Personal", "SkinBio", 45.00, 312, 720, 32400.00, 78)
        )

        val worstProducts = listOf(
            ProductItem("W1", "Vintage Wooden Wall Clock", "Home & Kitchen", "RetroTime", 59.99, 110, 4, 239.96, 12),
            ProductItem("W2", "Neon Running Laces", "Sports & Outdoors", "GlowStep", 9.99, 450, 12, 119.88, 15),
            ProductItem("W3", "Thermal Tea Infuser Travel Mug", "Home & Kitchen", "ThermosElite", 28.00, 85, 6, 168.00, 18)
        )

        val lowStockProducts = listOf(
            ProductItem("L1", "UltraCharge 20k Power Bank", "Electronics", "VoltGrid", 49.99, 4, 390, 19496.10, 85),
            ProductItem("L2", "BreezeAir Desk Fan Mini", "Home & Kitchen", "BreezeAir", 24.99, 2, 450, 11245.50, 80),
            ProductItem("L3", "Merino Wool Trail Socks", "Apparel", "SierraWear", 18.50, 3, 150, 2775.00, 68),
            ProductItem("L4", "KetoProtein Shake Powder 1kg", "Beauty & Personal", "NutriPure", 54.99, 0, 210, 11547.90, 74)
        )

        val customerGrowth = listOf(
            ChartPoint("Jan", 1200.0),
            ChartPoint("Feb", 1450.0),
            ChartPoint("Mar", 1800.0),
            ChartPoint("Apr", 2100.0),
            ChartPoint("May", 2550.0),
            ChartPoint("Jun", 3100.0),
            ChartPoint("Jul", 3840.0)
        )

        val inventoryTrend = listOf(
            ChartPoint("Mon", 42000.0),
            ChartPoint("Tue", 41200.0),
            ChartPoint("Wed", 40100.0),
            ChartPoint("Thu", 39400.0),
            ChartPoint("Fri", 58000.0), // Restock arrived
            ChartPoint("Sat", 56800.0),
            ChartPoint("Sun", 55900.0)
        )

        val categoryPerformance = listOf(
            PerformanceItem("Electronics", 58719.0, 18.5, 92),
            PerformanceItem("Apparel", 39675.0, 12.2, 84),
            PerformanceItem("Home & Kitchen", 26979.0, 8.4, 76),
            PerformanceItem("Beauty & Personal", 19043.0, -2.1, 62),
            PerformanceItem("Sports & Outdoors", 14282.0, 4.5, 71)
        )

        val brandPerformance = listOf(
            PerformanceItem("AudioMax", 77496.90, 24.1, 95),
            PerformanceItem("PosturePlus", 59220.00, 15.6, 89),
            PerformanceItem("FitPulse", 55997.20, 19.3, 88),
            PerformanceItem("HydroFlow", 40238.50, 8.2, 82),
            PerformanceItem("SkinBio", 32400.00, -1.5, 75)
        )

        val geographicDistribution = listOf(
            GeoItem("California, US", 1250, 48500.0),
            GeoItem("Texas, US", 840, 32100.0),
            GeoItem("New York, US", 720, 29800.0),
            GeoItem("Florida, US", 510, 19500.0),
            GeoItem("Illinois, US", 340, 14200.0),
            GeoItem("Others", 180, 14600.0)
        )

        val customerSegments = listOf(
            SegmentItem("VIPs / High-Value", 384, 45.0),
            SegmentItem("Active Regulars", 1536, 35.0),
            SegmentItem("New Customers", 1152, 15.0),
            SegmentItem("Churn Risk / Inactive", 768, 5.0)
        )

        val topCustomersList = listOf(
            CustomerItem("C1", "Sarah Jenkins", "sarah.j@gmail.com", "Austin, TX", 4250.00, 14, "2026-06-30"),
            CustomerItem("C2", "Robert Chen", "r.chen@yahoo.com", "San Francisco, CA", 3890.00, 11, "2026-07-01"),
            CustomerItem("C3", "Amanda Vance", "amanda.v@live.com", "Seattle, WA", 3420.00, 9, "2026-06-28"),
            CustomerItem("C4", "Marcus Aurelius", "emperor@rome.it", "New York, NY", 2980.00, 8, "2026-07-01"),
            CustomerItem("C5", "Elena Rostova", "elena.ros@gmx.de", "Chicago, IL", 2650.00, 7, "2026-06-25")
        )

        val restockSuggestions = listOf(
            RestockSuggestion("P1", "ProSound Headphones", 14, 25, 50, "High"),
            RestockSuggestion("L1", "UltraCharge Power Bank", 4, 15, 30, "High"),
            RestockSuggestion("L2", "BreezeAir Desk Fan Mini", 2, 8, 20, "High"),
            RestockSuggestion("L3", "Merino Wool Trail Socks", 3, 12, 40, "Medium")
        )

        val monthlyProfitTrend = listOf(
            ChartPoint("Jan", 18200.0),
            ChartPoint("Feb", 21400.0),
            ChartPoint("Mar", 26700.0),
            ChartPoint("Apr", 28100.0),
            ChartPoint("May", 34800.0),
            ChartPoint("Jun", 42100.0),
            ChartPoint("Jul", 49500.0)
        )

        return DashboardMetrics(
            todayRevenue = 5240.0,
            todayOrders = 38,
            monthlyRevenue = 158700.0,
            monthlyOrders = 1150,
            totalCustomers = 3840,
            totalProducts = 125,
            netProfit = 49500.0,
            profitMargin = 31.2,
            lowStockCount = 8,
            outOfStockCount = 1,
            dailySales = dailySales,
            weeklySales = weeklySales,
            monthlyRevenueTrend = monthlyRevenueTrend,
            categorySales = categorySales,
            topProducts = topProducts,
            customerGrowth = customerGrowth,
            inventoryTrend = inventoryTrend,
            averageOrderValue = 138.00,
            salesGrowthPercentage = 15.0,
            refundsAmount = 2450.00,
            refundRate = 1.5,
            discountsAmount = 4800.00,
            comparePrevMonth = 15.2,
            comparePrevYear = 42.8,
            bestSellers = topProducts,
            worstSellers = worstProducts,
            highestRevenueProducts = topProducts,
            lowStockProducts = lowStockProducts,
            categoryPerformance = categoryPerformance,
            brandPerformance = brandPerformance,
            newCustomers = 1152,
            returningCustomers = 2688,
            customerLifetimeValue = 425.0,
            repeatPurchaseRate = 62.5,
            geographicDistribution = geographicDistribution,
            customerSegments = customerSegments,
            averagePurchaseFrequency = 3.2,
            topCustomersList = topCustomersList,
            currentStockValue = 145000.0,
            fastMovingItems = topProducts.take(3),
            slowMovingItems = worstProducts,
            overstockItems = listOf(
                ProductItem("OS1", "Extra Plush Yoga Mat", "Sports & Outdoors", "ZenFit", 45.00, 850, 20, 900.00, 22),
                ProductItem("OS2", "Holiday LED String Lights", "Home & Kitchen", "BrightHome", 14.99, 1200, 15, 224.85, 14)
            ),
            restockSuggestions = restockSuggestions,
            grossRevenue = 158700.0,
            netRevenue = 151450.0, // gross - refunds - discounts
            profit = 49500.0,
            tax = 12400.0,
            discounts = 4800.0,
            refunds = 2450.0,
            netMargin = 31.2,
            monthlyProfitTrend = monthlyProfitTrend
        )
    }

    fun generateInsightsList(): List<InsightCard> {
        return listOf(
            InsightCard("I1", "Revenue Growth Peak", "Monthly revenue increased by 15.0% this month, setting a new annual high of $158.7K.", "success", "sales"),
            InsightCard("I2", "Electronics Expansion", "Electronics sales increased by 18.5%. AudioMax headphones generated highest revenue of $77.4K.", "info", "sales"),
            InsightCard("I3", "Restock Urgent low-stock", "Consider restocking VoltGrid Power Banks and BreezeAir Fans within 3-5 days. Current stock is below safety buffer.", "alert", "inventory"),
            InsightCard("I4", "Customer Retention Surge", "Repeat purchase rate increased to 62.5%. Active regulars are driving 35% of overall revenue.", "success", "customer"),
            InsightCard("I5", "Tax & Margin Alignment", "Net margin is healthy at 31.2%. Total discounts ($4.8K) and refunds ($2.45K) remain within the optimal 5% threshold.", "info", "finance"),
            InsightCard("I6", "Overstock Alert", "Overstock detected for ZenFit Yoga Mats (850 units). Consider a promotional discount to liquidate capital.", "warning", "inventory")
        )
    }
}

class RetrofitClient(private val context: Context) {
    private val preferences = UserPreferences(context)

    fun getApiService(): CommerceApiService {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Get dynamic URL and token
        val (url, token) = runBlocking {
            val u = preferences.apiUrl.first()
            val t = preferences.jwtToken.first()
            u to t
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                if (!token.isNullOrEmpty()) {
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(interceptor)
            .build()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(if (url.endsWith("/")) url else "$url/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        return retrofit.create(CommerceApiService::class.java)
    }
}
