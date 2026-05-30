package com.example.data

import android.content.Context
import android.util.Log
import com.example.scoring.ScoringEngine
import com.example.scoring.ScoringParams
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Calendar
import java.util.Locale

class StockRepository(
    private val context: Context,
    private val resultDao: CompanyResultDao,
    private val detailDao: StockDetailDao,
    private val eventDao: CalendarEventDao
) {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val shareholdingAdapter = moshi.adapter(ShareholdingInfo::class.java)
    private val quarterlyAdapter = moshi.adapter<List<QuarterlyFinancial>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, QuarterlyFinancial::class.java)
    )
    private val annualAdapter = moshi.adapter<List<AnnualFinancial>>(
        com.squareup.moshi.Types.newParameterizedType(List::class.java, AnnualFinancial::class.java)
    )

    // Configurable API base url
    var apiBaseUrl: String = "http://10.0.2.2:3000/api/"
        set(value) {
            field = value
            rebuildApi()
        }

    private var api: NseBseApi? = null

    init {
        rebuildApi()
    }

    private fun rebuildApi() {
        try {
            val url = if (apiBaseUrl.endsWith("/")) apiBaseUrl else "$apiBaseUrl/"
            
            val okHttpClient = okhttp3.OkHttpClient.Builder()
                .addInterceptor(MockNseBseInterceptor())
                .build()
                
            val retrofit = Retrofit.Builder()
                .baseUrl(url)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
            api = retrofit.create(NseBseApi::class.java)
        } catch (e: Exception) {
            Log.e("StockRepository", "Failed to build Retrofit API with URL: $apiBaseUrl", e)
            api = null
        }
    }

    // DB flows
    val allResults: Flow<List<CompanyResult>> = resultDao.getAllResults().flowOn(Dispatchers.IO)
    val allEvents: Flow<List<CalendarEvent>> = eventDao.getAllEvents().flowOn(Dispatchers.IO)

    /**
     * Seeds the local DB on launch if it's empty.
     */
    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val existingResults = resultDao.getAllResults().first()
        if (existingResults.isEmpty()) {
            Log.d("StockRepository", "Database empty. Seeding stock records...")
            val results = SeedData.getInitialResults()
            val details = SeedData.getInitialStockDetails()
            val events = SeedData.getInitialCalendarEvents()

            resultDao.insertResults(results)
            detailDao.insertStockDetails(details)
            eventDao.insertEvents(events)
            Log.d("StockRepository", "Seeding complete! Added ${results.size} stocks.")
        }
    }

    suspend fun getStockDetailLocal(ticker: String): StockDetail? = withContext(Dispatchers.IO) {
        return@withContext detailDao.getStockDetail(ticker)
    }

    /**
     * Refresh declared quarterly results from bshada/nse-bse-api.
     */
    suspend fun refreshLatestResults(): Result<Unit> = withContext(Dispatchers.IO) {
        val activeApi = api ?: return@withContext Result.failure(Exception("API client not configured"))
        try {
            val apiResults = activeApi.getLatestResults()
            val resultsToInsert = apiResults.map { apiRes ->
                val params = ScoringParams(
                    revenueGrowthYoY = apiRes.revenueGrowthYoY,
                    profitGrowthYoY = apiRes.profitGrowthYoY,
                    netMarginImprovedQoQ = apiRes.netMarginImprovedQoQ,
                    beatEstimateRevenue = apiRes.beatEstimateRevenue,
                    beatEstimateProfit = apiRes.beatEstimateProfit,
                    fiiHoldingIncreased = apiRes.fiiHoldingIncreased,
                    promoterHoldingStableOrUp = apiRes.promoterHoldingStableOrUp,
                    revenueDeclinedYoY = apiRes.revenueDeclinedYoY,
                    profitDeclineYoY = apiRes.profitDeclineYoY,
                    promoterPledgeIncreased = apiRes.promoterPledgeIncreased
                )
                val rating = ScoringEngine.calculateResultRating(params)
                val suggestion = com.example.scoring.TradeSuggestion.fromRating(rating).title

                CompanyResult(
                    ticker = apiRes.ticker,
                    name = apiRes.name,
                    exchange = apiRes.exchange,
                    sector = apiRes.sector,
                    ltp = apiRes.ltp,
                    changePercent = apiRes.changePercent,
                    rating = rating,
                    suggestion = suggestion,
                    declaredAt = apiRes.declaredAt
                )
            }
            if (resultsToInsert.isNotEmpty()) {
                resultDao.insertResults(resultsToInsert)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("StockRepository", "Error refreshing results feed", e)
            Result.failure(e)
        }
    }

    /**
     * Refresh calendar of upcoming results from the Express API.
     */
    suspend fun refreshCalendarEvents(monthQuery: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
        val activeApi = api ?: return@withContext Result.failure(Exception("API client not configured"))
        try {
            val apiEvents = activeApi.getCalendarEvents(monthQuery)
            val eventsToInsert = apiEvents.mapIndexed { idx, apiEv ->
                // Simulate countdown from current year/month/date
                CalendarEvent(
                    id = idx + 100, // keep IDs safe from initial seeds
                    date = apiEv.date,
                    ticker = apiEv.ticker,
                    name = apiEv.name,
                    sector = apiEv.sector,
                    dateFormatted = apiEv.date, // simple format representation
                    daysCountdown = calculateCountdownDays(apiEv.date)
                )
            }
            if (eventsToInsert.isNotEmpty()) {
                eventDao.clearEvents()
                eventDao.insertEvents(eventsToInsert)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("StockRepository", "Error refreshing results calendar", e)
            Result.failure(e)
        }
    }

    /**
     * Refresh specific stock details and calculate scores live.
     */
    suspend fun refreshStockDetail(ticker: String): Result<StockDetail> = withContext(Dispatchers.IO) {
        val activeApi = api ?: return@withContext Result.failure(Exception("API client not configured"))
        try {
            val apiStock = activeApi.getStockDetail(ticker)
            
            // Calculate dynamic rating and suggestion using the scoring module
            // Check if we have quarterly info to get QoQ margin improvements & YoY growth
            val latestQuarter = apiStock.quarterlyFinancials.firstOrNull()
            val previousQuarter = apiStock.quarterlyFinancials.getOrNull(1)
            
            val revenueGrowthYoY = latestQuarter?.revenueYoY ?: apiStock.revCagr3Y
            val profitGrowthYoY = latestQuarter?.netProfitYoY ?: apiStock.profitCagr3Y
            val netMarginImprovedQoQ = if (latestQuarter != null && previousQuarter != null) {
                latestQuarter.netMargin > previousQuarter.netMargin
            } else {
                apiStock.netMargin > 15.0
            }

            val p = ScoringParams(
                revenueGrowthYoY = revenueGrowthYoY,
                profitGrowthYoY = profitGrowthYoY,
                netMarginImprovedQoQ = netMarginImprovedQoQ,
                beatEstimateRevenue = apiStock.actualRevOverEst > 1.0,
                beatEstimateProfit = apiStock.actualPatOverEst > 1.0,
                fiiHoldingIncreased = apiStock.deltaFii > 0.0,
                promoterHoldingStableOrUp = apiStock.deltaPromoter >= 0.0,
                revenueDeclinedYoY = revenueGrowthYoY < 0.0,
                profitDeclineYoY = if (profitGrowthYoY < 0.0) -profitGrowthYoY else 0.0,
                promoterPledgeIncreased = false
            )
            val scoreRating = ScoringEngine.calculateResultRating(p)

            val compScores = ScoringEngine.calculateCompositeScores(
                pe = apiStock.pe, sectorPe = apiStock.sectorPe, pb = apiStock.pb, evEbitda = apiStock.evEbitda,
                revCagr3Y = apiStock.revCagr3Y, profitCagr3Y = apiStock.profitCagr3Y,
                roe = apiStock.roe, roce = apiStock.roce, netMargin = apiStock.netMargin,
                position52W = apiStock.position52W, volumeRatio = apiStock.volumeRatio, rsi = apiStock.rsi,
                deltaFii = apiStock.deltaFii, deltaDii = apiStock.deltaDii, deltaPromoter = apiStock.deltaPromoter,
                debtToEquity = apiStock.debtToEquity, interestCoverage = apiStock.interestCoverage,
                operatingCashFlowPositive = apiStock.ocfPositive,
                actualRevOverEst = apiStock.actualRevOverEst, actualPatOverEst = apiStock.actualPatOverEst
            )

            val shareholdingList = apiStock.shareholding
            val shareholdingInfo = ShareholdingInfo(shareholdingList)

            val detail = StockDetail(
                ticker = apiStock.ticker,
                name = apiStock.name,
                exchange = apiStock.exchange,
                sector = apiStock.sector,
                marketCap = apiStock.marketCap,
                mcapTier = apiStock.mcapTier,
                ltp = apiStock.ltp,
                changePercent = apiStock.changePercent,
                high52W = apiStock.high52W,
                low52W = apiStock.low52W,
                resultDateTime = apiStock.resultDateTime,
                resultRating = scoreRating,
                quarterlyFinancialsJson = quarterlyAdapter.toJson(apiStock.quarterlyFinancials),
                annualFinancialsJson = annualAdapter.toJson(apiStock.annualFinancials),
                shareholdingJson = shareholdingAdapter.toJson(shareholdingInfo),
                pe = apiStock.pe, sectorPe = apiStock.sectorPe, pb = apiStock.pb, evEbitda = apiStock.evEbitda,
                revCagr3Y = apiStock.revCagr3Y, profitCagr3Y = apiStock.profitCagr3Y,
                roe = apiStock.roe, roce = apiStock.roce, netMargin = apiStock.netMargin,
                position52W = apiStock.position52W, volumeRatio = apiStock.volumeRatio, rsi = apiStock.rsi,
                deltaFii = apiStock.deltaFii, deltaDii = apiStock.deltaDii, deltaPromoter = apiStock.deltaPromoter,
                debtToEquity = apiStock.debtToEquity, interestCoverage = apiStock.interestCoverage,
                ocfPositive = apiStock.ocfPositive,
                actualRevOverEst = apiStock.actualRevOverEst, actualPatOverEst = apiStock.actualPatOverEst,
                preResultEps = apiStock.preResultEps, postResultEps = apiStock.postResultEps,
                valScore = compScores.valuation,
                growthScore = compScores.growth,
                profitScore = compScores.profitability,
                momentumScore = compScores.momentum,
                institutionalScore = compScores.institutional,
                balanceSheetScore = compScores.balanceSheet,
                resultsBeatScore = compScores.resultsBeat,
                overallCompositeScore = compScores.overall
            )

            // Cache details immediately
            detailDao.insertStockDetail(detail)
            
            // Sync inside results list too
            val feedRes = CompanyResult(
                ticker = detail.ticker,
                name = detail.name,
                exchange = detail.exchange,
                sector = detail.sector,
                ltp = detail.ltp,
                changePercent = detail.changePercent,
                rating = detail.resultRating,
                suggestion = com.example.scoring.TradeSuggestion.fromRating(detail.resultRating).title,
                declaredAt = detail.resultDateTime
            )
            resultDao.insertResults(listOf(feedRes))

            Result.success(detail)
        } catch (e: Exception) {
            Log.e("StockRepository", "Error refreshing stock detail from network", e)
            Result.failure(e)
        }
    }

    private fun calculateCountdownDays(dateStr: String): Int {
        try {
            // Assume format "YYYY-MM-DD" E.g., "2026-06-05"
            val parts = dateStr.split("-")
            if (parts.size >= 3) {
                val year = parts[0].toIntOrNull() ?: 2026
                val month = (parts[1].toIntOrNull() ?: 6) - 1 // 0-indexed
                val day = parts[2].toIntOrNull() ?: 5
                
                val targetCal = Calendar.getInstance()
                targetCal.set(year, month, day, 0, 0, 0)
                
                val currentCal = Calendar.getInstance()
                val diffTime = targetCal.timeInMillis - currentCal.timeInMillis
                val diffDays = (diffTime / (1000 * 60 * 60 * 24)).toInt()
                return maxOf(0, diffDays)
            }
        } catch (e: Exception) {
            // Ignore
        }
        return 7
    }
}
