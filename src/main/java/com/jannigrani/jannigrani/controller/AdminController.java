
package com.jannigrani.jannigrani.controller;

import com.jannigrani.jannigrani.entity.Complaint;
import com.jannigrani.jannigrani.entity.ComplaintStatus;
import com.jannigrani.jannigrani.entity.Role;
import com.jannigrani.jannigrani.entity.User;
import com.jannigrani.jannigrani.repository.UserRepository;
import com.jannigrani.jannigrani.service.ComplaintService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.jannigrani.jannigrani.service.FeedbackService;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ComplaintService complaintService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FeedbackService feedbackService;

    public AdminController(
            ComplaintService complaintService,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            FeedbackService feedbackService) {

        this.complaintService = complaintService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.feedbackService = feedbackService;
    }

    // MANAGE COMPLAINTS
    @GetMapping("/complaints")
    public String manageComplaints(Model model) {

        model.addAttribute("complaints",
                complaintService.getAllComplaints());

        model.addAttribute("statuses", ComplaintStatus.values());

        return "admin-complaints";
    }

    // FEEDBACK MANAGEMENT
    @GetMapping("/feedback")
    public String manageFeedback(Model model) {

        model.addAttribute("feedbackList",
                feedbackService.getAllFeedback());

        model.addAttribute("totalFeedback",
                feedbackService.getTotalFeedback());

        model.addAttribute("averageRating",
                feedbackService.getAverageRating());

        return "admin-feedback";
    }


    // COMPLAINT MAP
    @GetMapping("/map")
    public String complaintMap(Model model) {

        model.addAttribute("complaints",
                complaintService.getComplaintsWithLocation());

        return "admin-map";
    }

    // DEPARTMENT MANAGEMENT
    @GetMapping("/departments")
    public String manageDepartments(Model model) {

        List<User> departmentUsers =
                userRepository.findByRole(Role.DEPARTMENT);

        List<Map<String, Object>> departmentStats =
                new ArrayList<>();

        for (User department : departmentUsers) {

            List<Complaint> complaints =
                    complaintService.getDepartmentComplaints(
                            department.getId());

            long totalAssigned = complaints.size();

            long pendingCount = complaints.stream()
                    .filter(c ->
                            c.getStatus() == ComplaintStatus.SUBMITTED ||
                                    c.getStatus() == ComplaintStatus.UNDER_REVIEW ||
                                    c.getStatus() == ComplaintStatus.ASSIGNED)
                    .count();

            long inProgressCount = complaints.stream()
                    .filter(c ->
                            c.getStatus() == ComplaintStatus.IN_PROGRESS)
                    .count();

            long resolvedCount = complaints.stream()
                    .filter(c ->
                            c.getStatus() == ComplaintStatus.RESOLVED)
                    .count();

            Map<String, Object> stats = new HashMap<>();

            stats.put("department", department);
            stats.put("totalAssigned", totalAssigned);
            stats.put("pendingCount", pendingCount);
            stats.put("inProgressCount", inProgressCount);
            stats.put("resolvedCount", resolvedCount);

            departmentStats.add(stats);
        }

        model.addAttribute("departmentStats", departmentStats);
        model.addAttribute("totalDepartments", departmentUsers.size());

        model.addAttribute(
                "activeDepartments",
                departmentUsers.stream()
                        .filter(User::isEnabled)
                        .count());

        model.addAttribute(
                "disabledDepartments",
                departmentUsers.stream()
                        .filter(user -> !user.isEnabled())
                        .count());

        return "admin-departments";
    }

    // ADD NEW DEPARTMENT OFFICER
    @PostMapping("/departments/add")
    public String addDepartment(
            @RequestParam String fullName,
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        fullName = fullName.trim();
        username = username.trim();
        email = email.trim();
        phone = phone == null ? null : phone.trim();

        if (fullName.isEmpty() || username.isEmpty()
                || email.isEmpty() || password.isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please fill all required fields.");

            return "redirect:/admin/departments";
        }

        if (userRepository.existsByUsername(username)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Username already exists!");

            return "redirect:/admin/departments";
        }

        if (userRepository.existsByEmail(email)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Email already exists!");

            return "redirect:/admin/departments";
        }

        User department = new User();

        department.setFullName(fullName);
        department.setUsername(username);
        department.setEmail(email);
        department.setPhone(phone);
        department.setPassword(passwordEncoder.encode(password));
        department.setRole(Role.DEPARTMENT);
        department.setEnabled(true);

        userRepository.save(department);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Department officer created successfully!");

        return "redirect:/admin/departments";
    }

    // EDIT DEPARTMENT OFFICER
    @PostMapping("/departments/{id}/update")
    public String updateDepartment(
            @PathVariable Long id,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            RedirectAttributes redirectAttributes) {

        User department = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Department officer not found"));

        if (department.getRole() != Role.DEPARTMENT) {
            throw new IllegalArgumentException(
                    "User is not a department officer");
        }

        fullName = fullName.trim();
        email = email.trim();
        phone = phone == null ? null : phone.trim();

        if (fullName.isEmpty() || email.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Full name and email are required.");

            return "redirect:/admin/departments";
        }

        if (userRepository.existsByEmail(email)
                && !department.getEmail().equalsIgnoreCase(email)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Email already exists!");

            return "redirect:/admin/departments";
        }

        department.setFullName(fullName);
        department.setEmail(email);
        department.setPhone(phone);

        userRepository.save(department);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Department officer details updated successfully!");

        return "redirect:/admin/departments";
    }

    // ENABLE / DISABLE DEPARTMENT OFFICER
    @PostMapping("/departments/{id}/toggle")
    public String toggleDepartment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        User department = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Department officer not found"));

        if (department.getRole() != Role.DEPARTMENT) {
            throw new IllegalArgumentException(
                    "User is not a department officer");
        }

        department.setEnabled(!department.isEnabled());

        userRepository.save(department);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                department.isEnabled()
                        ? "Department officer enabled successfully!"
                        : "Department officer disabled successfully!");

        return "redirect:/admin/departments";
    }

    // UPDATE COMPLAINT STATUS
    @PostMapping("/complaints/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status) {

        complaintService.updateComplaintStatus(id, status);

        return "redirect:/admin/complaints";
    }

    // ASSIGN DEPARTMENT
    @PostMapping("/complaints/{id}/assign")
    public String assignDepartment(
            @PathVariable Long id,
            @RequestParam Long departmentId) {

        Complaint complaint = complaintService.getComplaintById(id)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found"));

        User department = userRepository.findById(departmentId)
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        if (department.getRole() != Role.DEPARTMENT) {
            throw new IllegalArgumentException(
                    "Selected user is not a department");
        }

        if (!department.isEnabled()) {
            throw new IllegalArgumentException(
                    "Selected department officer is disabled");
        }

        complaint.setAssignedDepartment(department);
        complaintService.submitComplaint(complaint);

        return "redirect:/admin/complaints";
    }

    // DEPARTMENT LIST FOR COMPLAINT ASSIGNMENT
    @ModelAttribute("departments")
    public List<User> getDepartments() {

        return userRepository.findByRole(Role.DEPARTMENT);
    }
}
