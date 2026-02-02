package com.aiservice.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "api.gmail")
data class GmailConfig(
    var credentialsPath: String = "",
    var tokenPath: String = ""
)

@Configuration
@ConfigurationProperties(prefix = "api.shopify")
data class ShopifyConfig(
    var shopUrl: String = "",
    var apiKey: String = "",
    var apiSecret: String = "",
    var accessToken: String = ""
)

@Configuration
@ConfigurationProperties(prefix = "api.airtable")
data class AirtableConfig(
    var apiKey: String = "",
    var baseId: String = ""
)

@Configuration
@ConfigurationProperties(prefix = "api.webshipper")
data class WebshipperConfig(
    var apiUrl: String = "",
    var apiKey: String = ""
)

@Configuration
@ConfigurationProperties(prefix = "api.openai")
data class OpenAiConfig(
    var apiKey: String = "",
    var model: String = "gpt-4-turbo-preview"
)
