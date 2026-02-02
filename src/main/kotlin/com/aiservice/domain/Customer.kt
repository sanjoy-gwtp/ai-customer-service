package com.aiservice.domain

import java.time.LocalDateTime

data class Customer(
    val id: Long? = null,
    val email: String,
    val name: String?,
    val shopifyCustomerId: String?,
    val airtableRecordId: String?,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
