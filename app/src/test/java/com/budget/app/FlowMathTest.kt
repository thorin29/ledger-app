package com.budget.app

import com.budget.app.data.FlowMath
import com.budget.app.data.remote.CashFlowResponse
import com.budget.app.data.remote.FlowPeriodDto
import com.budget.app.data.remote.FlowRowDto
import org.junit.Assert.assertEquals
import org.junit.Test

class FlowMathTest {
    // Checking $1,000: rent $300 on the 5th, a card $400 on the 10th, pay $2,000 on the 15th, phone $50 on the 20th.
    private val flow = CashFlowResponse(
        today = "2026-12-01",
        periods = listOf(
            FlowPeriodDto(rows = listOf(
                FlowRowDto(date = "2026-12-05", name = "Rent", cents = -30_000, kind = "bill", balance = 70_000),
                FlowRowDto(date = "2026-12-10", name = "Card", cents = -40_000, kind = "card", balance = 30_000, cardKey = "card:a:2026-12-10"),
            )),
            FlowPeriodDto(rows = listOf(
                FlowRowDto(date = "2026-12-15", name = "Pay", cents = 200_000, kind = "pay", balance = 230_000),
                FlowRowDto(date = "2026-12-20", name = "Phone", cents = -5_000, kind = "bill", balance = 225_000),
            )),
        ),
    )

    @Test fun samePaymentGivesTheSameLowPoint() {
        val e = FlowMath.withPayment(flow, "card:a:2026-12-10", 40_000, "2026-12-10")
        assertEquals("2026-12-15", e.payday)
        assertEquals(30_000L, e.lowBeforePay)
    }

    @Test fun payingMoreLowersIt() {
        assertEquals(-10_000L, FlowMath.withPayment(flow, "card:a:2026-12-10", 80_000, "2026-12-10").lowBeforePay)
    }

    @Test fun payingAfterPaydayMovesItPastThePay() {
        val e = FlowMath.withPayment(flow, "card:a:2026-12-10", 80_000, "2026-12-16")
        assertEquals(70_000L, e.lowBeforePay)
        assertEquals(70_000L, e.lowAll)
    }

    @Test fun noneTakesItOut() {
        assertEquals(70_000L, FlowMath.withPayment(flow, "card:a:2026-12-10", 0, "2026-12-10").lowBeforePay)
    }
}
