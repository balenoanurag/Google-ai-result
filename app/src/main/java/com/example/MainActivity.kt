package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.data.AppDatabase
import com.example.data.StockRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.RadarViewModel
import kotlinx.coroutines.flow.collectLatest

sealed class Screen {
    object Feed : Screen()
    data class Detail(val ticker: String) : Screen()
    object Calendar : Screen()
    object Compare : Screen()
    object Settings : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Suppress layout overlap and set edge-to-edge styling
        enableEdgeToEdge()

        // 1. Setup SQLite Room Database Singleton Layer
        val db = AppDatabase.getDatabase(this)
        
        // 2. Setup Central Coordinates Repository
        val repository = StockRepository(
            context = this,
            resultDao = db.companyResultDao(),
            detailDao = db.stockDetailDao(),
            eventDao = db.calendarEventDao()
        )

        setContent {
            // Instantiate ViewModel with standard provider factory
            val factory = RadarViewModel.provideFactory(application, repository)
            val viewModel: RadarViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            
            // Collect theme configurations
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val context = LocalContext.current

            // Setup toast message streams
            LaunchedEffect(viewModel.toastNotification) {
                viewModel.toastNotification.collectLatest { message ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }

            // Navigation State Controller
            var currentScreen by remember { mutableStateOf<Screen>(Screen.Feed) }

            // Clean Back Press Handling
            BackHandler(enabled = currentScreen != Screen.Feed) {
                currentScreen = Screen.Feed
            }

            MyApplicationTheme(darkTheme = isDarkMode) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Beautiful animated state transition layout
                    @OptIn(ExperimentalAnimationApi::class)
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            slideInHorizontally(initialOffsetX = { 600 }) togetherWith 
                                slideOutHorizontally(targetOffsetX = { -600 })
                        },
                        modifier = Modifier.padding(innerPadding)
                    ) { screen ->
                        when (screen) {
                            is Screen.Feed -> {
                                FeedScreen(
                                    viewModel = viewModel,
                                    onStockClick = { ticker ->
                                        viewModel.selectStock(ticker)
                                        currentScreen = Screen.Detail(ticker)
                                    },
                                    onNavigateToCalendar = {
                                        viewModel.triggerRefreshCalendarEvents()
                                        currentScreen = Screen.Calendar
                                    },
                                    onNavigateToCompare = {
                                        currentScreen = Screen.Compare
                                    },
                                    onNavigateToSettings = {
                                        currentScreen = Screen.Settings
                                    }
                                )
                            }

                            is Screen.Detail -> {
                                DetailScreen(
                                    ticker = screen.ticker,
                                    viewModel = viewModel,
                                    onBack = { currentScreen = Screen.Feed }
                                )
                            }

                            is Screen.Calendar -> {
                                CalendarScreen(
                                    viewModel = viewModel,
                                    onBack = { currentScreen = Screen.Feed }
                                )
                            }

                            is Screen.Compare -> {
                                CompareScreen(
                                    viewModel = viewModel,
                                    onBack = { currentScreen = Screen.Feed }
                                )
                            }

                            is Screen.Settings -> {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onBack = { currentScreen = Screen.Feed }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
