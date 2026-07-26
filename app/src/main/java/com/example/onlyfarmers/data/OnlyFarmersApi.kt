package com.example.onlyfarmers.data

import com.example.onlyfarmers.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.math.roundToInt

data class ApiListing(
    val id: String,
    val produceType: String,
    val quantityKg: Double,
    val pricePerKg: Double,
    val currency: String,
    val active: Boolean,
    val createdAt: String,
)

data class FarmerDashboardPayload(
    val listings: List<ApiListing>,
    val incomingOrdersCount: Int,
)

object OnlyFarmersApi {
    private val baseUrl = BuildConfig.API_BASE_URL.trimEnd('/')

    fun checkSession(session: BackendSession) {
        if (session.role == "farmer") {
            farmerDashboard(session)
        } else {
            consumerListings(session)
        }
    }

    fun consumerListings(session: BackendSession = requireSession()): List<ApiListing> {
        val body = request("GET", "/api/consumer/listings", session)
        return parseListings(JSONObject(body).optJSONArray("listings") ?: JSONArray())
    }

    fun farmerDashboard(session: BackendSession = requireSession()): FarmerDashboardPayload {
        val json = JSONObject(request("GET", "/api/farmer/listings", session))
        val listings = parseListings(json.optJSONArray("listings") ?: JSONArray())
        val ordersCount = json.optJSONArray("incomingOrders")?.length() ?: 0
        return FarmerDashboardPayload(listings = listings, incomingOrdersCount = ordersCount)
    }

    fun createListing(
        produceType: String,
        quantityKg: Double,
        pricePerKg: Double,
        session: BackendSession = requireSession(),
    ): ApiListing {
        val body = JSONObject()
            .put("produceType", produceType)
            .put("quantityKg", quantityKg)
            .put("pricePerKg", pricePerKg)
            .toString()
        return parseListing(JSONObject(request("POST", "/api/farmer/listing", session, body)))
    }

    fun price(produceType: String, session: BackendSession = requireSession()): Int {
        val body = JSONObject().put("produceType", produceType).toString()
        val json = JSONObject(request("POST", "/api/ai/price", session, body))
        return json.optDouble("pricePerKg", 0.0).roundToInt()
    }

    private fun request(method: String, path: String, session: BackendSession, body: String? = null): String {
        val connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 6_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("x-dev-user-id", session.userId)
            setRequestProperty("x-dev-role", session.role)
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }

        try {
            if (body != null) {
                connection.outputStream.use { it.write(body.toByteArray(StandardCharsets.UTF_8)) }
            }
            val status = connection.responseCode
            val text = readText(connection, status)
            if (status !in 200..299) throw ApiException(status, messageFrom(text))
            return text
        } finally {
            connection.disconnect()
        }
    }

    private fun parseListings(array: JSONArray): List<ApiListing> = buildList {
        for (index in 0 until array.length()) add(parseListing(array.getJSONObject(index)))
    }

    private fun parseListing(json: JSONObject): ApiListing = ApiListing(
        id = json.optString("id"),
        produceType = json.optString("produceType", "Produce"),
        quantityKg = json.optDouble("quantityKg", 0.0),
        pricePerKg = json.optDouble("pricePerKg", 0.0),
        currency = json.optString("currency", "KES"),
        active = json.optBoolean("active", true),
        createdAt = json.optString("createdAt"),
    )

    private fun readText(connection: HttpURLConnection, status: Int): String {
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        return stream?.use { input ->
            BufferedReader(InputStreamReader(input)).readText()
        }.orEmpty()
    }

    private fun messageFrom(body: String): String {
        return runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message")
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Backend request failed."
    }

    private fun requireSession(): BackendSession = SessionStore.current
        ?: BackendSession(userId = "android-dev", role = "consumer")
}

class ApiException(val status: Int, override val message: String) : Exception(message)

fun String.backendUserId(): String =
    trim().lowercase().takeIf { it.isNotBlank() }?.let { "android:${urlEncode(it)}" } ?: "android-dev"

private fun urlEncode(value: String): String = URLEncoder.encode(value, "UTF-8")
