package com.example.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val token: String,
    val email: String,
    val username: String,
    val businessName: String
)

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val email: String,
    val password: String,
    val username: String,
    val businessName: String
)

@JsonClass(generateAdapter = true)
data class DashboardMetrics(
    val todayRevenue: Double,
    val todayOrders: Int,
    val monthlyRevenue: Double,
    val monthlyOrders: Int,
    val totalCustomers: Int,
    val totalProducts: Int,
    val netProfit: Double,
    val profitMargin: Double,
    val lowStockCount: Int,
    val outOfStockCount: Int,
    
    // Charts
    val dailySales: List<ChartPoint>,
    val weeklySales: List<ChartPoint>,
    val monthlyRevenueTrend: List<ChartPoint>,
    val categorySales: List<CategorySalesItem>,
    val topProducts: List<ProductItem>,
    val customerGrowth: List<ChartPoint>,
    val inventoryTrend: List<ChartPoint>,
    
    // Detailed metrics
    val averageOrderValue: Double,
    val salesGrowthPercentage: Double,
    val refundsAmount: Double,
    val refundRate: Double,
    val discountsAmount: Double,
    val comparePrevMonth: Double,
    val comparePrevYear: Double,
    
    // Product analytics
    val bestSellers: List<ProductItem>,
    val worstSellers: List<ProductItem>,
    val highestRevenueProducts: List<ProductItem>,
    val lowStockProducts: List<ProductItem>,
    val categoryPerformance: List<PerformanceItem>,
    val brandPerformance: List<PerformanceItem>,
    
    // Customer analytics
    val newCustomers: Int,
    val returningCustomers: Int,
    val customerLifetimeValue: Double,
    val repeatPurchaseRate: Double,
    val geographicDistribution: List<GeoItem>,
    val customerSegments: List<SegmentItem>,
    val averagePurchaseFrequency: Double, // orders per customer
    val topCustomersList: List<CustomerItem>,
    
    // Inventory analytics
    val currentStockValue: Double,
    val fastMovingItems: List<ProductItem>,
    val slowMovingItems: List<ProductItem>,
    val overstockItems: List<ProductItem>,
    val restockSuggestions: List<RestockSuggestion>,
    
    // Financial dashboard
    val grossRevenue: Double,
    val netRevenue: Double,
    val profit: Double,
    val tax: Double,
    val discounts: Double,
    val refunds: Double,
    val netMargin: Double,
    val monthlyProfitTrend: List<ChartPoint>
)

@JsonClass(generateAdapter = true)
data class ChartPoint(
    val label: String,
    val value: Double,
    val valueSecondary: Double? = null
)

@JsonClass(generateAdapter = true)
data class CategorySalesItem(
    val category: String,
    val sales: Double,
    val percentage: Double
)

@JsonClass(generateAdapter = true)
data class ProductItem(
    val id: String,
    val name: String,
    val category: String,
    val brand: String,
    val price: Double,
    val stock: Int,
    val salesCount: Int,
    val revenue: Double,
    val performanceScore: Int // 0 to 100
)

@JsonClass(generateAdapter = true)
data class PerformanceItem(
    val name: String,
    val sales: Double,
    val growth: Double,
    val score: Int
)

@JsonClass(generateAdapter = true)
data class GeoItem(
    val region: String,
    val customerCount: Int,
    val revenue: Double
)

@JsonClass(generateAdapter = true)
data class SegmentItem(
    val segmentName: String, // e.g., "VIP", "Churn Risk", "Active", "New"
    val count: Int,
    val revenuePercentage: Double
)

@JsonClass(generateAdapter = true)
data class CustomerItem(
    val id: String,
    val name: String,
    val email: String,
    val location: String,
    val totalSpent: Double,
    val orderCount: Int,
    val lastPurchaseDate: String
)

@JsonClass(generateAdapter = true)
data class RestockSuggestion(
    val productId: String,
    val productName: String,
    val currentStock: Int,
    val velocity: Int, // items sold per week
    val suggestedQuantity: Int,
    val urgency: String // "High", "Medium", "Low"
)

@JsonClass(generateAdapter = true)
data class NotificationItem(
    val id: String,
    val type: String, // "revenue_drop", "low_inventory", "orders_spike", "high_value_customer", "refund_rate"
    val title: String,
    val message: String,
    val timestamp: Long,
    var isRead: Boolean = false
)

@JsonClass(generateAdapter = true)
data class InsightCard(
    val id: String,
    val title: String,
    val message: String,
    val type: String, // "success", "warning", "info", "alert"
    val category: String, // "sales", "inventory", "customer", "finance"
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ReportItem(
    val id: String,
    val title: String,
    val type: String, // "Sales", "Inventory", "Financial", "Customer"
    val format: String, // "PDF", "Excel"
    val timestamp: Long,
    val status: String, // "Generated", "Processing", "Failed"
    val size: String,
    val isScheduled: Boolean = false,
    val scheduleFrequency: String = "" // "Daily", "Weekly", "Monthly", "None"
)
