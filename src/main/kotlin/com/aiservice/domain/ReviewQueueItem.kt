package com.aiservice.domain

import java.time.LocalDateTime

data class ReviewQueueItem(
    val id: Long? = null,
    val emailId: Long,
    val priority: Int = 0,
    val assignedTo: String?,
    val notes: String?,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
