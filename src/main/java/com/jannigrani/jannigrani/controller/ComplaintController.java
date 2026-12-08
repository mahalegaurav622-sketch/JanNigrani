package com.jannigrani.jannigrani.controller;

import com.jannigrani.jannigrani.entity.Complaint;
import com.jannigrani.jannigrani.entity.User;
import com.jannigrani.jannigrani.service.ComplaintService;
import com.jannigrani.jannigrani.service.FeedbackService;
import com.jannigrani.jannigrani.service.UploadService;
import com.jannigrani.jannigrani.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;
    private final UploadService uploadService;
    private final FeedbackService feedbackService;

    public ComplaintController(
            ComplaintService complaintService,
            UserService userService,
            UploadService uploadService,
            FeedbackService feedbackService) {

        this.complaintService = complaintService;
        this.userService = userService;
        this.uploadService = uploadService;
        this.feedbackService = feedbackService;
    }

    @GetMapping("/new")
    public String showComplaintForm(Model model) {
        model.addAttribute("complaint", new Complaint());
        return "complaint-form";
    }

    @PostMapping("/submit")
    public String submitComplaint(
            @ModelAttribute("complaint") Complaint complaint,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @RequestParam(value = "video", required = false) MultipartFile video,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User citizen = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            complaint.setCitizen(citizen);

            complaint.setComplaintNumber(
                    "JN-" + UUID.randomUUID().toString()
                            .substring(0, 8).toUpperCase()
            );

            String photoPath = uploadService.savePhoto(photo);
            String videoPath = uploadService.saveVideo(video);

            complaint.setPhotoPath(photoPath);
            complaint.setVideoPath(videoPath);

            complaintService.submitComplaint(complaint);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Complaint submitted successfully!"
            );

            return "redirect:/complaints/my";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage()
            );

            return "redirect:/complaints/new";
        }
    }

    @GetMapping("/my")
    public String myComplaints(
            Authentication authentication,
            Model model) {

        User citizen = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Complaint> complaints =
                complaintService.getCitizenComplaints(citizen.getId());

        Map<Long, Boolean> feedbackSubmitted = new HashMap<>();

        for (Complaint complaint : complaints) {
            feedbackSubmitted.put(
                    complaint.getId(),
                    feedbackService.hasFeedback(complaint.getId())
            );
        }

        model.addAttribute("complaints", complaints);
        model.addAttribute("feedbackSubmitted", feedbackSubmitted);

        return "my-complaints";
    }

    @GetMapping("/track")
    public String trackComplaint(
            @RequestParam(required = false) String complaintNumber,
            Model model) {

        if (complaintNumber != null && !complaintNumber.isBlank()) {
            model.addAttribute(
                    "complaint",
                    complaintService.getComplaintByNumber(complaintNumber)
                            .orElse(null)
            );
        }

        return "track-complaint";
    }
}