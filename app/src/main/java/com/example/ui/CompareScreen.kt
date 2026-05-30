package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StockDetail
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MonospaceFamily
import com.example.viewmodel.RadarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    viewModel: RadarViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val compareList by viewModel.compareStocksList.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stock Multi-Comparison Grid") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (compareList.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearComparison() }) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear all", tint = CoralRed)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("compare_screen_layout"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title descriptor
            Text(
                text = "Stock Comparison Deck",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (compareList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "No stocks selected for comparison yet",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "To compare tickers, go to results feed and tap the compare button on each stock card (up to 3).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = "Showing ${compareList.size} of 3 selected tickers side-by-side:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )

                // Comparison matrix
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Headers Row (Tickers)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Metríc",
                            modifier = Modifier.weight(1.2f),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        compareList.forEach { stock ->
                            Text(
                                text = stock.ticker,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    Divider()

                    // Names Row
                    ComparisonTextRow(label = "Company", list = compareList) { it.name }
                    // Sector
                    ComparisonTextRow(label = "Sector", list = compareList) { it.sector }
                    // LTP
                    ComparisonTextRow(label = "Price (LTP)", list = compareList) { "₹${String.format("%,.1f", it.ltp)}" }
                    // Result Rating
                    ComparisonTextRow(label = "Result Rating", list = compareList) { "${it.resultRating} / 10" }
                    // Suggestion
                    ComparisonTextRow(label = "Suggestion", list = compareList) {
                        com.example.scoring.TradeSuggestion.fromRating(it.resultRating).title
                    }

                    Divider()

                    // Composite Scores
                    Text(text = "COMPOSITE SCORES INDEX (/100)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    ComparisonTextRow(label = "Valuation", list = compareList) { "${it.valScore}" }
                    ComparisonTextRow(label = "Growth Metrics", list = compareList) { "${it.growthScore}" }
                    ComparisonTextRow(label = "Profitability", list = compareList) { "${it.profitScore}" }
                    ComparisonTextRow(label = "Momentum", list = compareList) { "${it.momentumScore}" }
                    ComparisonTextRow(label = "Institutional", list = compareList) { "${it.institutionalScore}" }
                    ComparisonTextRow(label = "Balance Sheet", list = compareList) { "${it.balanceSheetScore}" }
                    ComparisonTextRow(label = "Results Beat", list = compareList) { "${it.resultsBeatScore}" }
                    ComparisonTextRow(label = "Overall Score", list = compareList) { "${it.overallCompositeScore}" }

                    Divider()

                    // Historical Metrics
                    Text(text = "VALUATION INDEXES & SHIFTS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    ComparisonTextRow(label = "P/E", list = compareList) { String.format("%.1f", it.pe) }
                    ComparisonTextRow(label = "Sector P/E", list = compareList) { String.format("%.1f", it.sectorPe) }
                    ComparisonTextRow(label = "P/B Ratio", list = compareList) { String.format("%.1f", it.pb) }
                    ComparisonTextRow(label = "EV / EBITDA", list = compareList) { String.format("%.1f", it.evEbitda) }
                    
                    // Shareholding Delta
                    ComparisonTextRow(label = "FII delta Δ", list = compareList) {
                        val sign = if (it.deltaFii >= 0.0) "+" else ""
                        "$sign${String.format("%.2f", it.deltaFii)}%"
                    }
                    ComparisonTextRow(label = "Promoter delta Δ", list = compareList) {
                        val sign = if (it.deltaPromoter >= 0.0) "+" else ""
                        "$sign${String.format("%.2f", it.deltaPromoter)}%"
                    }
                }
            }
        }
    }
}

@Composable
fun ComparisonTextRow(
    label: String,
    list: List<StockDetail>,
    valueExtractor: (StockDetail) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1.2f),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        list.forEach { item ->
            val value = valueExtractor(item)
            val isGreen = value.contains("+") || value.contains("BUY")
            val isRed = value.contains("-") || value.contains("SELL")
            
            Text(
                text = value,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = if (value.any { it.isDigit() }) MonospaceFamily else FontFamily.Default,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = if (isGreen) MintGreen else if (isRed) CoralRed else MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
