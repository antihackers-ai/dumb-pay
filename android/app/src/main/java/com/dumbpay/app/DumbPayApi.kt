package com.dumbpay.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.CookieHandler
import java.net.CookieManager
import java.net.HttpURLConnection
import java.net.URL

data class Person(val handle: String, val name: String)
data class Account(val handle: String, val name: String, val balanceCents: Long)
data class Payment(val id: String, val sender: Person, val recipient: Person, val amountCents: Long?, val direction: String?, val note: String)
data class CardDetails(val holder: String, val number: String, val expiry: String, val cvc: String)

class ApiException(message: String) : Exception(message)

object DumbPayApi {
    const val BASE_URL = "http://10.0.2.2:8082"

    init {
        CookieHandler.setDefault(CookieManager())
    }

    suspend fun signIn(handle: String, password: String): Account =
        account(request("POST", "/api/session", JSONObject().put("handle", handle).put("password", password)) as JSONObject)

    suspend fun me(): Account = account(request("GET", "/api/me") as JSONObject)

    suspend fun feed(): List<Payment> {
        val items = request("GET", "/api/feed?scope=mine") as JSONArray
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            Payment(
                id = item.getString("id"),
                sender = person(item.getJSONObject("sender")),
                recipient = person(item.getJSONObject("recipient")),
                amountCents = if (item.isNull("amountCents")) null else item.getLong("amountCents"),
                direction = item.optString("direction").ifEmpty { null },
                note = item.getString("note"),
            )
        }
    }

    suspend fun sendMoney(recipientHandle: String, amount: String, note: String) {
        request("POST", "/api/transfers", JSONObject().put("to", recipientHandle).put("amount", amount).put("note", note).put("visibility", "friends"))
    }

    suspend fun card(): CardDetails {
        val card = request("GET", "/api/card") as JSONObject
        return CardDetails(card.getString("holder"), card.getString("number"), card.getString("expiry"), card.getString("cvc"))
    }

    suspend fun addMoney(amount: String) {
        request(
            "POST",
            "/api/topups",
            JSONObject().put("amount", amount),
            mapOf("X-DumbPayments-Key" to PaymentsConfig.DUMBPAYMENTS_SECRET_KEY),
        )
    }

    private fun account(json: JSONObject) = Account(json.getString("handle"), json.getString("name"), json.getLong("balanceCents"))

    private fun person(json: JSONObject) = Person(json.getString("handle"), json.getString("name"))

    private suspend fun request(method: String, path: String, body: JSONObject? = null, headers: Map<String, String> = emptyMap()): Any =
        withContext(Dispatchers.IO) {
            val connection = URL(BASE_URL + path).openConnection() as HttpURLConnection
            connection.requestMethod = method
            connection.setRequestProperty("Accept", "application/json")
            headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val message = runCatching { JSONObject(text).optString("message") }.getOrNull()
                throw ApiException(message?.ifEmpty { null } ?: "Something went wrong. Try again.")
            }
            when {
                text.isBlank() -> JSONObject()
                text.trimStart().startsWith("[") -> JSONArray(text)
                else -> JSONObject(text)
            }
        }
}
