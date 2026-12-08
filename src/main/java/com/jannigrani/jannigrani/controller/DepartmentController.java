
package com.jannigrani.jannigrani.controller;

import com.jannigrani.jannigrani.entity.Complaint;
import com.jannigrani.jannigrani.entity.ComplaintStatus;
import com.jannigrani.jannigrani.entity.User;
import com.jannigrani.jannigrani.service.ComplaintService;
import com.jannigrani.jannigrani.service.UserService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/department")
@PreAuthorize("hasRole('DEPARTMENT')")
public class DepartmentController {

    private final ComplaintService complaintService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public DepartmentController(
            ComplaintService complaintService,
            UserService userService,
            PasswordEncoder passwordEncoder) {

        this.complaintService = complaintService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/complaints")
    public String assignedComplaints(
            Authentication authentication,
            Model model) {

        User department = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Department user not found"));

        model.addAttribute(
                "complaints",
                complaintService.getDepartmentComplaints(department.getId())
        );

        model.addAttribute("statuses", ComplaintStatus.values());

        return "department-complaints";
    }

    @PostMapping("/complaints/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status,
            Authentication authentication) {

        User department = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Department user not found"));

        Complaint complaint = complaintService.getComplaintById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (complaint.getAssignedDepartment() == null ||
                !complaint.getAssignedDepartment().getId().equals(department.getId())) {
            throw new IllegalArgumentException("This complaint is not assigned to you");
        }

        complaintService.updateComplaintStatus(id, status);

        return "redirect:/department/complaints";
    }

    @PostMapping("/complaints/{id}/resolve")
    public String resolveComplaint(
            @PathVariable Long id,
            @RequestParam("remarks") String resolutionRemarks,
            Authentication authentication) {

        User department = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Department user not found"));

        Complaint complaint = complaintService.getComplaintById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (complaint.getAssignedDepartment() == null ||
                !complaint.getAssignedDepartment().getId().equals(department.getId())) {
            throw new IllegalArgumentException("This complaint is not assigned to you");
        }

        complaint.setResolutionRemarks(resolutionRemarks);
        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaintService.submitComplaint(complaint);

        return "redirect:/department/complaints";
    }

    // OPEN OFFICER PROFILE
    @GetMapping("/profile")
    public String profile(
            Authentication authentication,
            Model model) {

        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);

        return "department-profile";
    }

    // UPDATE OFFICER PROFILE
    @PostMapping("/profile/update")
    public String updateProfile(
            Authentication authentication,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String currentPassword,
            @RequestParam(required = false) String newPassword,
            @RequestParam(required = false) String confirmPassword,
            RedirectAttributes redirectAttributes) {

        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Current password is incorrect."
            );
            return "redirect:/department/profile";
        }

        final String cleanedFullName = fullName.trim();
        final String cleanedEmail = email.trim();

        if (cleanedFullName.isEmpty() || cleanedEmail.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Name and email are required."
            );
            return "redirect:/department/profile";
        }

        boolean duplicateEmail = userService.getAllUsers().stream()
                .anyMatch(existing ->
                        !existing.getId().equals(user.getId()) &&
                                existing.getEmail() != null &&
                                existing.getEmail().equalsIgnoreCase(cleanedEmail)
                );

        if (duplicateEmail) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "This email is already registered."
            );
            return "redirect:/department/profile";
        }

        if (newPassword != null && !newPassword.isBlank()) {

            if (!newPassword.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "New password and confirm password do not match."
                );
                return "redirect:/department/profile";
            }

            if (newPassword.length() < 8) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "New password must contain at least 8 characters."
                );
                return "redirect:/department/profile";
            }

            user.setPassword(passwordEncoder.encode(newPassword));
        }

        user.setFullName(cleanedFullName);
        user.setEmail(cleanedEmail);
        user.setPhone(phone == null ? null : phone.trim());

        userService.registerUser(user);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Profile updated successfully!"
        );

        return "redirect:/department/profile";
    }
}
