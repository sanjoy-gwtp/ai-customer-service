package com.aiservice.service

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class EmailScheduler(
    private val emailProcessingService: EmailProcessingService
) {

    @Scheduled(fixedDelayString = "\${email.check-interval:60000}")
    fun checkForNewEmails() {
        try {
            emailProcessingService.processNewEmails()
        } catch (e: Exception) {
            println("Error in scheduled email check: ${e.message}")
            e.printStackTrace()
        }
    }
}
