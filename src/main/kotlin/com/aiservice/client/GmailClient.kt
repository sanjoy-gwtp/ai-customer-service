package com.aiservice.client

import com.aiservice.config.GmailConfig
import com.google.api.client.auth.oauth2.Credential
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.client.util.store.FileDataStoreFactory
import com.google.api.services.gmail.Gmail
import com.google.api.services.gmail.GmailScopes
import com.google.api.services.gmail.model.Message
import org.springframework.stereotype.Component
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.util.*

data class GmailMessage(
    val id: String,
    val threadId: String,
    val from: String,
    val subject: String?,
    val body: String?,
    val receivedDate: Date
)

@Component
class GmailClient(private val config: GmailConfig) {

    private val jsonFactory = GsonFactory.getDefaultInstance()
    private val httpTransport = GoogleNetHttpTransport.newTrustedTransport()
    private val scopes = listOf(GmailScopes.GMAIL_MODIFY)

    private fun getCredentials(): Credential {
        val clientSecrets = GoogleClientSecrets.load(
            jsonFactory,
            InputStreamReader(FileInputStream(config.credentialsPath))
        )

        val flow = GoogleAuthorizationCodeFlow.Builder(
            httpTransport, jsonFactory, clientSecrets, scopes
        )
            .setDataStoreFactory(FileDataStoreFactory(File(config.tokenPath)))
            .setAccessType("offline")
            .build()

        val receiver = LocalServerReceiver.Builder().setPort(8888).build()
        return AuthorizationCodeInstalledApp(flow, receiver).authorize("user")
    }

    private fun getGmailService(): Gmail {
        val credential = getCredentials()
        return Gmail.Builder(httpTransport, jsonFactory, credential)
            .setApplicationName("AI Customer Service")
            .build()
    }

    fun listUnreadMessages(maxResults: Long = 10): List<GmailMessage> {
        val service = getGmailService()
        val user = "me"

        val listResponse = service.users().messages().list(user)
            .setQ("is:unread label:inbox")
            .setMaxResults(maxResults)
            .execute()

        val messages = listResponse.messages ?: return emptyList()

        return messages.mapNotNull { messageRef ->
            try {
                val message = service.users().messages()
                    .get(user, messageRef.id)
                    .setFormat("full")
                    .execute()

                parseMessage(message)
            } catch (e: Exception) {
                println("Error fetching message ${messageRef.id}: ${e.message}")
                null
            }
        }
    }

    fun markAsRead(messageId: String) {
        val service = getGmailService()
        service.users().messages().modify("me", messageId,
            com.google.api.services.gmail.model.ModifyMessageRequest()
                .setRemoveLabelIds(listOf("UNREAD"))
        ).execute()
    }

    fun sendReply(threadId: String, to: String, subject: String, body: String) {
        val service = getGmailService()

        val email = """
            To: $to
            Subject: Re: $subject
            Content-Type: text/plain; charset=UTF-8

            $body
        """.trimIndent()

        val encodedEmail = Base64.getUrlEncoder().encodeToString(email.toByteArray())
        val message = Message()
            .setThreadId(threadId)
            .setRaw(encodedEmail)

        service.users().messages().send("me", message).execute()
    }

    private fun parseMessage(message: Message): GmailMessage {
        val headers = message.payload.headers
        val from = headers.find { it.name == "From" }?.value ?: ""
        val subject = headers.find { it.name == "Subject" }?.value

        val body = when {
            message.payload.body?.data != null ->
                String(Base64.getUrlDecoder().decode(message.payload.body.data))
            message.payload.parts != null ->
                message.payload.parts.firstOrNull { it.mimeType == "text/plain" }?.body?.data?.let {
                    String(Base64.getUrlDecoder().decode(it))
                }
            else -> null
        }

        return GmailMessage(
            id = message.id,
            threadId = message.threadId,
            from = from,
            subject = subject,
            body = body,
            receivedDate = Date(message.internalDate)
        )
    }
}
