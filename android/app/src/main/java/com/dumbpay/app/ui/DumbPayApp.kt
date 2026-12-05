package com.dumbpay.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dumbpay.app.PinStore

enum class Screen { SignIn, Pin, Home, Send, Card }

@Composable
fun DumbPayApp(pinStore: PinStore, linkMessage: String?, onLinkMessageShown: () -> Unit) {
    DumbPayTheme {
        var screen by remember { mutableStateOf(Screen.SignIn) }
        var refreshKey by remember { mutableStateOf(0) }
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(linkMessage) {
            if (linkMessage != null) {
                snackbarHostState.showSnackbar(linkMessage)
                refreshKey += 1
                onLinkMessageShown()
            }
        }

        Scaffold(
            topBar = { SampleBar() },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (screen in listOf(Screen.Home, Screen.Send, Screen.Card)) {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(selected = screen == Screen.Home, onClick = { screen = Screen.Home }, icon = { NavDot(screen == Screen.Home) }, label = { Text("Home") })
                        NavigationBarItem(selected = screen == Screen.Send, onClick = { screen = Screen.Send }, icon = { NavDot(screen == Screen.Send) }, label = { Text("Pay") })
                        NavigationBarItem(selected = screen == Screen.Card, onClick = { screen = Screen.Card }, icon = { NavDot(screen == Screen.Card) }, label = { Text("Card") })
                    }
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize().background(Color.White)) {
                when (screen) {
                    Screen.SignIn -> SignInScreen(onSignedIn = { screen = Screen.Pin })
                    Screen.Pin -> PinScreen(pinStore = pinStore, onUnlocked = { screen = Screen.Home })
                    Screen.Home -> HomeScreen(refreshKey = refreshKey, onPay = { screen = Screen.Send })
                    Screen.Send -> SendScreen(onSent = { message ->
                        refreshKey += 1
                        screen = Screen.Home
                        message
                    })
                    Screen.Card -> CardScreen()
                }
            }
        }
    }
}

@Composable
private fun SampleBar() {
    Column {
        Row(
            Modifier.fillMaxWidth().background(SampleYellow).padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text("SAMPLE  ", color = SampleInk, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
            Text("Antihackers demo app. No real money moves.", color = SampleInk, fontSize = 11.sp)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Brand))
            Spacer(Modifier.size(10.dp))
            Text("dumbpay", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = (-1).sp, color = Ink)
            Spacer(Modifier.weight(1f))
            Text(
                "Sample",
                color = SampleInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(99.dp)).background(SampleYellow).padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun NavDot(selected: Boolean) {
    Box(Modifier.size(8.dp).clip(CircleShape).background(if (selected) Brand else Muted.copy(alpha = 0.4f)))
}

@Composable
fun Initials(name: String, color: Color = Brand, size: Int = 44) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(name.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

fun formatMoney(cents: Long): String = "%s$%,.2f".format(if (cents < 0) "-" else "", kotlin.math.abs(cents) / 100.0)

@Composable
fun Gap(height: Int) = Spacer(Modifier.height(height.dp))
