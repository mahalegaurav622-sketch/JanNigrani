package com.jannigrani.jannigrani.controller;

import com.jannigrani.jannigrani.entity.ComplaintStatus;
import com.jannigrani.jannigrani.service.ComplaintService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {

    private final ComplaintService complaintService;

    public AnalyticsController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @GetMapping
    public String analytics(Model model) {

        long total = complaintService.getAllComplaints().size();

        long resolved = complaintService.countComplaintsByStatus(
                ComplaintStatus.RESOLVED);

        long rejected = complaintService.countComplaintsByStatus(
                ComplaintStatus.REJECTED);

        long pending = total - resolved - rejected;

        Map<String, Long> statusCounts = new LinkedHashMap<>();

        for (ComplaintStatus status : ComplaintStatus.values()) {
            statusCounts.put(
                    status.name(),
                    complaintService.countComplaintsByStatus(status)
            );
        }

        model.addAttribute("totalComplaints", total);
        model.addAttribute("resolvedComplaints", resolved);
        model.addAttribute("pendingComplaints", pending);
        model.addAttribute("rejectedComplaints", rejected);
        model.addAttribute("statusCounts", statusCounts);

        return "admin-analytics";
    }
}
