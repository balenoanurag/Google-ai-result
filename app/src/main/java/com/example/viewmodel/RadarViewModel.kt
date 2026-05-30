package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface FeedUiState {
    object Loading : FeedUiState
    data class Success(val results: List<CompanyResult>) : FeedUiState
    data class Error(val message: String) : FeedUiState
}

sealed interface CalendarUiState {
    object Loading : CalendarUiState
    data class Success(val events: List<CalendarEvent>) : CalendarUiState
    data class Error(val message: String) : CalendarUiState
}

sealed interface DetailUiState {
    object Idle : DetailUiState
    object Loading : DetailUiState
    data class Success(val detail: StockDetail) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class RadarViewModel(
    application: Application,
    private val repository: StockRepository
) : AndroidViewModel(application) {

    // Global Settings & Dark Mode state
    private val _isDarkMode = MutableStateFlow(true) // active default charcoal dark mode!
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _isOnlineMode = MutableStateFlow(true) // default to offline cache + optional online toggle
    val isOnlineMode = _isOnlineMode.asStateFlow()

    private val _apiBaseUrlState = MutableStateFlow(repository.apiBaseUrl)
    val apiBaseUrlState = _apiBaseUrlState.asStateFlow()

    // Filter and Sort states (Home Feed)
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filterExchange = MutableStateFlow("ALL") // "ALL", "NSE", "BSE"
    val filterExchange = _filterExchange.asStateFlow()

    private val _filterSector = MutableStateFlow("ALL") // "ALL", "Technology", "Banking", etc.
    val filterSector = _filterSector.asStateFlow()

    private val _filterMcapTier = MutableStateFlow("ALL") // "ALL", "Large Cap", "Mid Cap"
    val filterMcapTier = _filterMcapTier.asStateFlow()

    private val _sortBy = MutableStateFlow("LATEST") // "LATEST", "RATING", "MCAP"
    val sortBy = _sortBy.asStateFlow()

    private val _toastNotification = MutableSharedFlow<String>()
    val toastNotification = _toastNotification.asSharedFlow()

    // Home Feed state
    private val filtersFlow = combine(
        _searchQuery,
        _filterExchange,
        _filterSector,
        _filterMcapTier,
        _sortBy
    ) { query, exchange, sector, mcap, sort ->
        FilterState(query, exchange, sector, mcap, sort)
    }

    private data class FilterState(val query: String, val exchange: String, val sector: String, val mcap: String, val sort: String)

    val feedUiState: StateFlow<FeedUiState> = combine(
        repository.allResults,
        filtersFlow
    ) { results, filters ->
        val query = filters.query
        val exchange = filters.exchange
        val sector = filters.sector
        val mcap = filters.mcap
        val sort = filters.sort

        var filteredList = results.filter { item ->
            val matchesQuery = item.ticker.contains(query, ignoreCase = true) || item.name.contains(query, ignoreCase = true)
            val matchesExchange = exchange == "ALL" || item.exchange.equals(exchange, ignoreCase = true)
            val matchesSector = sector == "ALL" || item.sector.equals(sector, ignoreCase = true)
            
            // Under this reactive layout, we combine results beautifully.
            matchesQuery && matchesExchange && matchesSector
        }

        // Apply sorting
        filteredList = when (sort) {
            "RATING" -> filteredList.sortedByDescending { it.rating }
            "LATEST" -> filteredList.sortedByDescending { it.declaredAt }
            else -> filteredList
        }

        FeedUiState.Success(filteredList)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FeedUiState.Loading
    )

    // Calendar state
    val calendarUiState: StateFlow<CalendarUiState> = repository.allEvents
        .map { events -> CalendarUiState.Success(events) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CalendarUiState.Loading
        )

    // Active stock detail
    private val _stockDetailState = MutableStateFlow<DetailUiState>(DetailUiState.Idle)
    val stockDetailState = _stockDetailState.asStateFlow()

    // Standalone stock comparison checklist (Up to 3 stocks)
    private val _compareStocksList = MutableStateFlow<List<StockDetail>>(emptyList())
    val compareStocksList = _compareStocksList.asStateFlow()

    init {
        // Run database initialization from seed data on launch automatically
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
            if (_isOnlineMode.value) {
                triggerRefreshLatestResults()
                triggerRefreshCalendarEvents()
            }
        }
    }

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleMode() {
        _isOnlineMode.value = !_isOnlineMode.value
    }

