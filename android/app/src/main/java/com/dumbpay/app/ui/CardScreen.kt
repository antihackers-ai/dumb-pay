package com.dumbpay.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dumbpay.app.CardDetails
import com.dumbpay.app.DumbPayApi
import kotlinx.coroutines.launch

@Composable
fun CardScreen() {
    var card by remember { mutableStateOf<CardDetails?>(null) }
    var revealed by remember { mutableStateOf(false) }
    var topUp by remember { mutableStateOf("25.00") }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { card = runCatching { DumbPayApi.card() }.getOrNull() }

    Column(Modifier.padding(24.dp)) {
        Text("DumbPay Card", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Gap(16)
        Box(
            Modifier.fillMaxWidth().aspectRatio(1.586f).clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF16181F), Ink, Color(0xFF1A2436)))).padding(22.dp),
        ) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Text("dumbpay", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Column {
                    val number = card?.number ?: "•••• •••• •••• ••••"
                    Text(if (revealed) number else "•••• •••• •••• " + number.takeLast(4), color = Color.White, fontSize = 20.sp, letterSpacing = 2.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(card?.holder?.uppercase() ?: "", color = Color(0xFFB9C0CC), fontSize = 12.sp)
                        Text(if (revealed) "${card?.expiry}  CVC ${card?.cvc}" else "DEBIT", color = Color(0xFFB9C0CC), fontSize = 12.sp)
                    }
                }
            }
        }
        Gap(16)
        OutlinedButton(onClick = { revealed = !revealed }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text(if (revealed) "Hide details" else "Show card details", color = Ink)
        }
        Gap(24)
        Text("Add money", fontWeight = FontWeight.Bold, color = Ink)
        Gap(8)
        OutlinedTextField(topUp, { topUp = it }, prefix = { Text("$") }, modifier = Modifier.fillMaxWidth())
        Gap(12)
        Button(
            onClick = { scope.launch { message = runCatching { DumbPayApi.addMoney(topUp); "Added \$$topUp" }.getOrElse { it.message } } },
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) { Text("Add from bank") }
        message?.let { Text(it, color = Muted, modifier = Modifier.padding(top = 10.dp)) }
    }
}
