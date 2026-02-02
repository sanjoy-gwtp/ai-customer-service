package com.aiservice.domain

import java.time.LocalDateTime

enum class EmailStatus {
    NEW, PROCESSING, PENDING_REVIEW, APPROVED, SENT, REJECTED, ERROR
}

data class Email(
    val id: Long? = null,
    val gmailMessageId: String,
    val gmailThreadId: String?,
    val customerId: Long?,
    val fromEmail: String,
    val fromName: String?,
    val subject: String?,
    val bodyText: String?,
    val bodyHtml: String?,
    val receivedAt: LocalDateTime,
    val processedAt: LocalDateTime? = null,
    val status: EmailStatus = EmailStatus.NEW,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
