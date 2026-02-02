package com.aiservice.repository

import com.aiservice.domain.ReviewQueueItem
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class ReviewQueueRepository(private val jdbcClient: JdbcClient) {

    fun findAll(): List<ReviewQueueItem> {
        return jdbcClient.sql("""
            SELECT * FROM review_queue
            ORDER BY priority DESC, created_at ASC
        """)
            .query { rs, _ -> mapRow(rs) }
            .list()
    }

    fun findByEmailId(emailId: Long): ReviewQueueItem? {
        return jdbcClient.sql("""
            SELECT * FROM review_queue WHERE email_id = :emailId
        """)
            .param("emailId", emailId)
            .query { rs, _ -> mapRow(rs) }
            .optional()
            .orElse(null)
    }

    fun save(item: ReviewQueueItem): ReviewQueueItem {
        return if (item.id == null) {
            insert(item)
        } else {
            update(item)
            item
        }
    }

    fun deleteByEmailId(emailId: Long) {
        jdbcClient.sql("""
            DELETE FROM review_queue WHERE email_id = :emailId
        """)
            .param("emailId", emailId)
            .update()
    }

    private fun insert(item: ReviewQueueItem): ReviewQueueItem {
        val keyHolder = GeneratedKeyHolder()

        jdbcClient.sql("""
            INSERT INTO review_queue (email_id, priority, assigned_to, notes)
            VALUES (:emailId, :priority, :assignedTo, :notes)
        """)
            .param("emailId", item.emailId)
            .param("priority", item.priority)
            .param("assignedTo", item.assignedTo)
            .param("notes", item.notes)
            .update(keyHolder)

        val id = keyHolder.keys?.get("id") as Long
        return item.copy(id = id)
    }

    private fun update(item: ReviewQueueItem) {
        jdbcClient.sql("""
            UPDATE review_queue
            SET priority = :priority,
                assigned_to = :assignedTo,
                notes = :notes,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = :id
        """)
            .param("id", item.id)
            .param("priority", item.priority)
            .param("assignedTo", item.assignedTo)
            .param("notes", item.notes)
            .update()
    }

    private fun mapRow(rs: ResultSet): ReviewQueueItem {
        return ReviewQueueItem(
            id = rs.getLong("id"),
            emailId = rs.getLong("email_id"),
            priority = rs.getInt("priority"),
            assignedTo = rs.getString("assigned_to"),
            notes = rs.getString("notes"),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime()
        )
    }
}
