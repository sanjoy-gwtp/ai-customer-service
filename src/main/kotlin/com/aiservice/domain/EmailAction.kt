package com.aiservice.domain

import java.time.LocalDateTime

enum class ActionType {
    UPDATE_SHOPIFY_ORDER,
    CREATE_AIRTABLE_RECORD,
    UPDATE_AIRTABLE_RECORD,
    CREATE_SHIPMENT,
    UPDATE_CUSTOMER,
    REFUND_ORDER,
    SEND_TRACKING,
    OTHER
}

enum class ActionStatus {
    PENDING, APPROVED, EXECUTED, FAILED, REJECTED
}

data class EmailAction(
    val id: Long? = null,
    val emailId: Long,
    val actionType: ActionType,
    val actionData: String?, // JSON string
    val status: ActionStatus = ActionStatus.PENDING,
    val executedAt: LocalDateTime? = null,
    val errorMessage: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
