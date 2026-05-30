package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalendarEvent
import com.example.ui.theme.AmberYellow
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MonospaceFamily
import com.example.viewmodel.CalendarUiState
import com.example.viewmodel.RadarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: RadarViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calendarUiState by viewModel.calendarUiState.collectAsState()
    var selectedDate by remember { mutableStateOf<String?>("2026-06-03") } // HDFC/SBI result dates

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quarterly Results Calendar") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Section Label
            Text(
                text = "Results declared by Date",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            when (val state = calendarUiState) {
                is CalendarUiState.Loading -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                is CalendarUiState.Success -> {
                    val events = state.events
                    
                    // Simple structured monthly grid for June 2026 standard views
                    val juneDates = (1..30).map { day ->
                        val dateFormatted = "2026-06-${String.format("%02d", day)}"
                        val count = events.count { it.date == dateFormatted }
                        CalendarDayCell(day = day, dateString = dateFormatted, count = count)
                    }

                    // Calendar Grid Render
                    Text(text = "June 2026", fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) {
                        items(juneDates) { dayCell ->
                            val isSelected = selectedDate == dayCell.dateString
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { selectedDate = dayCell.dateString }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayCell.day.toString(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onBackground
                                    )
                                    if (dayCell.count > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .background(AmberYellow, RoundedCornerShape(7.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayCell.count.toString(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black,
                                                fontFamily = MonospaceFamily
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Divider()

                    // Countdown section list for clicked date
                    val selectedEventsForDay = events.filter { it.date == selectedDate }
                    Text(
                        text = "Announcements on: ${selectedDate ?: "Select a date"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (selectedEventsForDay.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No upcoming results announced for this date", color = Color.Gray, fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(selectedEventsForDay) { ev ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().testTag("calendar_event_${ev.ticker}"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(text = ev.ticker, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Text(text = ev.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                                            Box(
                                                modifier = Modifier
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(text = ev.sector, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        // Countdown clock/pill
                                        Box(
                                            modifier = Modifier
                                                .background(MintGreen.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "${ev.daysCountdown} Days Left",
                                                color = MintGreen,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 12.sp,
                                                fontFamily = MonospaceFamily
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                is CalendarUiState.Error -> {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

data class CalendarDayCell(
    val day: Int,
    val dateString: String,
    val count: Int
)
