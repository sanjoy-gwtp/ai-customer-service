package com.aiservice.repository

import com.aiservice.domain.ActionStatus
import com.aiservice.domain.ActionType
import com.aiservice.domain.EmailAction
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class EmailActionRepository(private val jdbcClient: JdbcClient) {

    fun findByEmailId(emailId: Long): List<EmailAction> {
        return jdbcClient.sql("""
            SELECT * FROM email_actions
            WHERE email_id = :emailId
            ORDER BY created_at DESC
        """)
            .param("emailId", emailId)
            .query { rs, _ -> mapRow(rs) }
            .list()
    }

    fun findPendingActions(): List<EmailAction> {
        return jdbcClient.sql("""
            SELECT * FROM email_actions
            WHERE status = :status
            ORDER BY created_at ASC
        """)
            .param("status", ActionStatus.PENDING.name)
            .query { rs, _ -> mapRow(rs) }
            .list()
    }

    fun save(action: EmailAction): EmailAction {
        return if (action.id == null) {
            insert(action)
        } else {
            update(action)
            action
        }
    }

    private fun insert(action: EmailAction): EmailAction {
        val keyHolder = GeneratedKeyHolder()

        jdbcClient.sql("""
            INSERT INTO email_actions (
                email_id, action_type, action_data, status, executed_at, error_message
            ) VALUES (
                :emailId, :actionType, :actionData::jsonb, :status, :executedAt, :errorMessage
            )
        """)
            .param("emailId", action.emailId)
            .param("actionType", action.actionType.name)
            .param("actionData", action.actionData)
            .param("status", action.status.name)
            .param("executedAt", action.executedAt)
            .param("errorMessage", action.errorMessage)
            .update(keyHolder)

        val id = keyHolder.keys?.get("id") as Long
        return action.copy(id = id)
    }

    private fun update(action: EmailAction) {
        jdbcClient.sql("""
            UPDATE email_actions
            SET action_type = :actionType,
                action_data = :actionData::jsonb,
                status = :status,
                executed_at = :executedAt,
                error_message = :errorMessage,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = :id
        """)
            .param("id", action.id)
            .param("actionType", action.actionType.name)
            .param("actionData", action.actionData)
            .param("status", action.status.name)
            .param("executedAt", action.executedAt)
            .param("errorMessage", action.errorMessage)
            .update()
    }

    private fun mapRow(rs: ResultSet): EmailAction {
        return EmailAction(
            id = rs.getLong("id"),
            emailId = rs.getLong("email_id"),
            actionType = ActionType.valueOf(rs.getString("action_type")),
            actionData = rs.getString("action_data"),
            status = ActionStatus.valueOf(rs.getString("status")),
            executedAt = rs.getTimestamp("executed_at")?.toLocalDateTime(),
            errorMessage = rs.getString("error_message"),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime()
        )
    }
}
