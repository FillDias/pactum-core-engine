package org.pactum.routes

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.pactum.calculators.CDICalculator
import org.pactum.calculators.IRRCalculator
import org.pactum.calculators.IRRInput
import org.pactum.calculators.NAVCalculator
import org.pactum.calculators.TWRCalculator
import org.pactum.calculators.TWRPeriodInput
import org.pactum.models.IRRResultModel
import org.pactum.models.Transaction

@Serializable
data class NavRequest(
    val transactions: List<Transaction>,
    val currentPrices: Map<String, Double>
)

@Serializable
data class CdiRequest(
    val investedValue: Double,
    val cdiAnnualRate: Double,
    val percentageOfCDI: Double,
    val months: Int
)

@Serializable
data class TwrPeriodRequest(
    val date: String,
    val startValue: Double,
    val endValue: Double,
    val cashFlow: Double
)

@Serializable
data class TwrRequest(
    val periods: List<TwrPeriodRequest>
)

@Serializable
data class IrrCashflowRequest(val date: String, val amount: Double)

@Serializable
data class IrrRequest(val cashflows: List<IrrCashflowRequest>)

@Serializable
data class HealthResponse(val status: String, val service: String)

fun Application.configureRoutes() {
    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", service = "pactum-core-engine"))
        }

        post("/calculate/nav") {
            val request = call.receive<NavRequest>()
            val result = NAVCalculator.calculate(request.transactions, request.currentPrices)
            call.respond(result)
        }

        post("/calculate/cdi") {
            val request = call.receive<CdiRequest>()
            val result = CDICalculator.calculate(
                request.investedValue,
                request.cdiAnnualRate,
                request.percentageOfCDI,
                request.months
            )
            call.respond(result)
        }

        post("/calculate/twr") {
            val request = call.receive<TwrRequest>()
            val periods = request.periods.map {
                TWRPeriodInput(it.date, it.startValue, it.endValue, it.cashFlow)
            }
            val result = TWRCalculator.calculate(periods)
            call.respond(result)
        }

        post("/calculate/irr") {
            val request = call.receive<IrrRequest>()
            val cashflows = request.cashflows.map { IRRInput(it.date, it.amount) }
            val result = IRRCalculator.calculate(cashflows)
            call.respond(
                IRRResultModel(
                    irrMonthly = result.irrMonthly,
                    irrAnnual = result.irrAnnual,
                    irrAnnualPercent = result.irrAnnualPercent,
                    converged = result.converged
                )
            )
        }
    }
}
