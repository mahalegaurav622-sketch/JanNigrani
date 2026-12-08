
package com.jannigrani.jannigrani.controller;

import com.jannigrani.jannigrani.entity.Role;
import com.jannigrani.jannigrani.entity.User;
import com.jannigrani.jannigrani.entity.Complaint;
import com.jannigrani.jannigrani.entity.ComplaintStatus;
import com.jannigrani.jannigrani.repository.UserRepository;
import com.jannigrani.jannigrani.service.ComplaintService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final ComplaintService complaintService;

    public DashboardController(
            UserRepository userRepository,
            ComplaintService complaintService) {

        this.userRepository = userRepository;
        this.complaintService = complaintService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);

        // ADMIN DASHBOARD
        if (user.getRole() == Role.ADMIN) {

            List<Complaint> complaints =
                    complaintService.getAllComplaints();

            model.addAttribute("totalComplaints", complaints.size());

            model.addAttribute("submittedCount",
                    complaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatus.SUBMITTED)
                            .count());

            model.addAttribute("underReviewCount",
                    complaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatus.UNDER_REVIEW)
                            .count());

            model.addAttribute("assignedCount",
                    complaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatus.ASSIGNED)
                            .count());

            model.addAttribute("inProgressCount",
                    complaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatus.IN_PROGRESS)
                            .count());

            model.addAttribute("resolvedCount",
                    complaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatus.RESOLVED)
                            .count());

            model.addAttribute("rejectedCount",
                    complaints.stream()
                            .filter(c -> c.getStatus() == ComplaintStatus.REJECTED)
                            .count());

            // Latest 5 complaints
            List<Complaint> recentComplaints = complaints.stream()
                    .sorted(Comparator.comparing(
                            Complaint::getCreatedAt,
                            Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(5)
                    .toList();

            model.addAttribute("recentComplaints", recentComplaints);

            return "admin-dashboard";
        }

        // DEPARTMENT DASHBOARD
        if (user.getRole() == Role.DEPARTMENT) {

            List<Complaint> complaints =
                    complaintService.getDepartmentComplaints(user.getId());

            long totalAssigned = complaints.size();

            long pendingComplaints = complaints.stream()
                    .filter(c ->
                            c.getStatus() == ComplaintStatus.SUBMITTED ||
                                    c.getStatus() == ComplaintStatus.UNDER_REVIEW ||
                                    c.getStatus() == ComplaintStatus.ASSIGNED)
                    .count();

            long inProgressComplaints = complaints.stream()
                    .filter(c ->
                            c.getStatus() == ComplaintStatus.IN_PROGRESS)
                    .count();

            long resolvedComplaints = complaints.stream()
                    .filter(c ->
                            c.getStatus() == ComplaintStatus.RESOLVED)
                    .count();

            model.addAttribute("totalAssigned", totalAssigned);
            model.addAttribute("pendingComplaints", pendingComplaints);
            model.addAttribute("inProgressComplaints", inProgressComplaints);
            model.addAttribute("resolvedComplaints", resolvedComplaints);

            return "department-dashboard";
        }

        // CITIZEN DASHBOARD
        return "citizen-dashboard";
    }
}
