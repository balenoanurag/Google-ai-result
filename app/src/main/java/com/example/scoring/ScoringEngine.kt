package com.example.scoring

import kotlin.math.max
import kotlin.math.min

data class ScoringParams(
    val revenueGrowthYoY: Double, // in % e.g. 18.5
    val profitGrowthYoY: Double,  // in % e.g. 24.2
    val netMarginImprovedQoQ: Boolean,
    val beatEstimateRevenue: Boolean,
    val beatEstimateProfit: Boolean,
    val fiiHoldingIncreased: Boolean,
    val promoterHoldingStableOrUp: Boolean,
    val revenueDeclinedYoY: Boolean,
    val profitDeclineYoY: Double, // as absolute % drop e.g. 12.0 for 12% decline
    val promoterPledgeIncreased: Boolean
)

data class CompositeScores(
    val valuation: Int,         // 0-100
    val growth: Int,            // 0-100
    val profitability: Int,     // 0-100
    val momentum: Int,          // 0-100
    val institutional: Int,     // 0-100
    val balanceSheet: Int,      // 0-100
    val resultsBeat: Int,       // 0-100
    val overall: Int            // 0-100 (weighted average of all 7)
)

enum class TradeSuggestion(val title: String, val ratingRange: ClosedRange<Int>) {
    STRONG_BUY("STRONG BUY", 9..10),
    BUY("BUY", 7..8),
    HOLD("HOLD", 5..6),
    SELL("SELL", 3..4),
    STRONG_SELL("STRONG SELL", 1..2);

    companion object {
        fun fromRating(rating: Int): TradeSuggestion {
            return entries.firstOrNull { rating in it.ratingRange } ?: HOLD
        }
    }
}

object ScoringEngine {

    fun calculateResultRating(params: ScoringParams): Int {
        var rating = 5 // base score is 5

        if (params.revenueGrowthYoY > 15.0) rating += 2
        if (params.profitGrowthYoY > 20.0) rating += 2
        if (params.netMarginImprovedQoQ) rating += 1
        if (params.beatEstimateRevenue) rating += 1
        if (params.beatEstimateProfit) rating += 1
        if (params.fiiHoldingIncreased) rating += 1
        if (params.promoterHoldingStableOrUp) rating += 1

        if (params.revenueDeclinedYoY) rating -= 1
        if (params.profitDeclineYoY > 10.0) rating -= 2
        if (params.promoterPledgeIncreased) rating -= 1

        return rating.coerceIn(1, 10)
    }

