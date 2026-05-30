package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyResultDao {
    @Query("SELECT * FROM company_results ORDER BY declaredAt DESC")
    fun getAllResults(): Flow<List<CompanyResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResults(results: List<CompanyResult>)

    @Query("DELETE FROM company_results")
    suspend fun clearResults()
}

@Dao
interface StockDetailDao {
    @Query("SELECT * FROM stock_details WHERE ticker = :ticker LIMIT 1")
    suspend fun getStockDetail(ticker: String): StockDetail?

    @Query("SELECT * FROM stock_details")
    fun getAllStockDetails(): Flow<List<StockDetail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockDetail(detail: StockDetail)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockDetails(details: List<StockDetail>)

    @Query("DELETE FROM stock_details")
    suspend fun clearStockDetails()
}

@Dao
interface CalendarEventDao {
    @Query("SELECT * FROM calendar_events ORDER BY date ASC")
    fun getAllEvents(): Flow<List<CalendarEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<CalendarEvent>)

    @Query("DELETE FROM calendar_events")
    suspend fun clearEvents()
}
