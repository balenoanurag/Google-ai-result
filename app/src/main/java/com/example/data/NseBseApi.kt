package com.example.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Retrofit payload mappings matching bshada/nse-bse-api format
data class ApiResultDeclaration(
    val ticker: String,
    val name: String,
    val exchange: String,
    val sector: String,
    val ltp: Double,
    val changePercent: Double,
    val declaredAt: String,
    val revenueGrowthYoY: Double,
    val profitGrowthYoY: Double,
    val netMarginImprovedQoQ: Boolean,
    val beatEstimateRevenue: Boolean,
    val beatEstimateProfit: Boolean,
    val fiiHoldingIncreased: Boolean,
    val promoterHoldingStableOrUp: Boolean,
    val revenueDeclinedYoY: Boolean,
    val profitDeclineYoY: Double,
    val promoterPledgeIncreased: Boolean
)

data class ApiCalendarEvent(
    val date: String,
    val ticker: String,
    val name: String,
    val sector: String
)

data class ApiStockDetail(
    val ticker: String,
    val name: String,
    val exchange: String,
    val sector: String,
    val marketCap: Double,
    val mcapTier: String,
    val ltp: Double,
    val changePercent: Double,
    val high52W: Double,
    val low52W: Double,
    val resultDateTime: String,
    val quarterlyFinancials: List<QuarterlyFinancial>,
    val annualFinancials: List<AnnualFinancial>,
    val shareholding: List<ShareholdingCategory>,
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
    val preResultEps: Double,
    val postResultEps: Double
)

interface NseBseApi {

    @GET("results/latest")
    suspend fun getLatestResults(): List<ApiResultDeclaration>

    @GET("results/calendar")
    suspend fun getCalendarEvents(@Query("month") month: String?): List<ApiCalendarEvent>

    @GET("stock/{ticker}")
    suspend fun getStockDetail(@Path("ticker") ticker: String): ApiStockDetail
}
