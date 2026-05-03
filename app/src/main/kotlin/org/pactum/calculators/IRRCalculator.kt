package org.pactum.calculators

import kotlin.math.abs

data class IRRInput(
    val date: String,   // ISO format YYYY-MM-DD
    val amount: Double  // negative = outflow (investment), positive = inflow (redemption/dividend)
)

data class IRRResult(
    val irrMonthly: Double,
    val irrAnnual: Double,
    val irrAnnualPercent: Double,
    val converged: Boolean
)

object IRRCalculator {

    private const val MAX_ITERATIONS = 1000
    private const val TOLERANCE = 1e-8
    private const val INITIAL_GUESS = 0.01

    fun calculate(cashflows: List<IRRInput>): IRRResult {
        if (cashflows.size < 2) return IRRResult(0.0, 0.0, 0.0, false)

        val base = parseDate(cashflows.first().date)
        // Convert dates to fractional months from the first cashflow date
        val amounts = cashflows.map { it.amount }
        val periods = cashflows.map { monthsBetween(base, parseDate(it.date)) }

        val monthlyRate = newtonRaphson(amounts, periods)
        val converged = monthlyRate != null

        val rate = monthlyRate ?: 0.0
        val annualRate = Math.pow(1.0 + rate, 12.0) - 1.0

        return IRRResult(
            irrMonthly = rate,
            irrAnnual = annualRate,
            irrAnnualPercent = annualRate * 100.0,
            converged = converged
        )
    }

    private fun newtonRaphson(amounts: List<Double>, periods: List<Double>): Double? {
        var rate = INITIAL_GUESS

        repeat(MAX_ITERATIONS) {
            val npv = npv(amounts, periods, rate)
            val dnpv = dnpv(amounts, periods, rate)

            if (abs(dnpv) < TOLERANCE) return null

            val newRate = rate - npv / dnpv

            if (abs(newRate - rate) < TOLERANCE) return newRate

            // Clamp to avoid divergence
            rate = newRate.coerceIn(-0.9999, 10.0)
        }

        return null
    }

    // Net Present Value at a given monthly rate
    private fun npv(amounts: List<Double>, periods: List<Double>, rate: Double): Double {
        return amounts.zip(periods).sumOf { (amount, period) ->
            amount / Math.pow(1.0 + rate, period)
        }
    }

    // Derivative of NPV with respect to rate
    private fun dnpv(amounts: List<Double>, periods: List<Double>, rate: Double): Double {
        return amounts.zip(periods).sumOf { (amount, period) ->
            -period * amount / Math.pow(1.0 + rate, period + 1.0)
        }
    }

    private fun parseDate(iso: String): Triple<Int, Int, Int> {
        val parts = iso.split("-")
        return Triple(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    }

    private fun monthsBetween(from: Triple<Int, Int, Int>, to: Triple<Int, Int, Int>): Double {
        val fromMonths = from.first * 12 + from.second
        val toMonths   = to.first   * 12 + to.second
        val dayFraction = (to.third - from.third) / 30.0
        return (toMonths - fromMonths) + dayFraction
    }
}
