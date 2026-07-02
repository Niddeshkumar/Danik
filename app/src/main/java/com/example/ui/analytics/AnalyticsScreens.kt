package com.example.ui.analytics

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.*
import com.example.repository.Resource
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.dashboard.WeeklySalesLineChart
import com.example.ui.dashboard.CustomerGrowthBarChart
import com.example.ui.dashboard.formatAmount
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsMainScreen(
    dashboardViewModel: DashboardViewModel,
    initialTab: String = "Sales"
) {
    val dashboardState by dashboardViewModel.dashboardState.collectAsState()
    val currency by dashboardViewModel.currentCurrency.collectAsState()

    var activeSubTab by remember { mutableStateOf(initialTab) }
    val tabs = listOf("Sales", "Products", "Customers", "Inventory", "Finance")

    val currencySymbol = when (currency) {
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "$"
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                TopAppBar(
                    title = { Text("Deep Analytics Center", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
                // Sub-tabs Selection Row
                ScrollableTabRow(
                    selectedTabIndex = tabs.indexOf(activeSubTab),
                    edgePadding = 16.dp,
                    containerColor = MaterialTheme.colorScheme.background,
                    divider = {},
                    indicator = { tabPositions ->
                        val index = tabs.indexOf(activeSubTab)
                        if (index >= 0 && index < tabPositions.size) {
                            TabRowDefaults.Indicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[index]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    tabs.forEach { tab ->
                        Tab(
                            selected = activeSubTab == tab,
                            onClick = { activeSubTab = tab },
                            modifier = Modifier.testTag("analytics_tab_$tab")
                        ) {
                            Text(
                                text = tab,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (val state = dashboardState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is Resource.Success -> {
                    val metrics = state.data
                    when (activeSubTab) {
                        "Sales" -> SalesAnalyticsView(metrics, currencySymbol)
                        "Products" -> ProductAnalyticsView(metrics, currencySymbol)
                        "Customers" -> CustomerAnalyticsView(metrics, currencySymbol)
                        "Inventory" -> InventoryAnalyticsView(metrics, currencySymbol)
                        "Finance" -> FinancialAnalyticsView(metrics, currencySymbol)
                    }
                }
                is Resource.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Failed to load metrics: ${state.message}", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

// --- 1. SALES ANALYTICS VIEW ---
@Composable
fun SalesAnalyticsView(metrics: DashboardMetrics, currencySymbol: String) {
    var dateFilter by remember { mutableStateOf("Last 30 Days") }
    val filters = listOf("Today", "Yesterday", "Last 7 Days", "Last 30 Days", "Last 90 Days", "Monthly", "Yearly")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sales Period Filter", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextGray)
            Text(
                text = dateFilter,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )
        }

        ScrollableTabRow(
            selectedTabIndex = filters.indexOf(dateFilter),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            filters.forEach { filter ->
                Tab(
                    selected = dateFilter == filter,
                    onClick = { dateFilter = filter }
                ) {
                    Text(filter, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Summary metrics
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailStatsCard(
                title = "Average Order Value",
                value = "$currencySymbol${formatAmount(metrics.averageOrderValue)}",
                subtitle = "Per transaction",
                icon = Icons.Default.ShoppingCart,
                modifier = Modifier.weight(1f)
            )
            DetailStatsCard(
                title = "Sales Growth %",
                value = "+${metrics.salesGrowthPercentage}%",
                subtitle = "Month-over-month",
                icon = Icons.Default.TrendingUp,
                color = TrendGreen,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailStatsCard(
                title = "Refund Analysis",
                value = "$currencySymbol${formatAmount(metrics.refundsAmount)}",
                subtitle = "${metrics.refundRate}% refund rate",
                icon = Icons.Default.Undo,
                color = TrendRed,
                modifier = Modifier.weight(1f)
            )
            DetailStatsCard(
                title = "Discount Analysis",
                value = "$currencySymbol${formatAmount(metrics.discountsAmount)}",
                subtitle = "Promo campaigns",
                icon = Icons.Default.Percent,
                color = AccentOrange,
                modifier = Modifier.weight(1f)
            )
        }

        // Comparison Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Period Performance Comparisons", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Comparison with Previous Month", fontSize = 12.sp, color = TextGray)
                    Text("+${metrics.comparePrevMonth}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TrendGreen)
                }
                Divider(color = Color.Gray.copy(alpha = 0.1f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Comparison with Previous Year", fontSize = 12.sp, color = TextGray)
                    Text("+${metrics.comparePrevYear}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TrendGreen)
                }
            }
        }

        // Weekly Sales graph card
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Sales Revenue Trend (Active Period)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    WeeklySalesLineChart(points = metrics.weeklySales, currencySymbol = currencySymbol)
                }
            }
        }
    }
}

// --- 2. PRODUCT ANALYTICS VIEW ---
@Composable
fun ProductAnalyticsView(metrics: DashboardMetrics, currencySymbol: String) {
    var productFilter by remember { mutableStateOf("Best Sellers") }
    val tabs = listOf("Best Sellers", "Worst Sellers", "Low / Out of Stock")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScrollableTabRow(
            selectedTabIndex = tabs.indexOf(productFilter),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            tabs.forEach { tab ->
                Tab(
                    selected = productFilter == tab,
                    onClick = { productFilter = tab }
                ) {
                    Text(tab, modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        val activeList = when (productFilter) {
            "Worst Sellers" -> metrics.worstSellers
            "Low / Out of Stock" -> metrics.lowStockProducts
            else -> metrics.bestSellers
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Summary header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Product Name", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextGray, modifier = Modifier.weight(2f))
                    Text("Sales", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextGray, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                    Text("Score", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextGray, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                }
            }

            items(activeList) { product ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(2f)) {
                            Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Category: ${product.category} | Stock: ${product.stock}", fontSize = 11.sp, color = TextGray)
                        }
                        Text(
                            text = "${product.salesCount}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            val scoreColor = when {
                                product.performanceScore >= 80 -> TrendGreen
                                product.performanceScore >= 50 -> AccentOrange
                                else -> TrendRed
                            }
                            Text(
                                text = "${product.performanceScore}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = scoreColor,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(scoreColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Categories Performance section
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Category Performance Score", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(metrics.categoryPerformance) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Sales: $currencySymbol${formatAmount(item.sales)}", fontSize = 11.sp, color = TextGray)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("+${item.growth}%", fontSize = 12.sp, color = TrendGreen, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${item.score}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 3. CUSTOMER ANALYTICS VIEW ---
@Composable
fun CustomerAnalyticsView(metrics: DashboardMetrics, currencySymbol: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Customer acquisition metrics
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailStatsCard(
                title = "New Customers",
                value = "${metrics.newCustomers}",
                subtitle = "Acquired this month",
                icon = Icons.Default.PersonAdd,
                modifier = Modifier.weight(1f)
            )
            DetailStatsCard(
                title = "Returning Customers",
                value = "${metrics.returningCustomers}",
                subtitle = "Active this month",
                icon = Icons.Default.Repeat,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailStatsCard(
                title = "Customer Lifetime Value",
                value = "$currencySymbol${formatAmount(metrics.customerLifetimeValue)}",
                subtitle = "On average",
                icon = Icons.Default.Stars,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            DetailStatsCard(
                title = "Repeat Purchase Rate",
                value = "${metrics.repeatPurchaseRate}%",
                subtitle = "Optimal target: > 50%",
                icon = Icons.Default.Loop,
                color = TrendGreen,
                modifier = Modifier.weight(1f)
            )
        }

        // Customer Segments Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Customer Segmentation", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                metrics.customerSegments.forEach { segment ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(segment.segmentName, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("${segment.revenuePercentage}% Rev Share", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = (segment.revenuePercentage.toFloat() / 100f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Top Customers List
        Text("VIP / Top Spending Customers", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        metrics.topCustomersList.forEach { customer ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${customer.location} | ${customer.orderCount} orders", fontSize = 11.sp, color = TextGray)
                    }
                    Text(
                        "$currencySymbol${formatAmount(customer.totalSpent)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// --- 4. INVENTORY ANALYTICS VIEW ---
@Composable
fun InventoryAnalyticsView(metrics: DashboardMetrics, currencySymbol: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick inventory value card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Current Stock Value", fontSize = 12.sp, color = TextGray, fontWeight = FontWeight.Medium)
                    Text("$currencySymbol${formatAmount(metrics.currentStockValue)}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
                Icon(
                    imageVector = Icons.Default.Inventory,
                    contentDescription = "Inventory Value Icon",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            }
        }

        // Fast & Slow items row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(modifier = Modifier.weight(1f).height(120.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("Fast Moving Items", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TrendGreen)
                    metrics.fastMovingItems.firstOrNull()?.let {
                        Text(it.name, fontWeight = FontWeight.Medium, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Velocity: ${it.salesCount} / mo", fontSize = 10.sp, color = TextGray)
                    }
                }
            }
            Card(modifier = Modifier.weight(1f).height(120.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("Slow Moving Items", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TrendRed)
                    metrics.slowMovingItems.firstOrNull()?.let {
                        Text(it.name, fontWeight = FontWeight.Medium, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Velocity: ${it.salesCount} / mo", fontSize = 10.sp, color = TextGray)
                    }
                }
            }
        }

        // Restock Suggestions List
        Text("AI Restock Suggestions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        metrics.restockSuggestions.forEach { suggestion ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(suggestion.productName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Stock: ${suggestion.currentStock} units | Sales: ${suggestion.velocity}/wk", fontSize = 11.sp, color = TextGray)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Order +${suggestion.suggestedQuantity}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        val badgeColor = if (suggestion.urgency == "High") TrendRed else AccentOrange
                        Text(
                            text = suggestion.urgency,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(badgeColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- 5. FINANCIAL ANALYTICS VIEW ---
@Composable
fun FinancialAnalyticsView(metrics: DashboardMetrics, currencySymbol: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Detailed Profit Grid
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Income Statement Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                FinanceLineItem("Gross Revenue", metrics.grossRevenue, currencySymbol)
                FinanceLineItem("Discounts Applied", -metrics.discounts, currencySymbol, color = TrendRed)
                FinanceLineItem("Refunds Handled", -metrics.refunds, currencySymbol, color = TrendRed)

                Divider(color = Color.Gray.copy(alpha = 0.15f))

                FinanceLineItem("Net Revenue", metrics.netRevenue, currencySymbol, isBold = true)
                FinanceLineItem("Taxes (VAT / Sales)", -metrics.tax, currencySymbol, color = TrendRed)

                Divider(color = Color.Gray.copy(alpha = 0.15f))

                FinanceLineItem("Net Operating Profit", metrics.profit, currencySymbol, isBold = true, color = TrendGreen)
                FinanceLineItem("Net Profit Margin", metrics.netMargin, "%", isBold = true, color = TrendGreen)
            }
        }

        // Financial trends line chart
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Monthly Profit Trends", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    WeeklySalesLineChart(points = metrics.monthlyProfitTrend, currencySymbol = currencySymbol)
                }
            }
        }
    }
}

@Composable
fun FinanceLineItem(
    label: String,
    value: Double,
    suffix: String,
    isBold: Boolean = false,
    color: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = if (isBold) MaterialTheme.colorScheme.onBackground else TextGray
        )
        val formattedVal = if (suffix == "%") String.format("%.1f", value) else formatAmount(value)
        val sign = if (value < 0) "" else ""
        Text(
            text = "$sign${if (suffix != "%") suffix else ""}$formattedVal${if (suffix == "%") suffix else ""}",
            fontSize = if (isBold) 14.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun DetailStatsCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = TextGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(icon, null, modifier = Modifier.size(18.dp), tint = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.primary)
            }
            Column {
                Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 10.sp, color = TextGray)
            }
        }
    }
}