    fun updateApiUrl(newUrl: String) {
        _apiBaseUrlState.value = newUrl
        repository.apiBaseUrl = newUrl
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterExchange(exchange: String) {
        _filterExchange.value = exchange
    }

    fun setFilterSector(sector: String) {
        _filterSector.value = sector
    }

    fun setFilterMcapTier(tier: String) {
        _filterMcapTier.value = tier
    }

    fun setSortBy(sort: String) {
        _sortBy.value = sort
    }

    /**
     * Trigger fresh load from configured Express API endpoints.
     */
    fun triggerRefreshLatestResults() {
        viewModelScope.launch {
            // If offline mode is toggled, do nothing on network but show notification
            if (!_isOnlineMode.value) {
                _toastNotification.emit("Latest results synced from local database cache")
                return@launch
            }
            
            val result = repository.refreshLatestResults()
            if (result.isSuccess) {
                _toastNotification.emit("Live data synchronized via API & Redis cache")
            } else {
                _toastNotification.emit("Data unavailable — retry")
            }
        }
    }

    /**
     * Trigger Calendar fresh load.
     */
    fun triggerRefreshCalendarEvents() {
        viewModelScope.launch {
            if (!_isOnlineMode.value) {
                return@launch
            }
            repository.refreshCalendarEvents()
        }
    }

    /**
     * Load unique stock detail dashboard. Calculates values first locally, or attempts network refresh if online.
     */
    fun selectStock(ticker: String) {
        viewModelScope.launch {
            _stockDetailState.value = DetailUiState.Loading
            
            // 1. Try local Room first to provide visual rendering instantly (Skeleton Loader)
            val cachedDetail = repository.getStockDetailLocal(ticker)
            if (cachedDetail != null) {
                _stockDetailState.value = DetailUiState.Success(cachedDetail)
            }
            
            // 2. If online mode is enabled, fetch fresh stats over Network
            if (_isOnlineMode.value) {
                val result = repository.refreshStockDetail(ticker)
                if (result.isSuccess) {
                    _stockDetailState.value = DetailUiState.Success(result.getOrThrow())
                } else if (cachedDetail == null) {
                    // Fail completely only if we had absolutely no cached copy of this stock
                    _stockDetailState.value = DetailUiState.Error("Data unavailable — retry")
                }
            } else if (cachedDetail == null) {
                _stockDetailState.value = DetailUiState.Error("Data unavailable — retry")
            }
        }
    }

    /**
     * Add stock to comparison sheet (up to 3).
     */
    fun toggleCompareStock(ticker: String) {
        viewModelScope.launch {
            val list = _compareStocksList.value.toMutableList()
            val existing = list.firstOrNull { it.ticker == ticker }
            if (existing != null) {
                list.remove(existing)
                _compareStocksList.value = list
            } else {
                if (list.size >= 3) {
                    _toastNotification.emit("Maximum 3 stocks can be compared side-by-side!")
                    return@launch
                }
                
                // Fetch details
                val detail = repository.getStockDetailLocal(ticker)
                if (detail != null) {
                    list.add(detail)
                    _compareStocksList.value = list
                } else {
                    _toastNotification.emit("Please click to open Stock Details first to load comparative parameters!")
                }
            }
        }
    }

    fun clearComparison() {
        _compareStocksList.value = emptyList()
    }

    // Factory helper
    companion object {
        fun provideFactory(
            application: Application,
            repository: StockRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return RadarViewModel(application, repository) as T
            }
        }
    }
}
