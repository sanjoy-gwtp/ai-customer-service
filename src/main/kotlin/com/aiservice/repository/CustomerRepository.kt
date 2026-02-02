package com.aiservice.repository

import com.aiservice.domain.Customer
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class CustomerRepository(private val jdbcClient: JdbcClient) {

    fun findById(id: Long): Customer? {
        return jdbcClient.sql("""
            SELECT * FROM customers WHERE id = :id
        """)
            .param("id", id)
            .query { rs, _ -> mapRow(rs) }
            .optional()
            .orElse(null)
    }

    fun findByEmail(email: String): Customer? {
        return jdbcClient.sql("""
            SELECT * FROM customers WHERE email = :email
        """)
            .param("email", email)
            .query { rs, _ -> mapRow(rs) }
            .optional()
            .orElse(null)
    }

    fun save(customer: Customer): Customer {
        return if (customer.id == null) {
            insert(customer)
        } else {
            update(customer)
            customer
        }
    }

    private fun insert(customer: Customer): Customer {
        val keyHolder = GeneratedKeyHolder()

        jdbcClient.sql("""
            INSERT INTO customers (email, name, shopify_customer_id, airtable_record_id)
            VALUES (:email, :name, :shopifyCustomerId, :airtableRecordId)
        """)
            .param("email", customer.email)
            .param("name", customer.name)
            .param("shopifyCustomerId", customer.shopifyCustomerId)
            .param("airtableRecordId", customer.airtableRecordId)
            .update(keyHolder)

        val id = keyHolder.keys?.get("id") as Long
        return customer.copy(id = id)
    }

    private fun update(customer: Customer) {
        jdbcClient.sql("""
            UPDATE customers
            SET email = :email,
                name = :name,
                shopify_customer_id = :shopifyCustomerId,
                airtable_record_id = :airtableRecordId,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = :id
        """)
            .param("id", customer.id)
            .param("email", customer.email)
            .param("name", customer.name)
            .param("shopifyCustomerId", customer.shopifyCustomerId)
            .param("airtableRecordId", customer.airtableRecordId)
            .update()
    }

    private fun mapRow(rs: ResultSet): Customer {
        return Customer(
            id = rs.getLong("id"),
            email = rs.getString("email"),
            name = rs.getString("name"),
            shopifyCustomerId = rs.getString("shopify_customer_id"),
            airtableRecordId = rs.getString("airtable_record_id"),
            createdAt = rs.getTimestamp("created_at").toLocalDateTime(),
            updatedAt = rs.getTimestamp("updated_at").toLocalDateTime()
        )
    }
}
