package com.jannigrani.jannigrani.service;

import com.jannigrani.jannigrani.entity.Complaint;
import com.jannigrani.jannigrani.entity.ComplaintStatus;
import com.jannigrani.jannigrani.repository.ComplaintRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;

    public ComplaintService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    public Complaint submitComplaint(Complaint complaint) {
        return complaintRepository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    public List<Complaint> getComplaintsWithLocation() {
        return complaintRepository.findByLatitudeIsNotNullAndLongitudeIsNotNull();
    }

    public Optional<Complaint> getComplaintById(Long id) {
        return complaintRepository.findById(id);
    }

    public Optional<Complaint> getComplaintByNumber(String complaintNumber) {
        return complaintRepository.findByComplaintNumber(complaintNumber);
    }

    public List<Complaint> getCitizenComplaints(Long citizenId) {
        return complaintRepository.findByCitizenIdOrderByCreatedAtDesc(citizenId);
    }

    public List<Complaint> getDepartmentComplaints(Long departmentId) {
        return complaintRepository.findByAssignedDepartmentIdOrderByCreatedAtDesc(departmentId);
    }

    public List<Complaint> getComplaintsByStatus(ComplaintStatus status) {
        return complaintRepository.findByStatus(status);
    }

    public Complaint updateComplaintStatus(Long id, ComplaintStatus status) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        complaint.setStatus(status);

        return complaintRepository.save(complaint);
    }

    public long countComplaintsByStatus(ComplaintStatus status) {
        return complaintRepository.countByStatus(status);
    }

    public long countCitizenComplaints(Long citizenId) {
        return complaintRepository.countByCitizenId(citizenId);
    }
}
