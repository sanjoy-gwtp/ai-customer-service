package com.aiservice.client

import com.aiservice.config.ShopifyConfig
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import okhttp3.OkHttpClient
import okhttp3.Request
import org.springframework.stereotype.Component

data class ShopifyCustomer(
    val id: String,
    val email: String,
    val firstName: String?,
    val lastName: String?,
    val ordersCount: Int,
    val totalSpent: String
)

data class ShopifyOrder(
    val id: String,
    val orderNumber: String,
    val financialStatus: String,
    val fulfillmentStatus: String?,
    val totalPrice: String
)

@Component
class ShopifyClient(private val config: ShopifyConfig) {

    private val client = OkHttpClient()
    private val mapper = jacksonObjectMapper()

    fun getCustomerByEmail(email: String): ShopifyCustomer? {
        val url = "${config.shopUrl}/admin/api/2024-01/customers/search.json?query=email:$email"

        val request = Request.Builder()
            .url(url)
            .header("X-Shopify-Access-Token", config.accessToken)
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null

                val jsonResponse = mapper.readTree(response.body?.string())
                val customers = jsonResponse["customers"]

                if (customers.isEmpty) {
                    null
                } else {
                    val customer = customers[0]
                    ShopifyCustomer(
                        id = customer["id"].asText(),
                        email = customer["email"].asText(),
                        firstName = customer["first_name"]?.asText(),
                        lastName = customer["last_name"]?.asText(),
                        ordersCount = customer["orders_count"].asInt(),
                        totalSpent = customer["total_spent"].asText()
                    )
                }
            }
        } catch (e: Exception) {
            println("Error fetching Shopify customer: ${e.message}")
            null
        }
    }

    fun getCustomerOrders(customerId: String): List<ShopifyOrder> {
        val url = "${config.shopUrl}/admin/api/2024-01/customers/$customerId/orders.json"

        val request = Request.Builder()
            .url(url)
            .header("X-Shopify-Access-Token", config.accessToken)
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()

                val jsonResponse = mapper.readTree(response.body?.string())
                val orders = jsonResponse["orders"]

                orders.map { order ->
                    ShopifyOrder(
                        id = order["id"].asText(),
                        orderNumber = order["order_number"].asText(),
                        financialStatus = order["financial_status"].asText(),
                        fulfillmentStatus = order["fulfillment_status"]?.asText(),
                        totalPrice = order["total_price"].asText()
                    )
                }
            }
        } catch (e: Exception) {
            println("Error fetching Shopify orders: ${e.message}")
            emptyList()
        }
    }
}
