package com.aiservice.service

import com.aiservice.client.*
import com.aiservice.domain.*
import com.aiservice.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class EmailProcessingService(
    private val gmailClient: GmailClient,
    private val openAiClient: OpenAiClient,
    private val shopifyClient: ShopifyClient,
    private val airtableClient: AirtableClient,
    private val webshipperClient: WebshipperClient,
    private val emailRepository: EmailRepository,
    private val customerRepository: CustomerRepository,
    private val emailResponseRepository: EmailResponseRepository,
    private val emailActionRepository: EmailActionRepository,
    private val reviewQueueRepository: ReviewQueueRepository
) {

    @Transactional
    fun processNewEmails() {
        println("Checking for new emails...")

        val gmailMessages = gmailClient.listUnreadMessages(10)
        println("Found ${gmailMessages.size} unread emails")

        gmailMessages.forEach { gmailMessage ->
            try {
                // Check if email already exists
                val existingEmail = emailRepository.findByGmailMessageId(gmailMessage.id)
                if (existingEmail != null) {
                    println("Email ${gmailMessage.id} already processed")
                    return@forEach
                }

                // Extract sender email
                val fromEmail = extractEmail(gmailMessage.from)

                // Find or create customer
                val customer = findOrCreateCustomer(fromEmail, gmailMessage.from)

                // Save email
                val email = emailRepository.save(
                    Email(
                        gmailMessageId = gmailMessage.id,
                        gmailThreadId = gmailMessage.threadId,
                        customerId = customer.id,
                        fromEmail = fromEmail,
                        fromName = extractName(gmailMessage.from),
                        subject = gmailMessage.subject,
                        bodyText = gmailMessage.body,
                        bodyHtml = null,
                        receivedAt = gmailMessage.receivedDate.toInstant()
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDateTime(),
                        status = EmailStatus.PROCESSING
                    )
                )

                println("Processing email ID: ${email.id} from $fromEmail")

                // Generate AI response
                processEmailWithAI(email, customer)

                // Mark as read in Gmail
                gmailClient.markAsRead(gmailMessage.id)

            } catch (e: Exception) {
                println("Error processing email ${gmailMessage.id}: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    @Transactional
    fun processEmailWithAI(email: Email, customer: Customer) {
        // Gather customer history
        val customerHistory = buildCustomerHistory(customer)

        // Analyze email with AI
        val analysis = openAiClient.analyzeEmailAndGenerateResponse(
            emailSubject = email.subject,
            emailBody = email.bodyText ?: "",
            customerHistory = customerHistory
        )

        // Save AI response
        val emailResponse = emailResponseRepository.save(
            EmailResponse(
                emailId = email.id!!,
                responseText = analysis.suggestedResponse,
                aiModel = "gpt-4-turbo-preview",
                confidenceScore = null,
                promptUsed = null,
                approved = false,
                approvedBy = null,
                approvedAt = null,
                sentAt = null
            )
        )

        // Create suggested actions
        analysis.suggestedActions.forEach { action ->
            val actionType = parseActionType(action)
            emailActionRepository.save(
                EmailAction(
                    emailId = email.id,
                    actionType = actionType,
                    actionData = null,
                    status = ActionStatus.PENDING
                )
            )
        }

        // Add to review queue
        reviewQueueRepository.save(
            ReviewQueueItem(
                emailId = email.id,
                priority = analysis.priority,
                assignedTo = null,
                notes = "Category: ${analysis.category}"
            )
        )

        // Update email status
        emailRepository.save(
            email.copy(
                status = EmailStatus.PENDING_REVIEW,
                processedAt = LocalDateTime.now()
            )
        )

        println("Email ${email.id} processed and added to review queue")
    }

    private fun findOrCreateCustomer(email: String, fullName: String): Customer {
        // Check database first
        var customer = customerRepository.findByEmail(email)
        if (customer != null) return customer

        // Try to find in Shopify
        val shopifyCustomer = shopifyClient.getCustomerByEmail(email)

        customer = Customer(
            email = email,
            name = shopifyCustomer?.let { "${it.firstName ?: ""} ${it.lastName ?: ""}".trim() }
                ?: extractName(fullName),
            shopifyCustomerId = shopifyCustomer?.id,
            airtableRecordId = null
        )

        return customerRepository.save(customer)
    }

    private fun buildCustomerHistory(customer: Customer): String {
        val history = StringBuilder()

        history.append("Customer: ${customer.name ?: customer.email}\n")

        // Get Shopify order history
        customer.shopifyCustomerId?.let { shopifyId ->
            val orders = shopifyClient.getCustomerOrders(shopifyId)
            if (orders.isNotEmpty()) {
                history.append("Recent Orders:\n")
                orders.take(5).forEach { order ->
                    history.append("- Order #${order.orderNumber}: ${order.totalPrice} (${order.financialStatus})\n")
                }
            }
        }

        return history.toString()
    }

    private fun extractEmail(from: String): String {
        val emailRegex = "<(.+?)>".toRegex()
        val match = emailRegex.find(from)
        return match?.groupValues?.get(1) ?: from.trim()
    }

    private fun extractName(from: String): String? {
        val nameRegex = "^(.+?)<".toRegex()
        val match = nameRegex.find(from)
        return match?.groupValues?.get(1)?.trim()?.removeSurrounding("\"")
    }

    private fun parseActionType(action: String): ActionType {
        return when {
            action.contains("refund", ignoreCase = true) -> ActionType.REFUND_ORDER
            action.contains("tracking", ignoreCase = true) -> ActionType.SEND_TRACKING
            action.contains("shipment", ignoreCase = true) -> ActionType.CREATE_SHIPMENT
            action.contains("update order", ignoreCase = true) -> ActionType.UPDATE_SHOPIFY_ORDER
            action.contains("airtable", ignoreCase = true) -> ActionType.UPDATE_AIRTABLE_RECORD
            else -> ActionType.OTHER
        }
    }
}
