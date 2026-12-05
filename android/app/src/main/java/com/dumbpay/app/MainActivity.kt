package com.dumbpay.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import com.dumbpay.app.ui.DumbPayApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val linkMessage = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pinStore = PinStore(this)
        setContent {
            DumbPayApp(pinStore = pinStore, linkMessage = linkMessage.value, onLinkMessageShown = { linkMessage.value = null })
        }
        runDeepLink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        runDeepLink(intent)
    }

    private fun runDeepLink(intent: Intent?) {
        if (!DeepLinkHandler.isSendLink(intent)) return
        lifecycleScope.launch {
            linkMessage.value = runCatching { DeepLinkHandler.handle(intent) }.getOrElse { it.message }
        }
    }
}
