package com.example.ui.insights

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.models.InsightCard
import com.example.repository.Resource
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(viewModel: InsightsViewModel) {
    val insightsState by viewModel.insightsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Business Advisor", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                actions = {
                    IconButton(
                        onClick = { viewModel.loadInsights(forceRefresh = true) },
                        modifier = Modifier.testTag("insights_regenerate_appbar")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Regenerate Analysis")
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
            when (val state = insightsState) {
                is Resource.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Gemini is analyzing your database metrics...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is Resource.Success -> {
                    InsightsListContent(
                        insights = state.data,
                        onRegenerate = { viewModel.loadInsights(forceRefresh = true) }
                    )
                }
                is Resource.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Default.Warning, "Error Icon", modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
                            Text("Gemini Analysis Unavailable", fontWeight = FontWeight.Bold)
                            Text(state.message, color = TextGray, textAlign = TextAlign.Center, fontSize = 14.sp)
                            Button(onClick = { viewModel.loadInsights(forceRefresh = true) }) {
                                Text("Retry Analysis")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InsightsListContent(
    insights: List<InsightCard>,
    onRegenerate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Feature Glow card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, "AI", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text("Empowered by Google Gemini", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Deep analytical natural language recommendations", fontSize = 11.sp, color = TextGray)
                        }
                    }

                    Text(
                        "CommerceInsight AI utilizes direct LLM REST processing to synthesize metrics on sales, stock levels, and refunds. This advisory console automatically surfaces risks and guides inventory restocking workflows.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Button(
                        onClick = onRegenerate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("regenerate_insights_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Re-analyze Live Metrics", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Executive Action items", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
        }

        items(insights) { insight ->
            val color = when (insight.type) {
                "success" -> TrendGreen
                "warning" -> AccentOrange
                "alert" -> TrendRed
                else -> MaterialTheme.colorScheme.secondary
            }

            val icon = when (insight.type) {
                "success" -> Icons.Default.CheckCircle
                "warning" -> Icons.Default.Warning
                "alert" -> Icons.Default.Campaign
                else -> Icons.Default.Info
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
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
                        Icon(icon, "Insight Type Icon", tint = color, modifier = Modifier.size(20.dp))
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = insight.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = insight.category.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray
                            )
                        }
                        Text(
                            text = insight.message,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
