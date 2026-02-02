package com.aiservice.client

import com.aiservice.config.AirtableConfig
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.springframework.stereotype.Component

@Component
class AirtableClient(private val config: AirtableConfig) {

    private val client = OkHttpClient()
    private val mapper = jacksonObjectMapper()
    private val jsonMediaType = "application/json".toMediaType()

    fun createRecord(tableName: String, fields: Map<String, Any>): String? {
        val url = "https://api.airtable.com/v0/${config.baseId}/$tableName"

        val requestBody = mapper.writeValueAsString(mapOf("fields" to fields))

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${config.apiKey}")
            .header("Content-Type", "application/json")
            .post(requestBody.toRequestBody(jsonMediaType))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    println("Airtable error: ${response.body?.string()}")
                    return null
                }

                val jsonResponse = mapper.readTree(response.body?.string())
                jsonResponse["id"].asText()
            }
        } catch (e: Exception) {
            println("Error creating Airtable record: ${e.message}")
            null
        }
    }

    fun updateRecord(tableName: String, recordId: String, fields: Map<String, Any>): Boolean {
        val url = "https://api.airtable.com/v0/${config.baseId}/$tableName/$recordId"

        val requestBody = mapper.writeValueAsString(mapOf("fields" to fields))

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${config.apiKey}")
            .header("Content-Type", "application/json")
            .patch(requestBody.toRequestBody(jsonMediaType))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            println("Error updating Airtable record: ${e.message}")
            false
        }
    }

    fun getRecordByEmail(tableName: String, email: String): Map<String, Any>? {
        val filterFormula = "SEARCH(LOWER('$email'), LOWER({Email}))"
        val url = "https://api.airtable.com/v0/${config.baseId}/$tableName?filterByFormula=$filterFormula"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer ${config.apiKey}")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null

                val jsonResponse = mapper.readTree(response.body?.string())
                val records = jsonResponse["records"]

                if (records.isEmpty) {
                    null
                } else {
                    val record = records[0]
                    val fields = mutableMapOf<String, Any>()
                    fields["id"] = record["id"].asText()
                    record["fields"].fields().forEach { (key, value) ->
                        fields[key] = value.asText()
                    }
                    fields
                }
            }
        } catch (e: Exception) {
            println("Error fetching Airtable record: ${e.message}")
            null
        }
    }
}
