package com.budget.app.data

import com.budget.app.data.remote.CashFlowResponse
import com.budget.app.data.remote.FlowRowDto

/** Cash Flow's list worked out again with one card's payment changed, for the card's page. */
object FlowMath {
    data class Effect(val payday: String?, val lowBeforePay: Long?, val lowAll: Long?)

    /** [cents] paid from checking on [day] for the payment [key] in place of what the list has. */
    fun withPayment(flow: CashFlowResponse, key: String, cents: Long, day: String): Effect {
        val rows = flow.periods.flatMap { it.rows }
        if (rows.isEmpty()) return Effect(null, null, null)
        val start = rows.first().balance - rows.first().cents
        val others = rows.filter { it.cardKey != key }
        val withNew = if (cents > 0) others + FlowRowDto(date = day, name = "", cents = -cents, kind = "card", cardKey = key) else others
        // Sorted by day; the changed payment goes after anything else that day.
        val sorted = withNew.withIndex().sortedWith(compareBy<IndexedValue<FlowRowDto>>({ it.value.date }, { it.index })).map { it.value }
        var bal = start
        val balances = sorted.map { r -> bal += r.cents; r to bal }
        val payday = sorted.firstOrNull { it.kind == "pay" && it.date > flow.today }?.date
        val before = if (payday == null) balances else balances.filter { it.first.date < payday }
        return Effect(payday, before.minOfOrNull { it.second }, balances.minOfOrNull { it.second })
    }
}
