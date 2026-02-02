package com.aiservice.repository

import com.aiservice.domain.EmailResponse
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class EmailResponseRepository(private val jdbcClient: JdbcClient) {

    fun findById(id: Long): EmailResponse? {
        return jdbcClient.sql("""
            SELECT * FROM email_responses WHERE id = :id
        """)
            .param("id", id)
            .query { rs, _ -> mapRow(rs) }
            .optional()
            .orElse(null)
    }

    fun findByEmailId(emailId: Long): List<EmailResponse> {
        return jdbcClient.sql("""
            SELECT * FROM email_responses
            WHERE email_id = :emailId
            ORDER BY created_at DESC
        """)
            .param("emailId", emailId)
            .query { rs, _ -> mapRow(rs) }
            .list()
    }

    fun findLatestByEmailId(emailId: Long): EmailResponse? {
        return jdbcClient.sql("""
            SELECT * FROM email_responses
            WHERE email_id = :emailId
            ORDER BY created_at DESC
            LIMIT 1
        """)
            .param("emailId", emailId)
            .query { rs, _ -> mapRow(rs) }
            .optional()
            .orElse(null)
    }

    fun save(response: EmailResponse): EmailResponse {
        return if (response.id == null) {
            insert(response)
        } else {
            update(response)
            response
        }
    }

    private fun insert(response: EmailResponse): EmailResponse {
        val keyHolder = GeneratedKeyHolder()

        jdbcClient.sql("""
            INSERT INTO email_responses (
                email_id, response_text, ai_model, confidence_score, prompt_used,
                approved, approved_by, approved_at, sent_at
            ) VALUES (
                :emailId, :responseText, :aiModel, :confidenceScore, :promptUsed,
                :approved, :approvedBy, :approvedAt, :sentAt
            )
        """)
            .param("emailId", response.emailId)
            .param("responseText", response.responseText)
            .param("aiModel", response.aiModel)
            .param("confidenceScore", response.confidenceScore)
            .param("promptUsed", response.promptUsed)
            .param("approved", response.approved)
            .param("approvedBy", response.approvedBy)
            .param("approvedAt", response.approvedAt)
            .param("sentAt", response.sentAt)
            .update(keyHolder)

        val id = keyHolder.keys?.get("id") as Long
        return response.copy(id = id)
    }

    private fun update(response: EmailResponse) {
        jdbcClient.sql("""
            UPDATE email_responses
            SET response_text = :responseText,
                ai_model = :aiModel,
                confidence_score = :confidenceScore,
                prompt_used = :promptUsed,
                approved = :approved,
                approved_by = :approvedBy,
                approved_at = :approvedAt,
                sent_at = :sentAt,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = :id
        """)
            .param("id", response.id)
            .param("responseText", response.responseText)
            .param("aiModel", response.aiModel)
            .param("confidenceScore", response.confidenceScore)
            .param("promptUsed", response.promptUsed)
            .param("approved", response.approved)
            .param("approvedBy", response.approvedBy)
            .param("approvedAt", response.approvedAt)
            .param("sentAt", response.sentAt)
            .update()
    }

    private fun mapRow(rs: ResultSet): EmailResponse {
        return EmailResponse(
            id = rs.getLong("id"),
            emailId = rs.getLong("email_id"),
            responseText = rs.getString("response_text"),
            aiModel = rs.getString("ai_model"),
            confidenceScore = rs.getBigDecimal("confidence_score"),
            promptUsed = rs.getString("prompt_used"),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime(),
            approved = rs.getBoolean("approved"),
            approvedBy = rs.getString("approved_by"),
            approvedAt = rs.getTimestamp("approved_at")?.toLocalDateTime(),
            sentAt = rs.getTimestamp("sent_at")?.toLocalDateTime()
        )
    }
}
