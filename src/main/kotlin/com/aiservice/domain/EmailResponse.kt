package com.aiservice.domain

import java.math.BigDecimal
import java.time.LocalDateTime

data class EmailResponse(
    val id: Long? = null,
    val emailId: Long,
    val responseText: String,
    val aiModel: String?,
    val confidenceScore: BigDecimal?,
    val promptUsed: String?,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val approved: Boolean = false,
    val approvedBy: String?,
    val approvedAt: LocalDateTime?,
    val sentAt: LocalDateTime?
)
