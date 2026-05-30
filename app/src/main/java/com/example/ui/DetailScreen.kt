package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.scoring.TradeSuggestion
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.DetailUiState
import com.example.viewmodel.RadarViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    ticker: String,
    viewModel: RadarViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detailState by viewModel.stockDetailState.collectAsState()

    // Moshi deserializer setup for rendering lists inside Room text
    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val shareholdingAdapter = moshi.adapter(ShareholdingInfo::class.java)
    val quarterlyAdapter = moshi.adapter<List<QuarterlyFinancial>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, QuarterlyFinancial::class.java)
    )
    val annualAdapter = moshi.adapter<List<AnnualFinancial>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, AnnualFinancial::class.java)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stock Analytics Scanner") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
        ) {
            when (val state = detailState) {
                is DetailUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                is DetailUiState.Success -> {
                    val detail = state.detail
                    
                    // Decode financial maps with safety
                    var quarterlyList: List<QuarterlyFinancial> = emptyList()
                    var annualList: List<AnnualFinancial> = emptyList()
                    var shareholdingInfo = ShareholdingInfo(emptyList())
                    try {
                        quarterlyList = quarterlyAdapter.fromJson(detail.quarterlyFinancialsJson) ?: emptyList()
                        annualList = annualAdapter.fromJson(detail.annualFinancialsJson) ?: emptyList()
                        shareholdingInfo = shareholdingAdapter.fromJson(detail.shareholdingJson) ?: ShareholdingInfo(emptyList())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                            .testTag("detail_screen_scroll"),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Section A: Header Metrics
                        SectionHeaderBlock(detail)

                        // Section B: Dyn Pros & Cons (Crucial sequence requirement!)
                        SectionProsConsBlock(detail, quarterlyList)

                        // Section C: Score / Sugesstions
                        SectionSuggestionBlock(detail)

                        // Section D: PE Before / After
                        SectionPEChangeBlock(detail)

                        // Section E: Quarterly Table + Mini Chart trend
                        SectionQuarterlyBlock(quarterlyList)

                        // Section F: Annual metrics
                        SectionAnnualBlock(annualList)

                        // Section G: Shareholding donut trend
                        SectionShareholdingBlock(shareholdingInfo)

                        // Section H: Radar score dashboards
                        SectionRadarDashboardBlock(detail)
                    }
                }

                is DetailUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = state.message, color = CoralRed, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Button(onClick = { viewModel.selectStock(ticker) }) {
                                Text("Retry")
                            }
                        }
                    }
                }

                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Please select a stock ticker to scan...")
                    }
                }
            }
        }
    }
}

