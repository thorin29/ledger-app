package com.budget.app.ui.phone

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.budget.app.data.Dates
import com.budget.app.data.Money
import com.budget.app.data.remote.CashFlowResponse
import com.budget.app.data.remote.FlowCardDto
import com.budget.app.data.remote.FlowPeriodDto
import com.budget.app.data.remote.FlowRowDto
import com.budget.app.ui.theme.Budget
import com.budget.app.ui.theme.Ph
import com.budget.app.ui.theme.PhIcon

/**
 * Cash Flow: checking (after what's set aside), the lowest point before payday, then everything
 * coming out and in, grouped by paycheck. Only the period you're in is open. Card and 0% payments
 * are red; tap one to change it. Built by the server (/api/v1/cash-flow) the same way as the web.
 */
@Composable
fun CashFlowScreen(
    ui: PhoneUi,
    onBack: () -> Unit,
    onSetPayment: (key: String, cents: Long?, on: String?) -> Unit,
) {
    val c = Budget.colors
    var cardKey by remember { mutableStateOf<String?>(null) }
    val flow = ui.cashFlow
    val card = flow?.cards?.firstOrNull { it.key == cardKey }
    BackHandler { if (cardKey != null) cardKey = null else onBack() }

    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding()) {
        Row(Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clickable(role = Role.Button) { if (cardKey != null) cardKey = null else onBack() }, contentAlignment = Alignment.Center) {
                PhIcon(Ph.CARET_LEFT, "Back", c.ink)
            }
            Text(card?.name ?: "Cash Flow", color = c.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ui.message?.let { Note(it, c.accent) }
            when {
                flow == null -> Note(if (ui.unsupported) "Cash Flow needs Ledger 0.130 or newer on the server." else "Loading…")
                card != null -> CardPage(flow, card) { cents, on ->
                    onSetPayment(card.key, cents, on)
                    cardKey = null
                }
                else -> Flow(flow) { cardKey = it }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Flow(flow: CashFlowResponse, onCard: (String) -> Unit) {
    val c = Budget.colors
    val first = flow.periods.firstOrNull()
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Tile(Modifier.weight(1f)) {
            Label("Checking")
            Figure(flow.checkingCents?.let { Money.format(it - flow.setAsideCents) } ?: "—", size = 20)
            if (flow.setAsideCents > 0) Note("after ${Money.whole(flow.setAsideCents)} set aside")
        }
        Tile(Modifier.weight(1f)) {
            Label("Lowest")
            val low = first?.lowCents
            Figure(low?.let { Money.format(it) } ?: "—", color = if (low != null && low < 0) c.danger else c.ink, size = 20)
            first?.let { Note("before ${Dates.short(it.to) ?: "payday"}") }
        }
    }
    var open by remember { mutableStateOf(0) }
    var showAll by remember { mutableStateOf(false) }
    flow.periods.forEachIndexed { i, p ->
        Period(p, title = periodTitle(i, p), open = open == i, showAll = showAll, onToggle = {
            open = if (open == i) -1 else i
            showAll = false
        }, onMore = { showAll = true }, onCard = onCard)
    }
    flow.expected.forEach { e ->
        Row(
            Modifier.fillMaxWidth().border(1.dp, c.line, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(e.name, color = c.muted, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(listOfNotNull(Dates.short(e.date), e.note, "not counted").joinToString(" · "), color = c.muted, fontSize = 12.sp)
            }
            Text("+${Money.whole(e.cents)}", color = c.muted, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun periodTitle(i: Int, p: FlowPeriodDto): String =
    if (i == 0) "Now → ${Dates.short(p.to) ?: p.to}" else "${Dates.short(p.from) ?: p.from} → ${Dates.short(p.to) ?: p.to}"

@Composable
private fun Period(p: FlowPeriodDto, title: String, open: Boolean, showAll: Boolean, onToggle: () -> Unit, onMore: () -> Unit, onCard: (String) -> Unit) {
    val c = Budget.colors
    val outCount = p.rows.count { it.cents < 0 }
    Column(Modifier.fillMaxWidth().background(c.surface, RoundedCornerShape(16.dp)).border(1.dp, c.line, RoundedCornerShape(16.dp))) {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onToggle).padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    (if (p.payCents > 0) "Pay +${Money.whole(p.payCents)} · " else "") + "$outCount out",
                    color = c.muted, fontSize = 12.sp,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${Money.whole(p.lowCents)} low", color = if (p.lowCents < 0) c.danger else c.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("ends ${Money.whole(p.endCents)}", color = c.muted, fontSize = 12.sp)
            }
            Spacer(Modifier.width(6.dp))
            PhIcon(if (open) Ph.CARET_DOWN else Ph.CARET_RIGHT, null, c.muted)
        }
        if (open) {
            val shown = if (showAll) p.rows else p.rows.take(4)
            shown.forEach { r -> FlowRow(r, onCard) }
            if (!showAll && p.rows.size > 4) {
                Text(
                    "+ ${p.rows.size - 4} more", color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onMore).padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun FlowRow(r: FlowRowDto, onCard: (String) -> Unit) {
    val c = Budget.colors
    val card = r.cardKey != null || r.kind == "card" || r.kind == "debt"
    val pay = r.kind == "pay"
    val ink = when {
        card -> c.danger
        r.kind == "held" -> c.muted
        else -> c.ink
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (card) c.dangerSoft else if (pay) c.raised else Color.Transparent)
            .then(if (r.cardKey != null) Modifier.clickable(role = Role.Button) { onCard(r.cardKey) } else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(Dates.short(r.date) ?: r.date, color = c.muted, fontSize = 13.sp, modifier = Modifier.width(52.dp), maxLines = 1)
        Text(
            r.name + if (r.set) " ✓" else "", color = ink, fontSize = 13.sp, fontWeight = if (card || pay) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
        )
        Text(
            if (r.cents > 0) "+${Money.whole(r.cents)}" else Money.whole(-r.cents),
            color = if (pay) okColor() else ink, fontSize = 13.sp, fontWeight = if (card || pay) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.width(72.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End, maxLines = 1,
        )
        Text(
            Money.whole(r.balance), color = if (r.balance < 0) c.danger else c.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.width(72.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End, maxLines = 1,
        )
    }
}

/** One card's payment: amount, day, Full / None / Set, and what it does before payday. */
@Composable
private fun CardPage(flow: CashFlowResponse, card: FlowCardDto, onSave: (cents: Long?, on: String?) -> Unit) {
    val c = Budget.colors
    var amount by remember(card.key) { mutableStateOf(Money.toDecimal(card.cents.coerceAtLeast(0))) }
    var day by remember(card.key) { mutableStateOf(card.on) }
    val cents = Money.parse(amount)
    val dayOk = Dates.isValidDay(day)

    Note(card.info)
    OutlinedTextField(
        value = amount, onValueChange = { amount = it.take(12) }, singleLine = true, label = { Text("Pay") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = day, onValueChange = { day = it.take(10) }, singleLine = true, label = { Text("On (YYYY-MM-DD)") },
        isError = !dayOk, modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { ActionButton(if (card.kind == "debt") "Planned" else "Full", primary = false) { amount = Money.toDecimal(card.fullCents.coerceAtLeast(0)) } }
        card.payoffCents?.let { p -> Box(Modifier.weight(1f)) { ActionButton("Payoff", primary = false) { amount = Money.toDecimal(p.coerceAtLeast(0)) } } }
        Box(Modifier.weight(1f)) { ActionButton("None", primary = false) { amount = "0" } }
    }
    ActionButton("Set", enabled = cents != null && dayOk) { if (cents != null && dayOk) onSave(card.paidCents + cents, day) }
    card.saved?.let { s ->
        Note("Set at ${Money.format((s.cents - card.paidCents).coerceAtLeast(0))} on ${Dates.short(s.on) ?: s.on}")
        ActionButton("Clear", primary = false) { onSave(null, null) }
    }

    // What it does: the list again with this payment changed.
    if (cents != null && dayOk) {
        val effect = remember(flow, card.key, cents, day) { com.budget.app.data.FlowMath.withPayment(flow, card.key, cents, day) }
        Column(Modifier.fillMaxWidth().background(c.raised, RoundedCornerShape(14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            EffectLine("Lowest before ${effect.payday?.let { Dates.short(it) } ?: "payday"}", effect.lowBeforePay)
            EffectLine("Lowest in the next 6 weeks", effect.lowAll)
        }
    }
    Note("Saved here and on the web; the Tracker uses it.")
}

@Composable
private fun EffectLine(label: String, cents: Long?) {
    val c = Budget.colors
    Row(Modifier.fillMaxWidth()) {
        Text(label, color = c.ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(cents?.let { Money.format(it) } ?: "—", color = if (cents != null && cents < 0) c.danger else c.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
