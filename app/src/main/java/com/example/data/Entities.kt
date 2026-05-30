package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "company_results")
data class CompanyResult(
    @PrimaryKey val ticker: String,
    val name: String,
    val exchange: String, // "NSE" or "BSE"
    val sector: String,
    val ltp: Double,
    val changePercent: Double,
    val rating: Int, // 1 to 10
    val suggestion: String, // STRONG BUY, BUY, HOLD, SELL, STRONG SELL
    val declaredAt: String // datetime string in IST e.g. "2026-05-30 14:30 IST"
) : Serializable

@Entity(tableName = "calendar_events")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "YYYY-MM-DD"
    val ticker: String,
    val name: String,
    val sector: String,
    val dateFormatted: String, // E.g., "June 5, 2026"
    val daysCountdown: Int // calculated countdown in days
) : Serializable

@Entity(tableName = "stock_details")
data class StockDetail(
    @PrimaryKey val ticker: String,
    val name: String,
    val exchange: String,
    val sector: String,
    val marketCap: Double, // in ₹ Crores
    val mcapTier: String, // "Large Cap", "Mid Cap", "Small Cap"
    val ltp: Double,
    val changePercent: Double,
    val high52W: Double,
    val low52W: Double,
    val resultDateTime: String, // E.g. "2026-05-30 14:30 IST"
    val resultRating: Int, // 1 to 10
    
    // Financials lists (as serializable strings in database)
    val quarterlyFinancialsJson: String, // List of QuarterlyFinancial
    val annualFinancialsJson: String,    // List of AnnualFinancial
    val shareholdingJson: String,        // ShareholdingInfo
    
    // Composite rating parameters & scores
    val pe: Double,
    val sectorPe: Double,
    val pb: Double,
    val evEbitda: Double,
    val revCagr3Y: Double,
    val profitCagr3Y: Double,
    val roe: Double,
    val roce: Double,
    val netMargin: Double,
    val position52W: Double,
    val volumeRatio: Double,
    val rsi: Double,
    val deltaFii: Double,
    val deltaDii: Double,
    val deltaPromoter: Double,
    val debtToEquity: Double,
    val interestCoverage: Double,
    val ocfPositive: Boolean,
    val actualRevOverEst: Double,
    val actualPatOverEst: Double,
    
    // EPS / P/E values for PE change display
    val preResultEps: Double,
    val postResultEps: Double,
    
    // Ratings
    val valScore: Int,
    val growthScore: Int,
    val profitScore: Int,
    val momentumScore: Int,
    val institutionalScore: Int,
    val balanceSheetScore: Int,
    val resultsBeatScore: Int,
    val overallCompositeScore: Int
) : Serializable

// Sub-classes referenced as serialized JSON
data class QuarterlyFinancial(
    val quarter: String, // e.g. "Q4FY26"
    val revenue: Double, // in ₹ Crores
    val revenueYoY: Double, // % YoY growth
    val netProfit: Double, // in ₹ Crores
    val netProfitYoY: Double, // % YoY growth
    val netMargin: Double // % net margin
)

data class AnnualFinancial(
    val year: String, // e.g. "FY26"
    val revenue: Double, // in ₹ Crores
    val revenueGrowth: Double, // % growth
    val netProfit: Double, // in ₹ Crores
    val netProfitGrowth: Double, // % growth
    val netMargin: Double // % net margin
)

data class ShareholdingCategory(
    val category: String, // "Promoter", "FII", "DII", "Public"
    val current: Double,  // in %
    val previous: Double, // in %
    val delta: Double     // difference
)

data class ShareholdingInfo(
    val categories: List<ShareholdingCategory>
)
