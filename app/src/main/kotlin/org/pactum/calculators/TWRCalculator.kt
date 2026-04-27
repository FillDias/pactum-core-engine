package org.pactum.calculators

import org.pactum.models.TWRPeriod
import org.pactum.models.TWRResult

data class TWRPeriodInput(
    val date: String,
    val startValue: Double,
    val endValue: Double,
    val cashFlow: Double
)

object TWRCalculator {

    fun calculate(periods: List<TWRPeriodInput>): TWRResult {
        var cumulativeTWR = 1.0

        val periodResults = periods.map { period ->
            val adjustedStart = period.startValue + period.cashFlow
            val periodReturn = if (adjustedStart > 0) {
                (period.endValue - adjustedStart) / adjustedStart
            } else 0.0

            cumulativeTWR *= (1.0 + periodReturn)

            TWRPeriod(
                date = period.date,
                value = period.endValue,
                periodReturn = periodReturn * 100.0
            )
        }

        return TWRResult(
            twr = (cumulativeTWR - 1.0) * 100.0,
            periods = periodResults
        )
    }
}