// Section A: Detail Header Composable
@Composable
fun SectionHeaderBlock(detail: StockDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = detail.name, style = MaterialTheme.typography.titleLarge)
                    Text(text = "${detail.ticker} : ${detail.exchange} • ${detail.sector}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = detail.mcapTier, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }

            Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.10f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "LTP (Current Private price)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₹${String.format("%,.2f", detail.ltp)}",
                            fontFamily = MonospaceFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        
                        val chgCol = if (detail.changePercent >= 0.0) MintGreen else CoralRed
                        val sign = if (detail.changePercent >= 0.0) "+" else ""
                        Text(
                            text = "($sign${String.format("%.2f", detail.changePercent)}%)",
                            color = chgCol,
                            fontFamily = MonospaceFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Market Cap", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    Text(
                        text = "₹${String.format("%,.0f Cr", detail.marketCap)}",
                        fontFamily = MonospaceFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "52W Range: ₹${String.format("%.1f", detail.low52W)} - ₹${String.format("%.1f", detail.high52W)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )

                Text(
                    text = "Result Declared: ${detail.resultDateTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}

// Section B: Dynamic Pros and Cons Composable
@Composable
fun SectionProsConsBlock(detail: StockDetail, quarterlyList: List<QuarterlyFinancial>) {
    val pros = remember(detail, quarterlyList) {
        val list = mutableListOf<String>()
        // Generate pros from real metrics
        if (detail.roe > 15.0) list.add("High Return on Equity (ROE: ${String.format("%.1f", detail.roe)}%)")
        if (detail.roce > 15.0) list.add("Exceptional Return on Capital Employed (ROCE: ${String.format("%.1f", detail.roce)}%)")
        if (detail.debtToEquity < 0.2) list.add("Extremely healthy debt structure (D/E: ${String.format("%.2f", detail.debtToEquity)})")
        if (detail.deltaFii > 0.0) list.add("Increasing Foreign Institutional portfolio interest (+${String.format("%.2f", detail.deltaFii)}%)")
        if (detail.actualPatOverEst > 1.05) list.add("Beating quarterly analyst estimates comfortably")
        
        val latestMargin = quarterlyList.firstOrNull()?.netMargin ?: 0.0
        if (latestMargin > 15.0) list.add("Consistently robust net profit margins (${String.format("%.1f", latestMargin)}%)")
        
        if (list.isEmpty()) list.add("Promoters maintain major stable holding indices")
        list
    }

    val cons = remember(detail) {
        val list = mutableListOf<String>()
        // Generate risk vectors
        if (detail.pe > detail.sectorPe * 1.25) list.add("Trading at higher premium vs counterpart average PE")
        if (detail.debtToEquity > 1.0) list.add("Heightened leveraged debt liability (D/E: ${String.format("%.2f", detail.debtToEquity)})")
        if (detail.deltaPromoter < 0.0) list.add("Traceable promoter divestment delta noticed recently")
        if (detail.interestCoverage < 3.0) list.add("Marginal interest coverage score (${String.format("%.1f", detail.interestCoverage)})")
        if (detail.rsi > 70.0) list.add("Short term RSI signals technical overbought zones (${String.format("%.1f", detail.rsi)})")
        
        if (list.isEmpty()) list.add("Competitive sectoral pricing pressures could affect margins")
        list
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "B. PROS & CONS SIGNALS",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Pros
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.ThumbUp, contentDescription = "Pros", tint = MintGreen, modifier = Modifier.size(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    pros.forEach { pro ->
                        Text(text = "• $pro", style = MaterialTheme.typography.bodyMedium, color = DarkTextPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Cons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.ThumbDown, contentDescription = "Cons", tint = CoralRed, modifier = Modifier.size(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    cons.forEach { con ->
                        Text(text = "• $con", style = MaterialTheme.typography.bodyMedium, color = DarkTextPrimary)
                    }
                }
            }
        }
    }
}

// Section C: Trade Suggestion + Result Rating Badge
@Composable
fun SectionSuggestionBlock(detail: StockDetail) {
    val ratingAccent = when {
        detail.resultRating >= 8 -> RatingGreen
        detail.resultRating >= 5 -> RatingYellow
        else -> RatingRed
    }

    val suggestion = TradeSuggestion.fromRating(detail.resultRating)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ratingAccent.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "C. RADAR SUGGESTION",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ratingAccent
                )
                Text(
                    text = suggestion.title,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = ratingAccent
                )
                Text(
                    text = "Suggested recommendation based on quarterly metrics, valuation, and institutional delta",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Result rating badge /10
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = detail.resultRating.toString(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ratingAccent,
                    fontFamily = MonospaceFamily
                )
                Text(
                    text = "RATING",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Text(
                    text = "/ 10",
                    fontSize = 11.sp,
                    fontFamily = MonospaceFamily,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f)
                )
            }
        }
    }
}

// Section D: P/E Before and After Composable
@Composable
fun SectionPEChangeBlock(detail: StockDetail) {
    // Pre-Result vs Post-Result metrics computed directly from EPS
    val prePE = detail.pe
    // Calculate post-result PE based on the difference in post result EPS
    val postPE = if (detail.postResultEps > 0) detail.ltp / detail.postResultEps else prePE
    val pbChange = 0.0 // computed change if PB is static or dynamic
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "D. P/E MATRIX ADJUSTMENT",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Table Headers
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Metric", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold)
                Text(text = "Pre-Result", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "Post-Result", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "Change %", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            }

            Divider()

            // Row 1: EPS
            val epsChangePercent = if (detail.preResultEps > 0) ((detail.postResultEps - detail.preResultEps) / detail.preResultEps) * 100.0 else 0.0
            val epsSign = if (epsChangePercent >= 0.0) "↑" else "↓"
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "EPS (Earnings Per Share)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium)
                Text(text = "₹${String.format("%.2f", detail.preResultEps)}", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                Text(text = "₹${String.format("%.2f", detail.postResultEps)}", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                Text(
                    text = "$epsSign ${String.format("%.1f", Math.abs(epsChangePercent))}%",
                    modifier = Modifier.weight(1f),
                    fontFamily = MonospaceFamily,
                    color = if (epsChangePercent >= 0.0) MintGreen else CoralRed,
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Bold
                )
            }

            // Row 2: PE
            val peChangePercent = if (prePE > 0) ((postPE - prePE) / prePE) * 100.0 else 0.0
            val peSign = if (peChangePercent <= 0.0) "↓" else "↑" // PE decreasing on high profit is positive!
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "P/E Ratio (TTM)", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium)
                Text(text = String.format("%.2f", prePE), modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                Text(text = String.format("%.2f", postPE), modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                Text(
                    text = "$peSign ${String.format("%.1f", Math.abs(peChangePercent))}%",
                    modifier = Modifier.weight(1f),
                    fontFamily = MonospaceFamily,
                    color = if (peChangePercent <= 0.0) MintGreen else CoralRed, // lower PE represents improved value!
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Bold
                )
            }

            // Row 3: PB Ratio
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "P/B Ratio", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium)
                Text(text = String.format("%.2f", detail.pb), modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                Text(text = String.format("%.2f", detail.pb), modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                Text(text = "0.0%", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, color = Color.Gray, textAlign = TextAlign.End)
            }
        }
    }
}

