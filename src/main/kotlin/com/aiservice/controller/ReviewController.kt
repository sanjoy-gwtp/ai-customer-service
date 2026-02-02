package com.aiservice.controller

import com.aiservice.service.ReviewService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
@RequestMapping("/review")
class ReviewController(
    private val reviewService: ReviewService
) {

    @GetMapping
    fun reviewQueue(model: Model): String {
        val reviewItems = reviewService.getReviewQueue()
        model.addAttribute("items", reviewItems)
        return "review-queue"
    }

    @GetMapping("/{emailId}")
    fun reviewDetail(@PathVariable emailId: Long, model: Model): String {
        val reviewItems = reviewService.getReviewQueue()
        val item = reviewItems.find { it.email.id == emailId }
            ?: return "redirect:/review"

        model.addAttribute("item", item)
        return "review-detail"
    }

    @PostMapping("/{emailId}/approve")
    @ResponseBody
    fun approveResponse(
        @PathVariable emailId: Long,
        @RequestParam responseId: Long,
        @RequestParam approvedBy: String
    ): Map<String, Any> {
        return try {
            reviewService.approveAndSend(emailId, responseId, approvedBy)
            mapOf("success" to true, "message" to "Email sent successfully")
        } catch (e: Exception) {
            mapOf("success" to false, "message" to e.message!!)
        }
    }

    @PostMapping("/{emailId}/reject")
    @ResponseBody
    fun rejectResponse(
        @PathVariable emailId: Long,
        @RequestParam responseId: Long
    ): Map<String, Any> {
        return try {
            reviewService.rejectResponse(emailId, responseId)
            mapOf("success" to true, "message" to "Response rejected")
        } catch (e: Exception) {
            mapOf("success" to false, "message" to e.message!!)
        }
    }

    @PostMapping("/{responseId}/update")
    @ResponseBody
    fun updateResponse(
        @PathVariable responseId: Long,
        @RequestParam responseText: String
    ): Map<String, Any> {
        return try {
            reviewService.updateResponse(responseId, responseText)
            mapOf("success" to true, "message" to "Response updated")
        } catch (e: Exception) {
            mapOf("success" to false, "message" to e.message!!)
        }
    }

    @PostMapping("/action/{actionId}/approve")
    @ResponseBody
    fun approveAction(@PathVariable actionId: Long): Map<String, Any> {
        return try {
            reviewService.approveAction(actionId)
            mapOf("success" to true, "message" to "Action approved")
        } catch (e: Exception) {
            mapOf("success" to false, "message" to e.message!!)
        }
    }
}
