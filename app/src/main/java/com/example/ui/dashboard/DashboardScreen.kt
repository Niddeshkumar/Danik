package com.example.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.ChartPoint
import com.example.models.DashboardMetrics
import com.example.models.ProductItem
import com.example.repository.Resource
import com.example.ui.theme.TrendGreen
import com.example.ui.theme.TrendRed
import com.example.ui.theme.TextGray
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToAnalytics: (String) -> Unit // Navigates to deep metrics tabs
) {
    val dashboardState by viewModel.dashboardState.collectAsState()
    val currency by viewModel.currentCurrency.collectAsState()
    val bizName by viewModel.currentBusinessName.collectAsState()

    var activeChartTab by remember { mutableStateOf(0) } // 0 = Weekly Sales, 1 = Category, 2 = Customer Growth

    val currencySymbol = when (currency) {
        "EUR" -> "€"
        "GBP" -> "£"
        else -> "$"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(bizName, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("Business Intelligence Workspace", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.loadDashboardData(forceRefresh = true) },
                        modifier = Modifier.testTag("dashboard_refresh_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Data")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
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
                    DashboardSkeletonLoader()
                }
                is Resource.Success -> {
                    val metrics = state.data
                    DashboardContent(
                        metrics = metrics,
                        currencySymbol = currencySymbol,
                        activeChartTab = activeChartTab,
                        onChartTabSelected = { activeChartTab = it },
                        onNavigateToAnalytics = onNavigateToAnalytics
                    )
                }
                is Resource.Error -> {
                    DashboardErrorView(
                        message = state.message,
                        onRetry = { viewModel.loadDashboardData(forceRefresh = true) }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardContent(
    metrics: DashboardMetrics,
    currencySymbol: String,
    activeChartTab: Int,
    onChartTabSelected: (Int) -> Unit,
    onNavigateToAnalytics: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Core metrics banner or quick alert
        item {
            QuickOverviewBanner(metrics, currencySymbol)
        }

        // Metrics Grid (2x4 Cards)
        item {
            Text("Key Metrics Today", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "Today's Revenue",
                    value = "$currencySymbol${formatAmount(metrics.todayRevenue)}",
                    icon = Icons.Default.AttachMoney,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).testTag("card_today_revenue")
                )
                MetricCard(
                    title = "Today's Orders",
                    value = "${metrics.todayOrders}",
                    icon = Icons.Default.ShoppingBag,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f).testTag("card_today_orders")
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "Monthly Revenue",
                    value = "$currencySymbol${formatAmount(metrics.monthlyRevenue)}",
                    icon = Icons.Default.Analytics,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f).testTag("card_monthly_revenue")
                )
                MetricCard(
                    title = "Monthly Orders",
                    value = "${metrics.monthlyOrders}",
                    icon = Icons.Default.ShoppingCart,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).testTag("card_monthly_orders")
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "Total Customers",
                    value = "${metrics.totalCustomers}",
                    icon = Icons.Default.People,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f).testTag("card_total_customers")
                )
                MetricCard(
                    title = "Total Products",
                    value = "${metrics.totalProducts}",
                    icon = Icons.Default.Storefront,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f).testTag("card_total_products")
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    title = "Net Profit (Margin)",
                    value = "$currencySymbol${formatAmount(metrics.netProfit)} (${metrics.profitMargin}%)",
                    icon = Icons.Default.TrendingUp,
                    color = TrendGreen,
                    modifier = Modifier.weight(1f).testTag("card_profit")
                )
                val isCriticalStock = metrics.outOfStockCount > 0 || metrics.lowStockCount > 5
                MetricCard(
                    title = "Inventory Status",
                    value = "Low: ${metrics.lowStockCount} | Out: ${metrics.outOfStockCount}",
                    icon = Icons.Default.Warehouse,
                    color = if (isCriticalStock) TrendRed else TrendGreen,
                    modifier = Modifier.weight(1f).testTag("card_inventory")
                )
            }
        }

        // Beautiful Interactive Charts Area
        item {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .testTag("interactive_charts_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Business Charts", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tab Row
                    ScrollableTabRow(
                        selectedTabIndex = activeChartTab,
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent,
                        divider = {},
                        indicator = { tabPositions ->
                            if (activeChartTab < tabPositions.size) {
                                TabRowDefaults.Indicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeChartTab]),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    ) {
                        Tab(selected = activeChartTab == 0, onClick = { onChartTabSelected(0) }) {
                            Text("Weekly Sales", modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Tab(selected = activeChartTab == 1, onClick = { onChartTabSelected(1) }) {
                            Text("Category Share", modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Tab(selected = activeChartTab == 2, onClick = { onChartTabSelected(2) }) {
                            Text("Customer Growth", modifier = Modifier.padding(vertical = 10.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Canvas Renderings
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (activeChartTab) {
                            0 -> WeeklySalesLineChart(points = metrics.weeklySales, currencySymbol = currencySymbol)
                            1 -> CategorySalesDonutChart(items = metrics.categorySales)
                            2 -> CustomerGrowthBarChart(points = metrics.customerGrowth)
                        }
                    }
                }
            }
        }

        // Top Performing Products Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToAnalytics("Products") }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Top Performing Products", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("See Details", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                    Icon(Icons.Default.ArrowForward, contentDescription = null, size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Top Performing Product Items
        items(metrics.topProducts.take(3)) { product ->
            TopProductRow(product = product, currencySymbol = currencySymbol)
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun QuickOverviewBanner(metrics: DashboardMetrics, currencySymbol: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("E-commerce Business Health", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    "Monthly sales grew by ${metrics.salesGrowthPercentage}%. Profits are high, margin is optimal at ${metrics.profitMargin}%.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun TopProductRow(product: ProductItem, currencySymbol: String) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Sold: ${product.salesCount} units | Stock: ${product.stock}", fontSize = 11.sp, color = TextGray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$currencySymbol${formatAmount(product.revenue)}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                Text("Score: ${product.performanceScore}", fontSize = 11.sp, color = TrendGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- BEAUTIFUL NATIVE CANVAS CHARTS ---

@Composable
fun WeeklySalesLineChart(points: List<ChartPoint>, currencySymbol: String) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val maxVal = (points.map { it.value }.maxOrNull() ?: 1.0) * 1.15
        val spacing = width / (points.size - 1)

        val pointsCoordinates = points.mapIndexed { idx, pt ->
            val x = idx * spacing
            val y = height - (pt.value / maxVal * (height - 60)).toFloat() - 30f
            Offset(x, y)
        }

        // Draw background horizontal lines
        for (i in 1..4) {
            val yVal = height * i / 5
            drawLine(
                color = Color.Gray.copy(alpha = 0.15f),
                start = Offset(0f, yVal),
                end = Offset(width, yVal),
                strokeWidth = 2f
            )
        }

        // Fill Path (Gradient under line)
        val fillPath = Path().apply {
            moveTo(0f, height)
            pointsCoordinates.forEach { offset ->
                lineTo(offset.x, offset.y)
            }
            lineTo(width, height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.3f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        // Draw Line
        val strokePath = Path().apply {
            pointsCoordinates.forEachIndexed { idx, offset ->
                if (idx == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
            }
        }

        drawPath(
            path = strokePath,
            color = primaryColor,
            style = Stroke(width = 6f)
        )

        // Draw Points and labels
        pointsCoordinates.forEachIndexed { idx, offset ->
            drawCircle(
                color = secondaryColor,
                radius = 10f,
                center = offset
            )
            drawCircle(
                color = primaryColor,
                radius = 6f,
                center = offset
            )
        }
    }
}

@Composable
fun CategorySalesDonutChart(items: List<com.example.models.CategorySalesItem>) {
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        Color(0xFFFF9100),
        Color(0xFF8E24AA)
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2.5f

        var startAngle = -90f
        items.forEachIndexed { index, item ->
            val sweepAngle = (item.percentage.toFloat() / 100f) * 360f
            val color = colors[index % colors.size]

            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = 50f),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(center.x - radius, center.y - radius)
            )

            startAngle += sweepAngle
        }
    }
}

@Composable
fun CustomerGrowthBarChart(points: List<ChartPoint>) {
    val primaryColor = MaterialTheme.colorScheme.secondary
    val maxVal = (points.map { it.value }.maxOrNull() ?: 1.0) * 1.1

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val barCount = points.size
        val barWidth = (width / barCount) * 0.6f
        val spaceWidth = (width / barCount) * 0.4f

        points.forEachIndexed { idx, pt ->
            val barHeight = (pt.value / maxVal * (height - 60)).toFloat()
            val x = idx * (barWidth + spaceWidth) + (spaceWidth / 2f)
            val y = height - barHeight - 20f

            drawRect(
                color = primaryColor.copy(alpha = 0.8f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight)
            )

            drawRect(
                color = primaryColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, 10f)
            )
        }
    }
}

// --- SKELETON LOADER VIEWS ---

@Composable
fun DashboardSkeletonLoader() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(8.dp)).background(Color.Gray.copy(alpha = 0.2f)))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f).height(100.dp).clip(RoundedCornerShape(8.dp)).background(Color.Gray.copy(alpha = 0.2f)))
            Box(modifier = Modifier.weight(1f).height(100.dp).clip(RoundedCornerShape(8.dp)).background(Color.Gray.copy(alpha = 0.2f)))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f).height(100.dp).clip(RoundedCornerShape(8.dp)).background(Color.Gray.copy(alpha = 0.2f)))
            Box(modifier = Modifier.weight(1f).height(100.dp).clip(RoundedCornerShape(8.dp)).background(Color.Gray.copy(alpha = 0.2f)))
        }
        Box(modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(12.dp)).background(Color.Gray.copy(alpha = 0.2f)))
    }
}

@Composable
fun DashboardErrorView(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = "Error", size = 64.dp, tint = MaterialTheme.colorScheme.error)
            Text("Sync Failed", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(message, textAlign = TextAlign.Center, color = TextGray, fontSize = 14.sp)
            Button(onClick = onRetry) {
                Text("Retry Database Sync")
            }
        }
    }
}

fun formatAmount(amount: Double): String {
    return when {
        amount >= 1_000_000 -> String.format("%.1fM", amount / 1_000_000.0)
        amount >= 1_000 -> String.format("%.1fK", amount / 1_000.0)
        else -> String.format("%.2f", amount)
    }
}

@Composable
fun Icon(imageVector: ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: Color) {
    Icon(imageVector, contentDescription, modifier = Modifier.size(size), tint = tint)
}
