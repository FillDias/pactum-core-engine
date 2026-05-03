package org.pactum.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TransactionType { BUY, SELL }

@Serializable
data class Transaction(
    val id: String,
    val securityId: String,
    val type: TransactionType,
    val quantity: Double,
    val price: Double,
    val date: String,
    val brokerId: String? = null
)

@Serializable
data class Position(
    val securityId: String,
    val quantity: Double,
    val averagePrice: Double,
    val currentPrice: Double,
    val marketValue: Double,
    val pnl: Double,
    val pnlPercent: Double
)

@Serializable
data class NAVResult(
    val totalValue: Double,
    val totalCost: Double,
    val pnl: Double,
    val pnlPercent: Double,
    val positions: List<Position>
)

@Serializable
data class TWRPeriod(
    val date: String,
    val value: Double,
    @SerialName("return") val periodReturn: Double
)

@Serializable
data class TWRResult(
    val twr: Double,
    val periods: List<TWRPeriod>
)

@Serializable
data class CDIResult(
    val investedValue: Double,
    val currentValue: Double,
    val cdiRate: Double,
    val percentage: Double,
    val returnValue: Double,
    val returnPercent: Double,
    val monthlyReturn: Double
)

@Serializable
data class IRRCashflow(
    val date: String,
    val amount: Double
)

@Serializable
data class IRRResultModel(
    val irrMonthly: Double,
    val irrAnnual: Double,
    val irrAnnualPercent: Double,
    val converged: Boolean
)
