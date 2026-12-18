package com.budget.app.ui.phone

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.budget.app.data.Dates
import com.budget.app.data.Money
import com.budget.app.data.remote.SetAsideDto
import com.budget.app.ui.theme.Budget
import com.budget.app.ui.theme.Ph
import com.budget.app.ui.theme.PhIcon

/**
 * Set Aside: money held for something specific. What's left of each, what's been spent from it,
 * Done to release the rest, and setting money aside by hand. Charges come off when they're in the
 * set-aside's category (on Transactions).
 */
@Composable
fun SetAsideScreen(
    ui: PhoneUi,
    onBack: () -> Unit,
    onAdd: (name: String, cents: Long) -> Unit,
    onDone: (id: String) -> Unit,
) {
    val c = Budget.colors
    var adding by remember { mutableStateOf(false) }
    BackHandler { if (adding) adding = false else onBack() }

    Column(Modifier.fillMaxSize().background(c.background).statusBarsPadding()) {
        Row(Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clickable(role = Role.Button) { if (adding) adding = false else onBack() }, contentAlignment = Alignment.Center) {
                PhIcon(Ph.CARET_LEFT, "Back", c.ink)
            }
            Text("Set Aside", color = c.ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ui.message?.let { Note(it, c.accent) }
            val list = ui.setAsides
            when {
                list == null -> Note(if (ui.unsupported) "Set Aside needs Ledger 0.130 or newer on the server." else "Loading…")
                list.isEmpty() && !adding -> Note("Nothing set aside.")
                else -> list.forEach { s -> SetAsideTile(s, onDone) }
            }
            if (adding) {
                var name by remember { mutableStateOf("") }
                var amount by remember { mutableStateOf("") }
                val cents = Money.parse(amount)
                Tile(Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = name, onValueChange = { name = it.take(60) }, singleLine = true, label = { Text("What it's for") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = amount, onValueChange = { amount = it.take(12) }, singleLine = true, label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    ActionButton("Set aside", enabled = name.isNotBlank() && cents != null && cents > 0) {
                        if (cents != null && cents > 0 && name.isNotBlank()) {
                            onAdd(name.trim(), cents)
                            adding = false
                        }
                    }
                }
            } else if (list != null) {
                ActionButton("+ Set money aside", primary = false) { adding = true }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SetAsideTile(s: SetAsideDto, onDone: (String) -> Unit) {
    val c = Budget.colors
    var confirm by remember(s.id) { mutableStateOf(false) }
    Tile(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.name, color = c.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${Money.format(s.leftCents)} left", color = if (s.leftCents < 0) c.danger else c.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        val used = if (s.cents > 0) (s.spentCents.toFloat() / s.cents).coerceIn(0f, 1f) else 0f
        Box(Modifier.fillMaxWidth().height(8.dp).background(c.raised, RoundedCornerShape(99.dp))) {
            Box(Modifier.fillMaxWidth(used).height(8.dp).background(c.accent, RoundedCornerShape(99.dp)))
        }
        Spacer(Modifier.height(6.dp))
        Note("${Money.format(s.cents)} set aside ${Dates.short(s.startedOn) ?: s.startedOn} · ${Money.format(s.spentCents)} spent")
        s.charges.forEach { ch ->
            Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                Text(Dates.short(ch.postedOn) ?: ch.postedOn, color = c.muted, fontSize = 13.sp, modifier = Modifier.width(52.dp))
                Text(ch.merchant, color = c.ink, fontSize = 13.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(Money.format(ch.cents), color = c.ink, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        if (confirm) {
            Note("Release ${Money.format(s.leftCents.coerceAtLeast(0))}? It goes back to being free money.")
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { ActionButton("Release") { onDone(s.id) } }
                Box(Modifier.weight(1f)) { ActionButton("Cancel", primary = false) { confirm = false } }
            }
        } else {
            ActionButton("Done: release ${Money.format(s.leftCents.coerceAtLeast(0))}", primary = false) { confirm = true }
        }
    }
}
