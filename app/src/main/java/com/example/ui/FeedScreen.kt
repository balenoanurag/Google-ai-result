package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanyResult
import com.example.ui.theme.*
import com.example.viewmodel.FeedUiState
import com.example.viewmodel.RadarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: RadarViewModel,
    onStockClick: (String) -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToCompare: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val feedUiState by viewModel.feedUiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterExchange by viewModel.filterExchange.collectAsState()
    val filterSector by viewModel.filterSector.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()
    val isOnlineMode by viewModel.isOnlineMode.collectAsState()

    val sectors = listOf("ALL", "Technology", "Banking", "Automobile", "Financial Services", "Infrastructure & Eng.", "Energy & Conglomerate")
    val exchanges = listOf("ALL", "NSE", "BSE")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Sticky Header Module
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Title and Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "IndiaResultsRadar",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(MintGreen, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Market Open | Live IST Feed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onNavigateToCompare) {
                            Icon(Icons.Default.CompareArrows, contentDescription = "Compare Stocks")
                        }
                        IconButton(onClick = onNavigateToCalendar) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar")
                        }
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                }

                // Search Bar input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search by ticker or name...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("search_ticker_field"),
                    shape = RoundedCornerShape(26.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
                    )
                )

                // Inline quick filters scrollable row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Filter Exchange Spinner
                    exchanges.forEach { ex ->
                        val selected = filterExchange == ex
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setFilterExchange(ex) },
                            label = { Text(ex) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    // Separator
                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.Gray.copy(alpha = 0.5f)))

                    // Sort By selectors
                    FilterChip(
                        selected = sortBy == "LATEST",
                        onClick = { viewModel.setSortBy("LATEST") },
                        label = { Text("Date") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    
                    FilterChip(
                        selected = sortBy == "RATING",
                        onClick = { viewModel.setSortBy("RATING") },
                        label = { Text("Rating") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Live Feed contents list
        when (val state = feedUiState) {
            is FeedUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            is FeedUiState.Success -> {
                val list = state.results
                if (list.isEmpty()) {
                    // Empty UI State Screen
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = "Empty list", modifier = Modifier.size(48.dp), tint = Color.Gray)
                            Text("No quarterly declarations found", fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("Try adjusting your filters or search criteria", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(list) { item ->
                            FeedStockRow(
                                item = item,
                                onClick = { onStockClick(item.ticker) },
                                onCompareToggle = { viewModel.toggleCompareStock(item.ticker) }
                            )
                        }
                    }
                }
            }

            is FeedUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = state.message, color = CoralRed, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { viewModel.triggerRefreshLatestResults() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Retry Network Fetch")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedStockRow(
    item: CompanyResult,
    onClick: () -> Unit,
    onCompareToggle: () -> Unit
) {
    // Determine dynamic rating badge background coloration
    // green (rating >= 8) / yellow (5–7) / red (<= 4)
    val colorAccent = when {
        item.rating >= 8 -> RatingGreen
        item.rating >= 5 -> RatingYellow
        else -> RatingRed
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("row_stock_${item.ticker}"),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rating numeric indicator prefix block
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(colorAccent.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                    .testTag("row_rating_${item.ticker}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.rating.toString(),
                    color = colorAccent,
                    fontSize = 18.sp,
                    fontFamily = MonospaceFamily,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info column
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.ticker,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.exchange,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.sector,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = "Declared At",
                        modifier = Modifier.size(10.dp),
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.declaredAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }

            // Suggestions and Financial stats column
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "₹${String.format("%,.2f", item.ltp)}",
                    fontWeight = FontWeight.Bold,
                    fontFamily = MonospaceFamily,
                    fontSize = 14.sp
                )
                
                val flowColor = if (item.changePercent >= 0.0) MintGreen else CoralRed
                val prefix = if (item.changePercent >= 0.0) "+" else ""
                Text(
                    text = "$prefix${String.format("%.2f", item.changePercent)}%",
                    color = flowColor,
                    fontFamily = MonospaceFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                
                // Display trade suggestion label
                Text(
                    text = item.suggestion,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorAccent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Action Quick compare toggle check
            IconButton(onClick = onCompareToggle, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.CompareArrows,
                    contentDescription = "Quick compare",
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}
