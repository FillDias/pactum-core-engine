package org.pactum.calculators

import org.pactum.models.CDIResult
import kotlin.math.pow

object CDICalculator {

    fun calculate(
        investedValue: Double,
        cdiAnnualRate: Double,
        percentageOfCDI: Double,
        months: Int
    ): CDIResult {
        val effectiveAnnualRate = (cdiAnnualRate / 100.0) * (percentageOfCDI / 100.0)
        val monthlyRate = (1.0 + effectiveAnnualRate).pow(1.0 / 12.0) - 1.0
        val currentValue = investedValue * (1.0 + monthlyRate).pow(months.toDouble())
        val returnValue = currentValue - investedValue
        val returnPercent = (returnValue / investedValue) * 100.0
        val monthlyReturn = investedValue * monthlyRate

        return CDIResult(
            investedValue = investedValue,
            currentValue = currentValue,
            cdiRate = cdiAnnualRate,
            percentage = percentageOfCDI,
            returnValue = returnValue,
            returnPercent = returnPercent,
            monthlyReturn = monthlyReturn
        )
    }
}
