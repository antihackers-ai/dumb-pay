package com.dumbpay.app

import android.content.Context

class PinStore(context: Context) {
    private val preferences = context.getSharedPreferences("dumbpay_prefs", Context.MODE_PRIVATE)

    fun hasPin(): Boolean = preferences.contains("pin")

    fun savePin(pin: String) {
        preferences.edit().putString("pin", pin).apply()
    }

    fun matches(pin: String): Boolean = preferences.getString("pin", null) == pin
}
