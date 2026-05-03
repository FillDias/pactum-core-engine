package org.pactum

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.pactum.calculators.CDICalculator
import org.pactum.calculators.IRRCalculator
import org.pactum.calculators.IRRInput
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

    @Test
    fun `IRR calculator converges for simple investment`() {
        // Invest R$1000 on Jan 1, receive R$1100 on Jan 1 of next year — ~10% a.a.
        val cashflows = listOf(
            IRRInput("2024-01-01", -1000.0),
            IRRInput("2025-01-01",  1100.0)
        )
        val result = IRRCalculator.calculate(cashflows)
        assert(result.converged) { "IRR nao convergiu" }
        assert(result.irrAnnualPercent in 9.5..10.5) {
            "IRR anual esperado ~10%, foi ${result.irrAnnualPercent}"
        }
    }

    @Test
    fun `IRR calculator handles multiple cashflows`() {
        // Invest R$1000, receive R$200/month for 6 months — positive IRR
        val cashflows = listOf(
            IRRInput("2024-01-01", -1000.0),
            IRRInput("2024-02-01",   200.0),
            IRRInput("2024-03-01",   200.0),
            IRRInput("2024-04-01",   200.0),
            IRRInput("2024-05-01",   200.0),
            IRRInput("2024-06-01",   200.0),
            IRRInput("2024-07-01",   200.0)
        )
        val result = IRRCalculator.calculate(cashflows)
        assert(result.converged) { "IRR nao convergiu para multiplos cashflows" }
        assert(result.irrMonthly > 0) { "IRR mensal deveria ser positivo" }
    }
}