// Section E: Quarterly Financials (Table + Revenue mini bar chart)
@Composable
fun SectionQuarterlyBlock(quarterlyList: List<QuarterlyFinancial>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "E. QUARTERLY HISTORIC TREND (Last 6)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Mini bar charts drawing
            QuarterlyRevenueBarChart(
                financials = quarterlyList,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Data tabular display
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Quarter", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Text(text = "Rev ₹Cr", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "YoY%", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "PAT ₹Cr", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "NPM%", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            }

            Divider()

            quarterlyList.take(6).forEach { q ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = q.quarter, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(text = String.format("%,.0f", q.revenue), modifier = Modifier.weight(1.2f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                    
                    val revColor = if (q.revenueYoY >= 0.0) MintGreen else CoralRed
                    Text(text = "${String.format("%.1f", q.revenueYoY)}%", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, color = revColor, textAlign = TextAlign.End)
                    Text(text = String.format("%,.0f", q.netProfit), modifier = Modifier.weight(1.2f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                    Text(text = "${String.format("%.1f", q.netMargin)}%", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                }
            }
        }
    }
}

// Section F: Annual Financials Composable
@Composable
fun SectionAnnualBlock(annualList: List<AnnualFinancial>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "F. ANNUAL FINANCIAL TIMELINE (Last 4 Y)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Year", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Text(text = "Revenue ₹Cr", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "Rev Gr%", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "PAT ₹Cr", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "Margin%", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            }

            Divider()

            annualList.forEach { y ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = y.year, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(text = String.format("%,.0f", y.revenue), modifier = Modifier.weight(1.2f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                    Text(text = "${String.format("%.1f", y.revenueGrowth)}%", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, color = if (y.revenueGrowth >= 0.0) MintGreen else CoralRed, textAlign = TextAlign.End)
                    Text(text = String.format("%,.0f", y.netProfit), modifier = Modifier.weight(1.2f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                    Text(text = "${String.format("%.1f", y.netMargin)}%", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                }
            }
        }
    }
}

// Section G: Shareholding Trend Composable
@Composable
fun SectionShareholdingBlock(info: ShareholdingInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "G. SHAREHOLDING PATTERN TREND",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Canvas drawing Donut component
            ShareholdingDonutChart(
                categories = info.categories,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tabulated detail comparisons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Class", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold)
                Text(text = "Current %", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "Prior quarter %", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                Text(text = "Change Δ", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            }

            Divider()

            info.categories.forEach { cat ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = cat.category, modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.bodyMedium)
                    Text(text = "${String.format("%.2f", cat.current)}%", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                    Text(text = "${String.format("%.2f", cat.previous)}%", modifier = Modifier.weight(1f), fontFamily = MonospaceFamily, textAlign = TextAlign.End)
                    
                    val deltaCol = if (cat.delta > 0) MintGreen else if (cat.delta < 0) CoralRed else Color.Gray
                    val deltaLabel = if (cat.delta > 0) "+${String.format("%.2f", cat.delta)}%" else if (cat.delta < 0) "${String.format("%.2f", cat.delta)}%" else "0.00"
                    Text(
                        text = deltaLabel,
                        modifier = Modifier.weight(1f),
                        fontFamily = MonospaceFamily,
                        color = deltaCol,
                        textAlign = TextAlign.End,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Section H: Radar score dashboards & Level indicators
@Composable
fun SectionRadarDashboardBlock(detail: StockDetail) {
    val scoresList = listOf(
        detail.valScore,
        detail.growthScore,
        detail.profitScore,
        detail.momentumScore,
        detail.institutionalScore,
        detail.balanceSheetScore,
        detail.resultsBeatScore,
        detail.overallCompositeScore
    )

    val dimensions = listOf(
        "Valuation",
        "Growth",
        "Profitability",
        "Momentum",
        "Institutional",
        "Balance Sheet",
        "Results Beat",
        "Overall"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = "H. COMPOSITE RADAR SCORES INDEX",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Radar Chart Composable
            CompositeRadarChart(
                titles = dimensions,
                scores = scoresList,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Side Progress level boards
            dimensions.forEachIndexed { i, title ->
                val score = scoresList[i]
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (title == "Overall") FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (title == "Overall") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$score / 100",
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = MonospaceFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = score / 100f,
                        color = if (title == "Overall") MaterialTheme.colorScheme.primary else TealAccent,
                        trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .height(6.dp)
                    )
                }
            }
        }
    }
}
