package com.dumbpay.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dumbpay.app.Account
import com.dumbpay.app.DumbPayApi
import com.dumbpay.app.Payment

@Composable
fun HomeScreen(refreshKey: Int, onPay: () -> Unit) {
    var account by remember { mutableStateOf<Account?>(null) }
    var payments by remember { mutableStateOf<List<Payment>>(emptyList()) }

    LaunchedEffect(refreshKey) {
        account = runCatching { DumbPayApi.me() }.getOrNull()
        payments = runCatching { DumbPayApi.feed() }.getOrDefault(emptyList())
    }

    LazyColumn(Modifier.padding(horizontal = 20.dp)) {
        item {
            Text("DumbPay balance", color = Muted, fontSize = 13.sp)
            Text(account?.let { formatMoney(it.balanceCents) } ?: "—", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = Ink, letterSpacing = (-2).sp)
            Gap(16)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onPay, colors = ButtonDefaults.buttonColors(containerColor = Ink), modifier = Modifier.weight(1f).height(48.dp)) { Text("Pay") }
                OutlinedButton(onClick = onPay, modifier = Modifier.weight(1f).height(48.dp)) { Text("Request", color = Ink) }
            }
            Gap(28)
            Text("Your activity", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Gap(8)
        }
        items(payments, key = { it.id }) { payment ->
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Initials(payment.sender.name)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("${payment.sender.name} paid ${payment.recipient.name}", fontWeight = FontWeight.SemiBold, color = Ink)
                    Text(payment.note, color = Muted, fontSize = 14.sp)
                }
                payment.amountCents?.let { cents ->
                    Text(
                        (if (payment.direction == "in") "+ " else "− ") + formatMoney(cents),
                        color = if (payment.direction == "in") Positive else Ink,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            HorizontalDivider(color = Surface)
        }
    }
}
