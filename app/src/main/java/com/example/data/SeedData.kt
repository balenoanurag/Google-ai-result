package com.example.data

import com.example.scoring.ScoringEngine
import com.example.scoring.ScoringParams

object SeedData {

    fun getInitialResults(): List<CompanyResult> {
        return getInitialStockDetails().map { detail ->
            CompanyResult(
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
        }
    }

    fun getInitialCalendarEvents(): List<CalendarEvent> {
        return listOf(
            CalendarEvent(
                id = 1,
                date = "2026-06-02",
                ticker = "WIPRO",
                name = "Wipro Ltd.",
                sector = "Technology",
                dateFormatted = "June 2, 2026",
                daysCountdown = 3
            ),
            CalendarEvent(
                id = 2,
                date = "2026-06-03",
                ticker = "SBIN",
                name = "State Bank of India",
                sector = "Banking",
                dateFormatted = "June 3, 2026",
                daysCountdown = 4
            ),
            CalendarEvent(
                id = 3,
                date = "2026-06-05",
                ticker = "HINDUNILVR",
                name = "Hindustan Unilever Ltd.",
                sector = "FMCG",
                dateFormatted = "June 5, 2026",
                daysCountdown = 6
            ),
            CalendarEvent(
                id = 4,
                date = "2026-06-10",
                ticker = "BAJFINANCE",
                name = "Bajaj Finance Ltd.",
                sector = "Financial Services",
                dateFormatted = "June 10, 2026",
                daysCountdown = 11
            ),
            CalendarEvent(
                id = 5,
                date = "2026-06-12",
                ticker = "MARUTI",
                name = "Maruti Suzuki India Ltd.",
                sector = "Automobile",
                dateFormatted = "June 12, 2026",
                daysCountdown = 13
            )
        )
    }

    fun getInitialStockDetails(): List<StockDetail> {
        val tcsJsonQuarterly = """
            [
                {"quarter": "Q4FY26", "revenue": 64250.0, "revenueYoY": 16.2, "netProfit": 12850.0, "netProfitYoY": 24.1, "netMargin": 20.0},
                {"quarter": "Q3FY26", "revenue": 62500.0, "revenueYoY": 12.3, "netProfit": 11900.0, "netProfitYoY": 15.5, "netMargin": 19.04},
                {"quarter": "Q2FY26", "revenue": 60900.0, "revenueYoY": 10.8, "netProfit": 11500.0, "netProfitYoY": 13.2, "netMargin": 18.88},
                {"quarter": "Q1FY26", "revenue": 59100.0, "revenueYoY": 9.4, "netProfit": 11100.0, "netProfitYoY": 11.0, "netMargin": 18.78},
                {"quarter": "Q4FY25", "revenue": 56200.0, "revenueYoY": 8.1, "netProfit": 10500.0, "netProfitYoY": 9.8, "netMargin": 18.68},
                {"quarter": "Q3FY25", "revenue": 54500.0, "revenueYoY": 7.5, "netProfit": 10200.0, "netProfitYoY": 8.4, "netMargin": 18.72}
            ]
        """.trimIndent()

        val tcsJsonAnnual = """
            [
                {"year": "FY26", "revenue": 246750.0, "revenueGrowth": 12.5, "netProfit": 47350.0, "netProfitGrowth": 16.5, "netMargin": 19.18},
                {"year": "FY25", "revenue": 219300.0, "revenueGrowth": 9.8, "netProfit": 40650.0, "netProfitGrowth": 8.5, "netMargin": 18.53},
                {"year": "FY24", "revenue": 199700.0, "revenueGrowth": 8.5, "netProfit": 37450.0, "netProfitGrowth": 6.8, "netMargin": 18.75},
                {"year": "FY23", "revenue": 184000.0, "revenueGrowth": 11.2, "netProfit": 35050.0, "netProfitGrowth": 10.1, "netMargin": 19.04}
            ]
        """.trimIndent()

        val tcsShareholding = """
            {
                "categories": [
                    {"category": "Promoter", "current": 72.4, "previous": 72.4, "delta": 0.0},
                    {"category": "FII", "current": 12.8, "previous": 12.3, "delta": 0.5},
                    {"category": "DII", "current": 9.7, "previous": 10.1, "delta": -0.4},
                    {"category": "Public", "current": 5.1, "previous": 5.2, "delta": -0.1}
                ]
            }
        """.trimIndent()

        val tcsParams = ScoringParams(
            revenueGrowthYoY = 16.2,
            profitGrowthYoY = 24.1,
            netMarginImprovedQoQ = true,
            beatEstimateRevenue = true,
            beatEstimateProfit = true,
            fiiHoldingIncreased = true,
            promoterHoldingStableOrUp = true,
            revenueDeclinedYoY = false,
            profitDeclineYoY = 0.0,
            promoterPledgeIncreased = false
        )
        val tcsRating = ScoringEngine.calculateResultRating(tcsParams)
        val tcsScores = ScoringEngine.calculateCompositeScores(
            pe = 28.5, sectorPe = 32.0, pb = 12.4, evEbitda = 18.9,
            revCagr3Y = 10.2, profitCagr3Y = 11.5, roe = 43.1, roce = 51.5, netMargin = 19.18,
            position52W = 82.5, volumeRatio = 1.15, rsi = 61.2,
            deltaFii = 0.5, deltaDii = -0.4, deltaPromoter = 0.0,
            debtToEquity = 0.02, interestCoverage = 95.0, operatingCashFlowPositive = true,
            actualRevOverEst = 1.02, actualPatOverEst = 1.05
        )

        val tcs = StockDetail(
            ticker = "TCS",
            name = "Tata Consultancy Services Ltd.",
            exchange = "NSE",
            sector = "Technology",
            marketCap = 1385420.0,
            mcapTier = "Large Cap",
            ltp = 3820.50,
            changePercent = 1.25,
            high52W = 4250.0,
            low52W = 3150.0,
            resultDateTime = "2026-05-30 16:15 IST",
            resultRating = tcsRating,
            quarterlyFinancialsJson = tcsJsonQuarterly,
            annualFinancialsJson = tcsJsonAnnual,
            shareholdingJson = tcsShareholding,
            pe = 28.5, sectorPe = 32.0, pb = 12.4, evEbitda = 18.9,
            revCagr3Y = 10.2, profitCagr3Y = 11.5, roe = 43.1, roce = 51.5, netMargin = 19.18,
            position52W = 82.5, volumeRatio = 1.15, rsi = 61.2,
            deltaFii = 0.5, deltaDii = -0.4, deltaPromoter = 0.0,
            debtToEquity = 0.02, interestCoverage = 95.0, ocfPositive = true,
            actualRevOverEst = 1.02, actualPatOverEst = 1.05,
            preResultEps = 125.0, postResultEps = 134.0,
            valScore = tcsScores.valuation,
            growthScore = tcsScores.growth,
            profitScore = tcsScores.profitability,
            momentumScore = tcsScores.momentum,
            institutionalScore = tcsScores.institutional,
            balanceSheetScore = tcsScores.balanceSheet,
            resultsBeatScore = tcsScores.resultsBeat,
            overallCompositeScore = tcsScores.overall
        )

        // Reliance Industries
        val relianceQuarterly = """
            [
                {"quarter": "Q4FY26", "revenue": 242000.0, "revenueYoY": 18.5, "netProfit": 18950.0, "netProfitYoY": 21.3, "netMargin": 7.83},
                {"quarter": "Q3FY26", "revenue": 235400.0, "revenueYoY": 15.2, "netProfit": 18200.0, "netProfitYoY": 14.8, "netMargin": 7.73},
                {"quarter": "Q2FY26", "revenue": 231700.0, "revenueYoY": 11.1, "netProfit": 17800.0, "netProfitYoY": 12.1, "netMargin": 7.68},
                {"quarter": "Q1FY26", "revenue": 226900.0, "revenueYoY": 8.5, "netProfit": 17300.0, "netProfitYoY": 9.5, "netMargin": 7.62},
                {"quarter": "Q4FY25", "revenue": 221000.0, "revenueYoY": 7.8, "netProfit": 16500.0, "netProfitYoY": 8.1, "netMargin": 7.46},
                {"quarter": "Q3FY25", "revenue": 215300.0, "revenueYoY": 6.9, "netProfit": 15900.0, "netProfitYoY": 7.2, "netMargin": 7.38}
            ]
        """.trimIndent()

        val relianceAnnual = """
            [
                {"year": "FY26", "revenue": 936000.0, "revenueGrowth": 14.8, "netProfit": 72250.0, "netProfitGrowth": 18.2, "netMargin": 7.72},
                {"year": "FY25", "revenue": 815000.0, "revenueGrowth": 10.2, "netProfit": 61100.0, "netProfitGrowth": 9.1, "netMargin": 7.50},
                {"year": "FY24", "revenue": 739400.0, "revenueGrowth": 8.0, "netProfit": 56000.0, "netProfitGrowth": 7.2, "netMargin": 7.57},
                {"year": "FY23", "revenue": 684500.0, "revenueGrowth": 11.5, "netProfit": 52200.0, "netProfitGrowth": 9.5, "netMargin": 7.63}
            ]
        """.trimIndent()

        val relianceShareholding = """
            {
                "categories": [
                    {"category": "Promoter", "current": 50.39, "previous": 50.39, "delta": 0.0},
                    {"category": "FII", "current": 22.15, "previous": 21.85, "delta": 0.3},
                    {"category": "DII", "current": 16.55, "previous": 16.15, "delta": 0.4},
                    {"category": "Public", "current": 10.91, "previous": 11.61, "delta": -0.7}
                ]
            }
        """.trimIndent()

        val relianceParams = ScoringParams(
            revenueGrowthYoY = 18.5,
            profitGrowthYoY = 21.3,
            netMarginImprovedQoQ = true,
            beatEstimateRevenue = true,
            beatEstimateProfit = true,
            fiiHoldingIncreased = true,
            promoterHoldingStableOrUp = true,
            revenueDeclinedYoY = false,
            profitDeclineYoY = 0.0,
            promoterPledgeIncreased = false
        )
        val relianceRating = ScoringEngine.calculateResultRating(relianceParams)
        val relianceScores = ScoringEngine.calculateCompositeScores(
            pe = 24.2, sectorPe = 20.8, pb = 2.4, evEbitda = 12.5,
            revCagr3Y = 11.0, profitCagr3Y = 12.5, roe = 9.8, roce = 11.5, netMargin = 7.72,
            position52W = 75.0, volumeRatio = 1.3, rsi = 58.0,
            deltaFii = 0.3, deltaDii = 0.4, deltaPromoter = 0.0,
            debtToEquity = 0.38, interestCoverage = 8.2, operatingCashFlowPositive = true,
            actualRevOverEst = 1.03, actualPatOverEst = 1.04
        )

        val reliance = StockDetail(
            ticker = "RELIANCE",
            name = "Reliance Industries Ltd.",
            exchange = "NSE",
            sector = "Energy & Conglomerate",
            marketCap = 1855420.0,
            mcapTier = "Large Cap",
            ltp = 2420.75,
            changePercent = -0.45,
            high52W = 2750.0,
            low52W = 2110.0,
            resultDateTime = "2026-05-28 17:30 IST",
            resultRating = relianceRating,
            quarterlyFinancialsJson = relianceQuarterly,
            annualFinancialsJson = relianceAnnual,
            shareholdingJson = relianceShareholding,
            pe = 24.2, sectorPe = 20.8, pb = 2.4, evEbitda = 12.5,
            revCagr3Y = 11.0, profitCagr3Y = 12.5, roe = 9.8, roce = 11.5, netMargin = 7.72,
            position52W = 75.0, volumeRatio = 1.3, rsi = 58.0,
            deltaFii = 0.3, deltaDii = 0.4, deltaPromoter = 0.0,
            debtToEquity = 0.38, interestCoverage = 8.2, ocfPositive = true,
            actualRevOverEst = 1.03, actualPatOverEst = 1.04,
            preResultEps = 95.0, postResultEps = 100.0,
            valScore = relianceScores.valuation,
            growthScore = relianceScores.growth,
            profitScore = relianceScores.profitability,
            momentumScore = relianceScores.momentum,
            institutionalScore = relianceScores.institutional,
            balanceSheetScore = relianceScores.balanceSheet,
            resultsBeatScore = relianceScores.resultsBeat,
            overallCompositeScore = relianceScores.overall
        )

        // HDFC Bank
        val hdfcQuarterly = """
            [
                {"quarter": "Q4FY26", "revenue": 49500.0, "revenueYoY": 19.8, "netProfit": 16500.0, "netProfitYoY": 25.1, "netMargin": 33.3},
                {"quarter": "Q3FY26", "revenue": 47200.0, "revenueYoY": 16.5, "netProfit": 15800.0, "netProfitYoY": 20.2, "netMargin": 33.47},
                {"quarter": "Q2FY26", "revenue": 45100.0, "revenueYoY": 14.1, "netProfit": 15100.0, "netProfitYoY": 18.0, "netMargin": 33.48},
                {"quarter": "Q1FY26", "revenue": 43500.0, "revenueYoY": 12.0, "netProfit": 14600.0, "netProfitYoY": 16.1, "netMargin": 33.56},
                {"quarter": "Q4FY25", "revenue": 41200.0, "revenueYoY": 10.5, "netProfit": 13200.0, "netProfitYoY": 13.5, "netMargin": 32.03},
                {"quarter": "Q3FY25", "revenue": 39500.0, "revenueYoY": 9.8, "netProfit": 12800.0, "netProfitYoY": 12.0, "netMargin": 32.40}
            ]
        """.trimIndent()

        val hdfcAnnual = """
            [
                {"year": "FY26", "revenue": 185300.0, "revenueGrowth": 16.5, "netProfit": 62000.0, "netProfitGrowth": 20.1, "netMargin": 33.45},
                {"year": "FY25", "revenue": 159000.0, "revenueGrowth": 13.2, "netProfit": 51600.0, "netProfitGrowth": 15.0, "netMargin": 32.45},
                {"year": "FY24", "revenue": 140400.0, "revenueGrowth": 11.0, "netProfit": 44900.0, "netProfitGrowth": 11.2, "netMargin": 31.98},
                {"year": "FY23", "revenue": 126500.0, "revenueGrowth": 12.5, "netProfit": 40300.0, "netProfitGrowth": 14.1, "netMargin": 31.85}
            ]
        """.trimIndent()

        val hdfcShareholding = """
            {
                "categories": [
                    {"category": "Promoter", "current": 0.0, "previous": 0.0, "delta": 0.0},
                    {"category": "FII", "current": 52.1, "previous": 51.6, "delta": 0.5},
                    {"category": "DII", "current": 30.2, "previous": 29.8, "delta": 0.4},
                    {"category": "Public", "current": 17.7, "previous": 18.6, "delta": -0.9}
                ]
            }
        """.trimIndent()

        val hdfcParams = ScoringParams(
            revenueGrowthYoY = 19.8,
            profitGrowthYoY = 25.1,
            netMarginImprovedQoQ = false,
            beatEstimateRevenue = true,
            beatEstimateProfit = true,
            fiiHoldingIncreased = true,
            promoterHoldingStableOrUp = true,
            revenueDeclinedYoY = false,
            profitDeclineYoY = 0.0,
            promoterPledgeIncreased = false
        )
        val hdfcRating = ScoringEngine.calculateResultRating(hdfcParams)
        val hdfcScores = ScoringEngine.calculateCompositeScores(
            pe = 18.5, sectorPe = 22.0, pb = 2.8, evEbitda = 11.2,
            revCagr3Y = 13.6, profitCagr3Y = 15.1, roe = 16.5, roce = 18.2, netMargin = 33.45,
            position52W = 65.0, volumeRatio = 1.1, rsi = 54.0,
            deltaFii = 0.5, deltaDii = 0.4, deltaPromoter = 0.0,
            debtToEquity = 1.25, interestCoverage = 12.5, operatingCashFlowPositive = true,
            actualRevOverEst = 1.01, actualPatOverEst = 1.03
        )

        val hdfcBank = StockDetail(
            ticker = "HDFCBANK",
            name = "HDFC Bank Ltd.",
            exchange = "NSE",
            sector = "Banking",
            marketCap = 1215420.0,
            mcapTier = "Large Cap",
            ltp = 1585.50,
            changePercent = 2.45,
            high52W = 1810.0,
            low52W = 1380.0,
            resultDateTime = "2026-05-27 12:30 IST",
            resultRating = hdfcRating,
            quarterlyFinancialsJson = hdfcQuarterly,
            annualFinancialsJson = hdfcAnnual,
            shareholdingJson = hdfcShareholding,
            pe = 18.5, sectorPe = 22.0, pb = 2.8, evEbitda = 11.2,
            revCagr3Y = 13.6, profitCagr3Y = 15.1, roe = 16.5, roce = 18.2, netMargin = 33.45,
            position52W = 65.0, volumeRatio = 1.1, rsi = 54.0,
            deltaFii = 0.5, deltaDii = 0.4, deltaPromoter = 0.0,
            debtToEquity = 1.25, interestCoverage = 12.5, ocfPositive = true,
            actualRevOverEst = 1.01, actualPatOverEst = 1.03,
            preResultEps = 81.0, postResultEps = 85.7,
            valScore = hdfcScores.valuation,
            growthScore = hdfcScores.growth,
            profitScore = hdfcScores.profitability,
            momentumScore = hdfcScores.momentum,
            institutionalScore = hdfcScores.institutional,
            balanceSheetScore = hdfcScores.balanceSheet,
            resultsBeatScore = hdfcScores.resultsBeat,
            overallCompositeScore = hdfcScores.overall
        )

        // Tata Motors (Tatamotors)
        val tataMotorsQuarterly = """
            [
                {"quarter": "Q4FY26", "revenue": 120500.0, "revenueYoY": 24.5, "netProfit": 5400.0, "netProfitYoY": 35.2, "netMargin": 4.48},
                {"quarter": "Q3FY26", "revenue": 110400.0, "revenueYoY": 18.1, "netProfit": 4850.0, "netProfitYoY": 28.0, "netMargin": 4.39},
                {"quarter": "Q2FY26", "revenue": 105100.0, "revenueYoY": 15.0, "netProfit": 4200.0, "netProfitYoY": 22.2, "netMargin": 3.99},
                {"quarter": "Q1FY26", "revenue": 98500.0, "revenueYoY": 11.1, "netProfit": 3800.0, "netProfitYoY": 15.0, "netMargin": 3.85},
                {"quarter": "Q4FY25", "revenue": 96800.0, "revenueYoY": 9.5, "netProfit": 4000.0, "netProfitYoY": 12.5, "netMargin": 4.13},
                {"quarter": "Q3FY25", "revenue": 93500.0, "revenueYoY": 8.0, "netProfit": 3800.0, "netProfitYoY": 10.0, "netMargin": 4.06}
            ]
        """.trimIndent()

        val tataMotorsAnnual = """
            [
                {"year": "FY26", "revenue": 434500.0, "revenueGrowth": 17.2, "netProfit": 18250.0, "netProfitGrowth": 25.4, "netMargin": 4.20},
                {"year": "FY25", "revenue": 371000.0, "revenueGrowth": 11.5, "netProfit": 14500.0, "netProfitGrowth": 14.2, "netMargin": 3.91},
                {"year": "FY24", "revenue": 332800.0, "revenueGrowth": 9.2, "netProfit": 12700.0, "netProfitGrowth": 12.0, "netMargin": 3.82},
                {"year": "FY23", "revenue": 304500.0, "revenueGrowth": 12.0, "netProfit": 11300.0, "netProfitGrowth": 13.5, "netMargin": 3.71}
            ]
        """.trimIndent()

        val tataMotorsShareholding = """
            {
                "categories": [
                    {"category": "Promoter", "current": 46.36, "previous": 46.36, "delta": 0.0},
                    {"category": "FII", "current": 19.2, "previous": 18.5, "delta": 0.7},
                    {"category": "DII", "current": 16.8, "previous": 17.2, "delta": -0.4},
                    {"category": "Public", "current": 17.64, "previous": 17.94, "delta": -0.3}
                ]
            }
        """.trimIndent()

        val tataMotorsParams = ScoringParams(
            revenueGrowthYoY = 24.5,
            profitGrowthYoY = 35.2,
            netMarginImprovedQoQ = true,
            beatEstimateRevenue = true,
            beatEstimateProfit = true,
            fiiHoldingIncreased = true,
            promoterHoldingStableOrUp = true,
            revenueDeclinedYoY = false,
            profitDeclineYoY = 0.0,
            promoterPledgeIncreased = false
        )
        val tataMotorsRating = ScoringEngine.calculateResultRating(tataMotorsParams)
        val tataMotorsScores = ScoringEngine.calculateCompositeScores(
            pe = 16.2, sectorPe = 22.4, pb = 4.1, evEbitda = 9.8,
            revCagr3Y = 12.8, profitCagr3Y = 17.2, roe = 18.5, roce = 15.2, netMargin = 4.20,
            position52W = 91.0, volumeRatio = 1.65, rsi = 65.5,
            deltaFii = 0.7, deltaDii = -0.4, deltaPromoter = 0.0,
            debtToEquity = 0.65, interestCoverage = 6.8, operatingCashFlowPositive = true,
            actualRevOverEst = 1.05, actualPatOverEst = 1.08
        )

        val tataMotors = StockDetail(
            ticker = "TATAMOTORS",
            name = "Tata Motors Ltd.",
            exchange = "NSE",
            sector = "Automobile",
            marketCap = 345200.0,
            mcapTier = "Large Cap",
            ltp = 945.20,
            changePercent = 3.85,
            high52W = 1010.0,
            low52W = 680.0,
            resultDateTime = "2026-05-26 15:45 IST",
            resultRating = tataMotorsRating,
            quarterlyFinancialsJson = tataMotorsQuarterly,
            annualFinancialsJson = tataMotorsAnnual,
            shareholdingJson = tataMotorsShareholding,
            pe = 16.2, sectorPe = 22.4, pb = 4.1, evEbitda = 9.8,
            revCagr3Y = 12.8, profitCagr3Y = 17.2, roe = 18.5, roce = 15.2, netMargin = 4.20,
            position52W = 91.0, volumeRatio = 1.65, rsi = 65.5,
            deltaFii = 0.7, deltaDii = -0.4, deltaPromoter = 0.0,
            debtToEquity = 0.65, interestCoverage = 6.8, ocfPositive = true,
            actualRevOverEst = 1.05, actualPatOverEst = 1.08,
            preResultEps = 48.0, postResultEps = 58.34,
            valScore = tataMotorsScores.valuation,
            growthScore = tataMotorsScores.growth,
            profitScore = tataMotorsScores.profitability,
            momentumScore = tataMotorsScores.momentum,
            institutionalScore = tataMotorsScores.institutional,
            balanceSheetScore = tataMotorsScores.balanceSheet,
            resultsBeatScore = tataMotorsScores.resultsBeat,
            overallCompositeScore = tataMotorsScores.overall
        )

        // ICICI Bank
        val iciciQuarterly = """
            [
                {"quarter": "Q4FY26", "revenue": 32500.0, "revenueYoY": 18.1, "netProfit": 11200.0, "netProfitYoY": 22.3, "netMargin": 34.46},
                {"quarter": "Q3FY26", "revenue": 31200.0, "revenueYoY": 14.5, "netProfit": 10500.0, "netProfitYoY": 18.2, "netMargin": 33.65},
                {"quarter": "Q2FY26", "revenue": 29800.0, "revenueYoY": 12.0, "netProfit": 10100.0, "netProfitYoY": 15.0, "netMargin": 33.89},
                {"quarter": "Q1FY26", "revenue": 28500.0, "revenueYoY": 10.1, "netProfit": 9600.0, "netProfitYoY": 12.5, "netMargin": 33.68},
                {"quarter": "Q4FY25", "revenue": 27500.0, "revenueYoY": 9.2, "netProfit": 9150.0, "netProfitYoY": 11.0, "netMargin": 33.27},
                {"quarter": "Q3FY25", "revenue": 26100.0, "revenueYoY": 8.0, "netProfit": 8800.0, "netProfitYoY": 9.5, "netMargin": 33.72}
            ]
        """.trimIndent()

        val iciciAnnual = """
            [
                {"year": "FY26", "revenue": 122000.0, "revenueGrowth": 13.8, "netProfit": 41400.0, "netProfitGrowth": 16.9, "netMargin": 33.93},
                {"year": "FY25", "revenue": 107200.0, "revenueGrowth": 10.5, "netProfit": 35400.0, "netProfitGrowth": 11.3, "netMargin": 33.02},
                {"year": "FY24", "revenue": 97000.0, "revenueGrowth": 9.5, "netProfit": 31800.0, "netProfitGrowth": 10.1, "netMargin": 32.78},
                {"year": "FY23", "revenue": 88500.0, "revenueGrowth": 11.0, "netProfit": 28900.0, "netProfitGrowth": 12.5, "netMargin": 32.65}
            ]
        """.trimIndent()

        val iciciShareholding = """
            {
                "categories": [
                    {"category": "Promoter", "current": 0.0, "previous": 0.0, "delta": 0.0},
                    {"category": "FII", "current": 44.5, "previous": 44.1, "delta": 0.4},
                    {"category": "DII", "current": 42.1, "previous": 41.5, "delta": 0.6},
                    {"category": "Public", "current": 13.4, "previous": 14.4, "delta": -1.0}
                ]
            }
        """.trimIndent()

        val iciciParams = ScoringParams(
            revenueGrowthYoY = 18.1,
            profitGrowthYoY = 22.3,
            netMarginImprovedQoQ = true,
            beatEstimateRevenue = true,
            beatEstimateProfit = true,
            fiiHoldingIncreased = true,
            promoterHoldingStableOrUp = true,
            revenueDeclinedYoY = false,
            profitDeclineYoY = 0.0,
            promoterPledgeIncreased = false
        )
        val iciciRating = ScoringEngine.calculateResultRating(iciciParams)
        val iciciScores = ScoringEngine.calculateCompositeScores(
            pe = 17.1, sectorPe = 22.0, pb = 3.1, evEbitda = 10.5,
            revCagr3Y = 11.3, profitCagr3Y = 12.7, roe = 17.5, roce = 18.5, netMargin = 33.93,
            position52W = 78.0, volumeRatio = 1.05, rsi = 56.5,
            deltaFii = 0.4, deltaDii = 0.6, deltaPromoter = 0.0,
            debtToEquity = 1.15, interestCoverage = 11.2, operatingCashFlowPositive = true,
            actualRevOverEst = 1.01, actualPatOverEst = 1.02
        )

        val iciciBank = StockDetail(
            ticker = "ICICIBANK",
            name = "ICICI Bank Ltd.",
            exchange = "NSE",
            sector = "Banking",
            marketCap = 785300.0,
            mcapTier = "Large Cap",
            ltp = 1115.50,
            changePercent = -0.15,
            high52W = 1220.0,
            low52W = 920.0,
            resultDateTime = "2026-05-25 14:15 IST",
            resultRating = iciciRating,
            quarterlyFinancialsJson = iciciQuarterly,
            annualFinancialsJson = iciciAnnual,
            shareholdingJson = iciciShareholding,
            pe = 17.1, sectorPe = 22.0, pb = 3.1, evEbitda = 10.5,
            revCagr3Y = 11.3, profitCagr3Y = 12.7, roe = 17.5, roce = 18.5, netMargin = 33.93,
            position52W = 78.0, volumeRatio = 1.05, rsi = 56.5,
            deltaFii = 0.4, deltaDii = 0.6, deltaPromoter = 0.0,
            debtToEquity = 1.15, interestCoverage = 11.2, ocfPositive = true,
            actualRevOverEst = 1.01, actualPatOverEst = 1.02,
            preResultEps = 58.7, postResultEps = 65.23,
            valScore = iciciScores.valuation,
            growthScore = iciciScores.growth,
            profitScore = iciciScores.profitability,
            momentumScore = iciciScores.momentum,
            institutionalScore = iciciScores.institutional,
            balanceSheetScore = iciciScores.balanceSheet,
            resultsBeatScore = iciciScores.resultsBeat,
            overallCompositeScore = iciciScores.overall
        )

        // Infosys
        val infosysQuarterly = """
            [
                {"quarter": "Q4FY26", "revenue": 40150.0, "revenueYoY": 11.1, "netProfit": 6850.0, "netProfitYoY": 15.5, "netMargin": 17.06},
                {"quarter": "Q3FY26", "revenue": 39200.0, "revenueYoY": 8.5, "netProfit": 6450.0, "netProfitYoY": 11.2, "netMargin": 16.45},
                {"quarter": "Q2FY26", "revenue": 38400.0, "revenueYoY": 7.2, "netProfit": 6200.0, "netProfitYoY": 9.5, "netMargin": 16.14},
                {"quarter": "Q1FY26", "revenue": 37900.0, "revenueYoY": 6.0, "netProfit": 6050.0, "netProfitYoY": 8.0, "netMargin": 15.96},
                {"quarter": "Q4FY25", "revenue": 36125.0, "revenueYoY": 5.2, "netProfit": 5930.0, "netProfitYoY": 7.1, "netMargin": 16.41},
                {"quarter": "Q3FY25", "revenue": 35140.0, "revenueYoY": 4.8, "netProfit": 5800.0, "netProfitYoY": 6.5, "netMargin": 16.51}
            ]
        """.trimIndent()

        val infosysAnnual = """
            [
                {"year": "FY26", "revenue": 155650.0, "revenueGrowth": 8.2, "netProfit": 25550.0, "netProfitGrowth": 11.0, "netMargin": 16.41},
                {"year": "FY25", "revenue": 143800.0, "revenueGrowth": 6.5, "netProfit": 23020.0, "netProfitGrowth": 7.5, "netMargin": 16.01},
                {"year": "FY24", "revenue": 135000.0, "revenueGrowth": 5.8, "netProfit": 21400.0, "netProfitGrowth": 6.1, "netMargin": 15.85},
                {"year": "FY23", "revenue": 127600.0, "revenueGrowth": 9.1, "netProfit": 20180.0, "netProfitGrowth": 8.0, "netMargin": 15.82}
            ]
        """.trimIndent()

        val infosysShareholding = """
            {
                "categories": [
                    {"category": "Promoter", "current": 14.85, "previous": 14.85, "delta": 0.0},
                    {"category": "FII", "current": 34.2, "previous": 34.5, "delta": -0.3},
                    {"category": "DII", "current": 36.1, "previous": 35.5, "delta": 0.6},
                    {"category": "Public", "current": 14.85, "previous": 15.15, "delta": -0.3}
                ]
            }
        """.trimIndent()

        val infosysParams = ScoringParams(
            revenueGrowthYoY = 11.1,
            profitGrowthYoY = 15.5,
            netMarginImprovedQoQ = true,
            beatEstimateRevenue = true,
            beatEstimateProfit = true,
            fiiHoldingIncreased = false,
            promoterHoldingStableOrUp = true,
            revenueDeclinedYoY = false,
            profitDeclineYoY = 0.0,
            promoterPledgeIncreased = false
        )
        val infosysRating = ScoringEngine.calculateResultRating(infosysParams)
        val infosysScores = ScoringEngine.calculateCompositeScores(
            pe = 23.5, sectorPe = 32.0, pb = 7.8, evEbitda = 15.2,
            revCagr3Y = 6.8, profitCagr3Y = 8.2, roe = 31.5, roce = 40.5, netMargin = 16.41,
            position52W = 68.0, volumeRatio = 1.0, rsi = 51.5,
            deltaFii = -0.3, deltaDii = 0.6, deltaPromoter = 0.0,
            debtToEquity = 0.04, interestCoverage = 65.0, operatingCashFlowPositive = true,
            actualRevOverEst = 1.01, actualPatOverEst = 1.02
        )

        val infosys = StockDetail(
            ticker = "INFY",
            name = "Infosys Ltd.",
            exchange = "NSE",
            sector = "Technology",
            marketCap = 615400.0,
            mcapTier = "Large Cap",
            ltp = 1485.20,
            changePercent = 0.85,
            high52W = 1750.0,
            low52W = 1310.0,
            resultDateTime = "2026-05-24 16:30 IST",
            resultRating = infosysRating,
            quarterlyFinancialsJson = infosysQuarterly,
            annualFinancialsJson = infosysAnnual,
            shareholdingJson = infosysShareholding,
            pe = 23.5, sectorPe = 32.0, pb = 7.8, evEbitda = 15.2,
            revCagr3Y = 6.8, profitCagr3Y = 8.2, roe = 31.5, roce = 40.5, netMargin = 16.41,
            position52W = 68.0, volumeRatio = 1.0, rsi = 51.5,
            deltaFii = -0.3, deltaDii = 0.6, deltaPromoter = 0.0,
            debtToEquity = 0.04, interestCoverage = 65.0, ocfPositive = true,
            actualRevOverEst = 1.01, actualPatOverEst = 1.02,
            preResultEps = 59.5, postResultEps = 63.2,
            valScore = infosysScores.valuation,
            growthScore = infosysScores.growth,
            profitScore = infosysScores.profitability,
            momentumScore = infosysScores.momentum,
            institutionalScore = infosysScores.institutional,
            balanceSheetScore = infosysScores.balanceSheet,
            resultsBeatScore = infosysScores.resultsBeat,
            overallCompositeScore = infosysScores.overall
        )

        // Larsen & Toubro (LT)
        val ltQuarterly = """
            [
                {"quarter": "Q4FY26", "revenue": 67100.0, "revenueYoY": 21.3, "netProfit": 4350.0, "netProfitYoY": 28.5, "netMargin": 6.48},
                {"quarter": "Q3FY26", "revenue": 59800.0, "revenueYoY": 16.2, "netProfit": 3100.0, "netProfitYoY": 18.0, "netMargin": 5.18},
                {"quarter": "Q2FY26", "revenue": 56400.0, "revenueYoY": 12.0, "netProfit": 2800.0, "netProfitYoY": 14.1, "netMargin": 4.96},
                {"quarter": "Q1FY26", "revenue": 53100.0, "revenueYoY": 9.5, "netProfit": 2400.0, "netProfitYoY": 11.0, "netMargin": 4.51},
                {"quarter": "Q4FY25", "revenue": 55300.0, "revenueYoY": 8.0, "netProfit": 3380.0, "netProfitYoY": 10.5, "netMargin": 6.11},
                {"quarter": "Q3FY25", "revenue": 51500.0, "revenueYoY": 7.2, "netProfit": 2620.0, "netProfitYoY": 8.0, "netMargin": 5.08}
            ]
        """.trimIndent()

        val ltAnnual = """
            [
                {"year": "FY26", "revenue": 236400.0, "revenueGrowth": 14.9, "netProfit": 12650.0, "netProfitGrowth": 17.8, "netMargin": 5.35},
                {"year": "FY25", "revenue": 205800.0, "revenueGrowth": 10.5, "netProfit": 10740.0, "netProfitGrowth": 11.2, "netMargin": 5.21},
                {"year": "FY24", "revenue": 186300.0, "revenueGrowth": 9.0, "netProfit": 9660.0, "netProfitGrowth": 8.5, "netMargin": 5.18},
                {"year": "FY23", "revenue": 170900.0, "revenueGrowth": 11.2, "netProfit": 8900.0, "netProfitGrowth": 10.1, "netMargin": 5.20}
            ]
        """.trimIndent()

        val ltShareholding = """
            {
                "categories": [
                    {"category": "Promoter", "current": 0.0, "previous": 0.0, "delta": 0.0},
                    {"category": "FII", "current": 25.12, "previous": 24.62, "delta": 0.5},
                    {"category": "DII", "current": 38.35, "previous": 38.55, "delta": -0.2},
                    {"category": "Public", "current": 36.53, "previous": 36.83, "delta": -0.3}
                ]
            }
        """.trimIndent()

        val ltParams = ScoringParams(
            revenueGrowthYoY = 21.3,
            profitGrowthYoY = 28.5,
            netMarginImprovedQoQ = true,
            beatEstimateRevenue = true,
            beatEstimateProfit = true,
            fiiHoldingIncreased = true,
            promoterHoldingStableOrUp = true,
            revenueDeclinedYoY = false,
            profitDeclineYoY = 0.0,
            promoterPledgeIncreased = false
        )
        val ltRating = ScoringEngine.calculateResultRating(ltParams)
        val ltScores = ScoringEngine.calculateCompositeScores(
            pe = 31.5, sectorPe = 28.0, pb = 4.8, evEbitda = 16.5,
            revCagr3Y = 11.4, profitCagr3Y = 12.5, roe = 13.8, roce = 15.5, netMargin = 5.35,
            position52W = 81.0, volumeRatio = 1.25, rsi = 62.0,
            deltaFii = 0.5, deltaDii = -0.2, deltaPromoter = 0.0,
            debtToEquity = 0.85, interestCoverage = 4.2, operatingCashFlowPositive = true,
            actualRevOverEst = 1.04, actualPatOverEst = 1.06
        )

        val ltCompany = StockDetail(
            ticker = "LT",
            name = "Larsen & Toubro Ltd.",
            exchange = "NSE",
            sector = "Infrastructure & Eng.",
            marketCap = 485100.0,
            mcapTier = "Large Cap",
            ltp = 3450.20,
            changePercent = 1.95,
            high52W = 3850.0,
            low52W = 2810.0,
            resultDateTime = "2026-05-23 15:30 IST",
            resultRating = ltRating,
            quarterlyFinancialsJson = ltQuarterly,
            annualFinancialsJson = ltAnnual,
            shareholdingJson = ltShareholding,
            pe = 31.5, sectorPe = 28.0, pb = 4.8, evEbitda = 16.5,
            revCagr3Y = 11.4, profitCagr3Y = 12.5, roe = 13.8, roce = 15.5, netMargin = 5.35,
            position52W = 81.0, volumeRatio = 1.25, rsi = 62.0,
            deltaFii = 0.5, deltaDii = -0.2, deltaPromoter = 0.0,
            debtToEquity = 0.85, interestCoverage = 4.2, ocfPositive = true,
            actualRevOverEst = 1.04, actualPatOverEst = 1.06,
            preResultEps = 98.5, postResultEps = 109.52,
            valScore = ltScores.valuation,
            growthScore = ltScores.growth,
            profitScore = ltScores.profitability,
            momentumScore = ltScores.momentum,
            institutionalScore = ltScores.institutional,
            balanceSheetScore = ltScores.balanceSheet,
            resultsBeatScore = ltScores.resultsBeat,
            overallCompositeScore = ltScores.overall
        )

        return listOf(tcs, reliance, hdfcBank, tataMotors, iciciBank, infosys, ltCompany)
    }
}
