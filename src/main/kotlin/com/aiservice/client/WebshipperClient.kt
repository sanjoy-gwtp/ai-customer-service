package com.aiservice.client

import com.aiservice.config.WebshipperConfig
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import okhttp3.OkHttpClient
import okhttp3.Request
import org.springframework.stereotype.Component

data class Shipment(
    val id: String,
    val trackingNumber: String?,
    val carrier: String?,
    val status: String
)

@Component
class WebshipperClient(private val config: WebshipperConfig) {

    private val client = OkHttpClient()
    private val mapper = jacksonObjectMapper()

    fun getShipmentByOrderId(orderId: String): Shipment? {
        val url = "${config.apiUrl}/orders?filter[ext_ref]=$orderId"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${config.apiKey}")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null

                val jsonResponse = mapper.readTree(response.body?.string())
                val data = jsonResponse["data"]

                if (data.isEmpty) {
                    null
                } else {
                    val shipment = data[0]
                    val attributes = shipment["attributes"]

                    Shipment(
                        id = shipment["id"].asText(),
                        trackingNumber = attributes["tracking_number"]?.asText(),
                        carrier = attributes["carrier"]?.asText(),
                        status = attributes["status"]?.asText() ?: "unknown"
                    )
                }
            }
        } catch (e: Exception) {
            println("Error fetching Webshipper shipment: ${e.message}")
            null
        }
    }

    fun getTrackingInfo(trackingNumber: String): String? {
        // Webshipper tracking endpoint
        val url = "${config.apiUrl}/tracking?tracking_number=$trackingNumber"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${config.apiKey}")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null

                val jsonResponse = mapper.readTree(response.body?.string())
                jsonResponse["data"]?.get("attributes")?.get("tracking_link")?.asText()
            }
        } catch (e: Exception) {
            println("Error fetching tracking info: ${e.message}")
            null
        }
    }
}
