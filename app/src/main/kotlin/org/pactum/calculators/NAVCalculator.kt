package org.pactum.calculators

import org.pactum.models.NAVResult
import org.pactum.models.Position
import org.pactum.models.Transaction
import org.pactum.models.TransactionType

object NAVCalculator {

    fun calculate(transactions: List<Transaction>, currentPrices: Map<String, Double>): NAVResult {
        val grouped = transactions.groupBy { it.securityId }

        val positions = grouped.map { (securityId, txs) ->
            var quantity = 0.0
            var totalCost = 0.0

            for (tx in txs.sortedBy { it.date }) {
                when (tx.type) {
                    TransactionType.BUY -> {
                        totalCost += tx.quantity * tx.price
                        quantity += tx.quantity
                    }
                    TransactionType.SELL -> {
                        val avgPrice = if (quantity > 0) totalCost / quantity else 0.0
                        totalCost -= tx.quantity * avgPrice
                        quantity -= tx.quantity
                    }
                }
            }

            val averagePrice = if (quantity > 0) totalCost / quantity else 0.0
            val currentPrice = currentPrices[securityId] ?: averagePrice
            val marketValue = quantity * currentPrice
            val cost = quantity * averagePrice
            val pnl = marketValue - cost
            val pnlPercent = if (cost > 0) (pnl / cost) * 100 else 0.0

            Position(securityId, quantity, averagePrice, currentPrice, marketValue, pnl, pnlPercent)
        }

        val totalValue = positions.sumOf { it.marketValue }
        val totalCost = positions.sumOf { it.quantity * it.averagePrice }
        val pnl = totalValue - totalCost
        val pnlPercent = if (totalCost > 0) (pnl / totalCost) * 100 else 0.0

        return NAVResult(totalValue, totalCost, pnl, pnlPercent, positions)
    }
}
