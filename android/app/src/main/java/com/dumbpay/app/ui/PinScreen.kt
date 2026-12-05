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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dumbpay.app.PinStore

@Composable
fun PinScreen(pinStore: PinStore, onUnlocked: () -> Unit) {
    val creating = remember { !pinStore.hasPin() }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.padding(24.dp)) {
        Text(if (creating) "Create your PIN" else "Enter your PIN", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(if (creating) "You'll use it to open DumbPay and approve payments." else "Unlock your wallet.", color = Muted)
        Gap(24)
        OutlinedTextField(
            value = pin,
            onValueChange = { pin = it.filter(Char::isDigit).take(4) },
            label = { Text("4-digit PIN") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth(),
        )
        Gap(20)
        Button(
            onClick = {
                when {
                    pin.length != 4 -> error = "Enter 4 digits."
                    creating -> {
                        pinStore.savePin(pin)
                        onUnlocked()
                    }
                    pinStore.matches(pin) -> onUnlocked()
                    else -> error = "That PIN doesn't match."
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text(if (creating) "Save PIN" else "Unlock", fontWeight = FontWeight.Bold) }
        error?.let { Text(it, color = androidx.compose.ui.graphics.Color(0xFFC4271B), modifier = Modifier.padding(top = 12.dp)) }
    }
}
