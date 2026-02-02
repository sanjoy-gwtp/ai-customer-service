package com.aiservice.service

import com.aiservice.client.GmailClient
import com.aiservice.domain.*
import com.aiservice.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

data class ReviewItem(
    val email: Email,
    val customer: Customer?,
    val response: EmailResponse?,
    val actions: List<EmailAction>,
    val queueItem: ReviewQueueItem
)

@Service
class ReviewService(
    private val emailRepository: EmailRepository,
    private val customerRepository: CustomerRepository,
    private val emailResponseRepository: EmailResponseRepository,
    private val emailActionRepository: EmailActionRepository,
    private val reviewQueueRepository: ReviewQueueRepository,
    private val gmailClient: GmailClient
) {

    fun getReviewQueue(): List<ReviewItem> {
        val queueItems = reviewQueueRepository.findAll()

        return queueItems.mapNotNull { queueItem ->
            val email = emailRepository.findById(queueItem.emailId) ?: return@mapNotNull null
            val customer = email.customerId?.let { customerRepository.findById(it) }
            val response = emailResponseRepository.findLatestByEmailId(queueItem.emailId)
            val actions = emailActionRepository.findByEmailId(queueItem.emailId)

            ReviewItem(
                email = email,
                customer = customer,
                response = response,
                actions = actions,
                queueItem = queueItem
            )
        }
    }

    @Transactional
    fun approveAndSend(emailId: Long, responseId: Long, approvedBy: String) {
        val email = emailRepository.findById(emailId) ?: throw IllegalArgumentException("Email not found")
        val response = emailResponseRepository.findById(responseId) ?: throw IllegalArgumentException("Response not found")

        // Update response as approved
        emailResponseRepository.save(
            response.copy(
                approved = true,
                approvedBy = approvedBy,
                approvedAt = LocalDateTime.now()
            )
        )

        // Send email via Gmail
        gmailClient.sendReply(
            threadId = email.gmailThreadId ?: email.gmailMessageId,
            to = email.fromEmail,
            subject = email.subject ?: "Re: Your inquiry",
            body = response.responseText
        )

        // Update response with sent timestamp
        emailResponseRepository.save(
            response.copy(
                sentAt = LocalDateTime.now()
            )
        )

        // Update email status
        emailRepository.save(
            email.copy(status = EmailStatus.SENT)
        )

        // Remove from review queue
        reviewQueueRepository.deleteByEmailId(emailId)

        println("Email response sent and approved for email ID: $emailId")
    }

    @Transactional
    fun rejectResponse(emailId: Long, responseId: Long) {
        val email = emailRepository.findById(emailId) ?: throw IllegalArgumentException("Email not found")

        emailRepository.save(
            email.copy(status = EmailStatus.REJECTED)
        )

        reviewQueueRepository.deleteByEmailId(emailId)

        println("Email response rejected for email ID: $emailId")
    }

    @Transactional
    fun updateResponse(responseId: Long, newResponseText: String) {
        val response = emailResponseRepository.findById(responseId) ?: throw IllegalArgumentException("Response not found")

        emailResponseRepository.save(
            response.copy(
                responseText = newResponseText,
                updatedAt = LocalDateTime.now()
            )
        )
    }

    @Transactional
    fun approveAction(actionId: Long) {
        val action = emailActionRepository.findByEmailId(actionId).firstOrNull() ?: return

        emailActionRepository.save(
            action.copy(
                status = ActionStatus.APPROVED,
                executedAt = LocalDateTime.now()
            )
        )

        // Here you would execute the actual action (update Shopify, Airtable, etc.)
        // For now, we'll just mark it as executed
    }
}
