package com.aiservice.client

import com.aiservice.config.OpenAiConfig
import com.aallam.openai.api.chat.ChatCompletion
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Component

data class EmailAnalysisResult(
    val suggestedResponse: String,
    val suggestedActions: List<String>,
    val category: String,
    val priority: Int
)

@Component
class OpenAiClient(config: OpenAiConfig) {

    private val openAI = OpenAI(config.apiKey)
    private val model = ModelId(config.model)

    fun analyzeEmailAndGenerateResponse(
        emailSubject: String?,
        emailBody: String,
        customerHistory: String? = null
    ): EmailAnalysisResult = runBlocking {

        val systemPrompt = """
            You are an AI assistant for a customer service team. Your job is to:
            1. Analyze incoming customer emails
            2. Generate appropriate, professional responses
            3. Suggest specific actions to be taken (e.g., issue refund, send tracking info, update order)
            4. Categorize the email (inquiry, complaint, order_status, shipping, return, other)
            5. Assign a priority level (1-5, where 5 is highest priority)

            Return your analysis in the following JSON format:
            {
                "response": "The suggested email response text",
                "actions": ["action1", "action2"],
                "category": "category_name",
                "priority": 3
            }
        """.trimIndent()

        val userPrompt = buildString {
            append("Email Subject: ${emailSubject ?: "No subject"}\n\n")
            append("Email Body:\n$emailBody\n\n")
            if (customerHistory != null) {
                append("Customer History:\n$customerHistory\n\n")
            }
            append("Please analyze this email and provide a response.")
        }

        val chatCompletionRequest = ChatCompletionRequest(
            model = model,
            messages = listOf(
                ChatMessage(
                    role = ChatRole.System,
                    content = systemPrompt
                ),
                ChatMessage(
                    role = ChatRole.User,
                    content = userPrompt
                )
            )
        )

        val completion: ChatCompletion = openAI.chatCompletion(chatCompletionRequest)
        val responseText = completion.choices.first().message.content ?: ""

        parseAnalysisResult(responseText)
    }

    private fun parseAnalysisResult(jsonResponse: String): EmailAnalysisResult {
        // Simple JSON parsing - in production, use a proper JSON library
        val response = jsonResponse
            .substringAfter("\"response\":")
            .substringBefore("\",\"actions\"")
            .trim('"', ' ', '\n')

        val actions = jsonResponse
            .substringAfter("\"actions\":[")
            .substringBefore("]")
            .split(",")
            .map { it.trim('"', ' ', '\n') }
            .filter { it.isNotBlank() }

        val category = jsonResponse
            .substringAfter("\"category\":")
            .substringBefore("\",")
            .substringBefore("\"}")
            .trim('"', ' ', '\n')

        val priority = jsonResponse
            .substringAfter("\"priority\":")
            .substringBefore("}")
            .trim(' ', '\n')
            .toIntOrNull() ?: 3

        return EmailAnalysisResult(
            suggestedResponse = response,
            suggestedActions = actions,
            category = category,
            priority = priority
        )
    }
}
