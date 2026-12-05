package com.dumbpay.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dumbpay.app.DumbPayApi
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(onSignedIn: () -> Unit) {
    var handle by remember { mutableStateOf("maya-chen") }
    var password by remember { mutableStateOf("dumbpay") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(Modifier.padding(24.dp)) {
        Text("Welcome back", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("Sign in to your DumbPay wallet.", color = Muted)
        Gap(24)
        OutlinedTextField(handle, { handle = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        Gap(12)
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Gap(20)
        Button(
            onClick = {
                scope.launch {
                    runCatching { DumbPayApi.signIn(handle, password) }
                        .onSuccess { onSignedIn() }
                        .onFailure { error = it.message }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("Sign in", fontWeight = FontWeight.Bold) }
        error?.let { Text(it, color = androidx.compose.ui.graphics.Color(0xFFC4271B), modifier = Modifier.padding(top = 12.dp)) }
    }
}
