package com.aiservice.repository

import com.aiservice.domain.Email
import com.aiservice.domain.EmailStatus
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class EmailRepository(private val jdbcClient: JdbcClient) {

    fun findById(id: Long): Email? {
        return jdbcClient.sql("""
            SELECT * FROM emails WHERE id = :id
        """)
            .param("id", id)
            .query { rs, _ -> mapRow(rs) }
            .optional()
            .orElse(null)
    }

    fun findByGmailMessageId(gmailMessageId: String): Email? {
        return jdbcClient.sql("""
            SELECT * FROM emails WHERE gmail_message_id = :gmailMessageId
        """)
            .param("gmailMessageId", gmailMessageId)
            .query { rs, _ -> mapRow(rs) }
            .optional()
            .orElse(null)
    }

    fun findByStatus(status: EmailStatus, limit: Int = 10): List<Email> {
        return jdbcClient.sql("""
            SELECT * FROM emails
            WHERE status = :status
            ORDER BY received_at ASC
            LIMIT :limit
        """)
            .param("status", status.name)
            .param("limit", limit)
            .query { rs, _ -> mapRow(rs) }
            .list()
    }

    fun save(email: Email): Email {
        return if (email.id == null) {
            insert(email)
        } else {
            update(email)
            email
        }
    }

    private fun insert(email: Email): Email {
        val keyHolder = GeneratedKeyHolder()

        jdbcClient.sql("""
            INSERT INTO emails (
                gmail_message_id, gmail_thread_id, customer_id, from_email, from_name,
                subject, body_text, body_html, received_at, processed_at, status
            ) VALUES (
                :gmailMessageId, :gmailThreadId, :customerId, :fromEmail, :fromName,
                :subject, :bodyText, :bodyHtml, :receivedAt, :processedAt, :status
            )
        """)
            .param("gmailMessageId", email.gmailMessageId)
            .param("gmailThreadId", email.gmailThreadId)
            .param("customerId", email.customerId)
            .param("fromEmail", email.fromEmail)
            .param("fromName", email.fromName)
            .param("subject", email.subject)
            .param("bodyText", email.bodyText)
            .param("bodyHtml", email.bodyHtml)
            .param("receivedAt", email.receivedAt)
            .param("processedAt", email.processedAt)
            .param("status", email.status.name)
            .update(keyHolder)

        val id = keyHolder.keys?.get("id") as Long
        return email.copy(id = id)
    }

    private fun update(email: Email) {
        jdbcClient.sql("""
            UPDATE emails
            SET gmail_thread_id = :gmailThreadId,
                customer_id = :customerId,
                from_email = :fromEmail,
                from_name = :fromName,
                subject = :subject,
                body_text = :bodyText,
                body_html = :bodyHtml,
                received_at = :receivedAt,
                processed_at = :processedAt,
                status = :status,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = :id
        """)
            .param("id", email.id)
            .param("gmailThreadId", email.gmailThreadId)
            .param("customerId", email.customerId)
            .param("fromEmail", email.fromEmail)
            .param("fromName", email.fromName)
            .param("subject", email.subject)
            .param("bodyText", email.bodyText)
            .param("bodyHtml", email.bodyHtml)
            .param("receivedAt", email.receivedAt)
            .param("processedAt", email.processedAt)
            .param("status", email.status.name)
            .update()
    }

    private fun mapRow(rs: ResultSet): Email {
        return Email(
            id = rs.getLong("id"),
            gmailMessageId = rs.getString("gmail_message_id"),
            gmailThreadId = rs.getString("gmail_thread_id"),
            customerId = rs.getLong("customer_id").takeIf { !rs.wasNull() },
            fromEmail = rs.getString("from_email"),
            fromName = rs.getString("from_name"),
            subject = rs.getString("subject"),
            bodyText = rs.getString("body_text"),
            bodyHtml = rs.getString("body_html"),
            receivedAt = rs.getTimestamp("received_at").toLocalDateTime(),
            processedAt = rs.getTimestamp("processed_at")?.toLocalDateTime(),
            status = EmailStatus.valueOf(rs.getString("status")),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime()
        )
    }
}
