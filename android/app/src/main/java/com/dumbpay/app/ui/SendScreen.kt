package com.dumbpay.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dumbpay.app.DumbPayApi
import kotlinx.coroutines.launch

// The only amount check is here; the backend takes whatever amount it is sent.
fun validateAmount(amountText: String, balanceCents: Long): String? {
    val amount = amountText.toBigDecimalOrNull() ?: return "Enter an amount."
    if (amount.signum() <= 0) return "Enter an amount above \$0."
    if (amount.movePointRight(2).toLong() > balanceCents) return "That's more than your DumbPay balance."
    return null
}

@Composable
fun SendScreen(onSent: (String) -> Unit) {
    var recipient by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var balanceCents by remember { mutableStateOf(0L) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { balanceCents = runCatching { DumbPayApi.me().balanceCents }.getOrDefault(0L) }

    Column(Modifier.padding(24.dp)) {
        Text("Pay someone", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("${formatMoney(balanceCents)} available", color = Muted)
        Gap(20)
        OutlinedTextField(recipient, { recipient = it }, label = { Text("To (@username)") }, modifier = Modifier.fillMaxWidth())
        Gap(12)
        OutlinedTextField(
            amount,
            { amount = it },
            label = { Text("Amount") },
            prefix = { Text("$") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )
        Gap(12)
        OutlinedTextField(note, { note = it }, label = { Text("What's it for?") }, modifier = Modifier.fillMaxWidth())
        Gap(20)
        Button(
            onClick = {
                error = validateAmount(amount, balanceCents)
                if (error == null) {
                    scope.launch {
                        runCatching { DumbPayApi.sendMoney(recipient.removePrefix("@"), amount, note) }
                            .onSuccess { onSent("Paid $recipient") }
                            .onFailure { error = it.message }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("Pay", fontWeight = FontWeight.Bold) }
        error?.let { Text(it, color = Color(0xFFC4271B), modifier = Modifier.padding(top = 12.dp)) }
    }
}
