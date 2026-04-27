package org.pactum

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.pactum.calculators.CDICalculator
import org.pactum.calculators.NAVCalculator
import org.pactum.calculators.TWRCalculator
import org.pactum.calculators.TWRPeriodInput
import org.pactum.models.Transaction
import org.pactum.models.TransactionType

class CalculatorsTest {

    @Test
    fun `CDI calculator returns correct values`() {
        val result = CDICalculator.calculate(10000.0, 11.65, 100.0, 12)
        assert(result.currentValue > result.investedValue)
        assert(result.returnValue > 0)
    }

    @Test
    fun `NAV calculator aggregates positions correctly`() {
        val transactions = listOf(
            Transaction("1", "PETR4", TransactionType.BUY, 100.0, 30.0, "2024-01-01")
        )
        val prices = mapOf("PETR4" to 35.0)
        val result = NAVCalculator.calculate(transactions, prices)
        assertEquals(3500.0, result.totalValue)
        assertEquals(500.0, result.pnl)
    }

    @Test
    fun `TWR calculator eliminates cash flow effect`() {
        val periods = listOf(
            TWRPeriodInput("2024-01", 1000.0, 1100.0, 0.0),
            TWRPeriodInput("2024-02", 1100.0, 1210.0, 0.0)
        )
        val result = TWRCalculator.calculate(periods)
        assertEquals(2, result.periods.size)
        assert(result.twr > 20.0) { "TWR esperado ~21%, foi ${result.twr}" }
    }
}
