
package com.jannigrani.jannigrani.controller;

import com.jannigrani.jannigrani.service.FeedbackService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/submit/{complaintId}")
    public String submitFeedback(
            @PathVariable Long complaintId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            feedbackService.submitFeedback(
                    complaintId,
                    authentication.getName(),
                    rating,
                    comment
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Thank you! Your feedback has been submitted successfully."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to submit feedback. Please try again."
            );
        }

        return "redirect:/complaints/my";
    }
}
