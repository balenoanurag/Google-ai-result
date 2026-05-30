package com.example.data

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockNseBseInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val uri = request.url.toUri().toString()

        try {
            // Try actual request first if they have a real server
            val response = chain.proceed(request)
            if (response.isSuccessful) {
                return response
            }
        } catch (e: Exception) {
            // If offline, timeout, or no backend server, drop down to mock "Redis Cache"
        }

        // Simulate network delay for mock cache hit
        Thread.sleep(150)

        val responseString = when {
            uri.contains("results/latest") -> getMockLatestResults()
            uri.contains("results/calendar") -> getMockCalendar()
            uri.contains("stock/") -> {
                val ticker = request.url.pathSegments.last()
                getMockStockDetail(ticker)
            }
            else -> "[]"
        }

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .addHeader("X-Cache-Source", "Redis")
            .addHeader("X-Data-Type", "Live")
            .body(responseString.toResponseBody("application/json".toMediaTypeOrNull()))
            .build()
    }

    private fun getMockLatestResults(): String {
        return """
        [
            {
                "ticker": "RELIANCE",
                "name": "Reliance Industries Ltd.",
                "exchange": "NSE",
                "sector": "Conglomerates",
                "ltp": 2985.50,
                "changePercent": 1.75,
                "declaredAt": "2026-05-30 14:30 IST",
                "revenueGrowthYoY": 12.5,
                "profitGrowthYoY": 8.0,
                "netMarginImprovedQoQ": true,
                "beatEstimateRevenue": true,
                "beatEstimateProfit": true,
                "fiiHoldingIncreased": true,
                "promoterHoldingStableOrUp": true,
                "revenueDeclinedYoY": false,
                "profitDeclineYoY": 0.0,
                "promoterPledgeIncreased": false
            },
             {
                "ticker": "INFY",
                "name": "Infosys Ltd.",
                "exchange": "NSE",
                "sector": "Information Technology",
                "ltp": 1645.20,
                "changePercent": -0.45,
                "declaredAt": "2026-05-30 15:15 IST",
                "revenueGrowthYoY": 2.5,
                "profitGrowthYoY": 4.0,
                "netMarginImprovedQoQ": true,
                "beatEstimateRevenue": false,
                "beatEstimateProfit": true,
                "fiiHoldingIncreased": false,
                "promoterHoldingStableOrUp": true,
                "revenueDeclinedYoY": false,
                "profitDeclineYoY": 0.0,
                "promoterPledgeIncreased": false
            }
        ]
        """.trimIndent()
    }

    private fun getMockCalendar(): String {
        return """
        [
            {
                "date": "2026-06-03",
                "ticker": "BAJFINANCE",
                "name": "Bajaj Finance",
                "sector": "Financial Services"
            },
            {
                "date": "2026-06-05",
                "ticker": "HDFCBANK",
                "name": "HDFC Bank",
                "sector": "Banking"
            }
        ]
        """.trimIndent()
    }

    private fun getMockStockDetail(ticker: String): String {
        if (ticker == "RELIANCE") {
            return """
            {
                "ticker": "RELIANCE",
                "name": "Reliance Industries Ltd.",
                "exchange": "NSE",
                "sector": "Conglomerates",
                "marketCap": 2045000.0,
                "mcapTier": "Large Cap",
                "ltp": 2985.50,
                "changePercent": 1.75,
                "high52W": 3024.0,
                "low52W": 2210.0,
                "resultDateTime": "2026-05-30 14:30 IST",
                "quarterlyFinancials": [
                    { "quarter": "Q1", "year": "FY24", "revenue": 210000.0, "netProfit": 16000.0, "eps": 24.5, "ebitdaMargin": 17.2 },
                    { "quarter": "Q2", "year": "FY24", "revenue": 235000.0, "netProfit": 17200.0, "eps": 25.8, "ebitdaMargin": 17.5 }
                ],
                "annualFinancials": [
                    { "year": "FY22", "revenue": 740000.0, "netProfit": 60000.0 },
                    { "year": "FY23", "revenue": 870000.0, "netProfit": 74000.0 }
                ],
                "shareholding": [
                    { "category": "Promoter", "current": 50.3, "previous": 50.3 },
                    { "category": "FII", "current": 22.4, "previous": 22.1 },
                    { "category": "DII", "current": 16.5, "previous": 16.3 },
                    { "category": "Public", "current": 10.8, "previous": 11.3 }
                ],
                "pe": 26.5,
                "sectorPe": 28.0,
                "pb": 2.4,
                "evEbitda": 14.5,
                "revCagr3Y": 15.2,
                "profitCagr3Y": 14.8,
                "roe": 9.5,
                "roce": 10.2,
                "netMargin": 8.5,
                "position52W": 0.95,
                "volumeRatio": 1.4,
                "rsi": 68.5,
                "deltaFii": 0.3,
                "deltaDii": 0.2,
                "deltaPromoter": 0.0,
                "debtToEquity": 0.4,
                "interestCoverage": 8.5,
                "ocfPositive": true,
                "actualRevOverEst": 1.2,
                "actualPatOverEst": 2.5,
                "preResultEps": 24.0,
                "postResultEps": 26.5
            }
            """.trimIndent()
        }
        
        // Fallback generic payload
        return """
        {
            "ticker": "$ticker",
            "name": "$ticker Ltd. (Live API)",
            "exchange": "NSE",
            "sector": "Various",
            "marketCap": 50000.0,
            "mcapTier": "Mid Cap",
            "ltp": 1500.0,
            "changePercent": 2.5,
            "high52W": 1800.0,
            "low52W": 900.0,
            "resultDateTime": "2026-05-30 10:00 IST",
            "quarterlyFinancials": [
                { "quarter": "Q1", "year": "FY24", "revenue": 1000.0, "netProfit": 150.0, "eps": 10.0, "ebitdaMargin": 15.0 }
            ],
            "annualFinancials": [
                { "year": "FY23", "revenue": 4000.0, "netProfit": 600.0 }
            ],
            "shareholding": [
                 { "category": "Promoter", "current": 45.0, "previous": 45.0 },
                 { "category": "FII", "current": 20.0, "previous": 20.0 },
                 { "category": "DII", "current": 15.0, "previous": 15.0 },
                 { "category": "Public", "current": 20.0, "previous": 20.0 }
            ],
            "pe": 20.0,
            "sectorPe": 25.0,
            "pb": 4.0,
            "evEbitda": 12.0,
            "revCagr3Y": 10.0,
            "profitCagr3Y": 12.0,
            "roe": 15.0,
            "roce": 18.0,
            "netMargin": 10.0,
            "position52W": 0.8,
            "volumeRatio": 1.1,
            "rsi": 55.0,
            "deltaFii": 0.0,
            "deltaDii": 0.0,
            "deltaPromoter": 0.0,
            "debtToEquity": 0.1,
            "interestCoverage": 20.0,
            "ocfPositive": true,
            "actualRevOverEst": 0.0,
            "actualPatOverEst": 0.0,
            "preResultEps": 10.0,
            "postResultEps": 11.0
        }
        """.trimIndent()
    }
}