    /**
     * Compute composite scores (0-100).
     */
    fun calculateCompositeScores(
        pe: Double,
        sectorPe: Double,
        pb: Double,
        evEbitda: Double,
        revCagr3Y: Double,
        profitCagr3Y: Double,
        roe: Double,
        roce: Double,
        netMargin: Double,
        position52W: Double, // % position within 52 week high-low (0.0 to 100.0)
        volumeRatio: Double, // daily volume / 30D avg volume
        rsi: Double,
        deltaFii: Double,    // change in FII holding % e.g. +1.5
        deltaDii: Double,    // change in DII holding % e.g. +0.8
        deltaPromoter: Double, // change in Promoter %
        debtToEquity: Double,
        interestCoverage: Double,
        operatingCashFlowPositive: Boolean,
        actualRevOverEst: Double, // ratio e.g. 1.05 for 5% beat
        actualPatOverEst: Double  // ratio e.g. 1.10 for 10% beat
    ): CompositeScores {
        
        // 1. Valuation Score
        // Lower stock PE vs Sector PE is positive. Max score when PE is half of sector.
        val peRatio = if (sectorPe > 0) pe / sectorPe else 1.0
        val valPeScore = ((2.0 - peRatio) * 50.0).coerceIn(0.0, 100.0)
        // PB score : smaller the PB, higher the score (let's assume ideal PB is <= 3)
        val valPbScore = (100.0 - pb * 15.0).coerceIn(0.0, 100.0)
        // EV/EBITDA score: lower is better (let's assume ev/ebitda ideal is <= 10)
        val valEvScore = (100.0 - evEbitda * 4.0).coerceIn(0.0, 100.0)
        val valuationScore = ((valPeScore * 0.5) + (valPbScore * 0.25) + (valEvScore * 0.25)).toInt().coerceIn(0, 100)

        // 2. Growth Score
        // Normalize revCagr3Y (e.g., 20% is perfect) and profitCagr3Y (e.g., 25% is perfect)
        val growthRev = (revCagr3Y * 5.0).coerceIn(0.0, 100.0)
        val growthProfit = (profitCagr3Y * 4.0).coerceIn(0.0, 100.0)
        val growthScore = ((growthRev + growthProfit) / 2.0).toInt().coerceIn(0, 100)

        // 3. Profitability Score
        // Weighted average of ROE, ROCE, netMargin
        // Ideal values: ROE > 15%, ROCE > 15%, Net Margin > 15%
        val roeFactor = (roe * 5.0).coerceIn(0.0, 100.0)
        val roceFactor = (roce * 5.0).coerceIn(0.0, 100.0)
        val marginFactor = (netMargin * 4.0).coerceIn(0.0, 100.0)
        val profitabilityScore = (roeFactor * 0.4 + roceFactor * 0.4 + marginFactor * 0.2).toInt().coerceIn(0, 100)

        // 4. Momentum Score
        // 52W position, volume ratio, RSI
        // RSI is ideal around 50-60 (not oversold under 30, not overbought above 75)
        val rsiScore = if (rsi in 45.0..65.0) 90.0 else if (rsi < 30.0 || rsi > 78.0) 40.0 else 70.0
        val volScore = (volumeRatio * 50.0).coerceIn(0.0, 100.0)
        val posScore = (100.0 - (position52W - 50.0).let { if (it < 0) -it else it } * 1.5).coerceIn(0.0, 100.0)
        val momentumScore = (rsiScore * 0.4 + volScore * 0.3 + posScore * 0.3).toInt().coerceIn(0, 100)

        // 5. Institutional Score
        // Delta in FII, DII, Promoter
        val fiiScore = (50.0 + deltaFii * 20.0).coerceIn(0.0, 100.0)
        val diiScore = (50.0 + deltaDii * 20.0).coerceIn(0.0, 100.0)
        val promoterScore = (50.0 + deltaPromoter * 20.0).coerceIn(0.0, 100.0)
        val institutionalScore = (fiiScore * 0.4 + diiScore * 0.4 + promoterScore * 0.2).toInt().coerceIn(0, 100)

        // 6. Balance Sheet Score
        // Low D/E + High coverage + positive OCF
        val deScore = (100.0 - debtToEquity * 50.0).coerceIn(0.0, 100.0)
        val covScore = (interestCoverage * 8.0).coerceIn(0.0, 100.0)
        val ocfScore = if (operatingCashFlowPositive) 100.0 else 20.0
        val balanceSheetScore = (deScore * 0.4 + covScore * 0.3 + ocfScore * 0.3).toInt().coerceIn(0, 100)

        // 7. Results Beat Score
        // (actualRev/estRev + actualPAT/estPAT) / 2
        val revBeatScore = ((actualRevOverEst - 0.9) * 500.0).coerceIn(0.0, 100.0)
        val patBeatScore = ((actualPatOverEst - 0.9) * 500.0).coerceIn(0.0, 100.0)
        val resultsBeatScore = ((revBeatScore + patBeatScore) / 2.0).toInt().coerceIn(0, 100)

        // Composite weighted average:
        // Growth (20%), Profitability (20%), Valuation (15%), Balance Sheet (15%), Institutional (15%), Beat (10%), Momentum (5%)
        val composite = (
            growthScore * 0.20 +
            profitabilityScore * 0.20 +
            valuationScore * 0.15 +
            balanceSheetScore * 0.15 +
            institutionalScore * 0.15 +
            resultsBeatScore * 0.10 +
            momentumScore * 0.05
        ).toInt().coerceIn(0, 100)

        return CompositeScores(
            valuation = valuationScore,
            growth = growthScore,
            profitability = profitabilityScore,
            momentum = momentumScore,
            institutional = institutionalScore,
            balanceSheet = balanceSheetScore,
            resultsBeat = resultsBeatScore,
            overall = composite
        )
    }
}
