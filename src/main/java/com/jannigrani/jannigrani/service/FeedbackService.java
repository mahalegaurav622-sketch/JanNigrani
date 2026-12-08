
package com.jannigrani.jannigrani.service;

import com.jannigrani.jannigrani.entity.*;
import com.jannigrani.jannigrani.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            ComplaintRepository complaintRepository,
            UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Feedback submitFeedback(Long complaintId, String username,
                                   Integer rating, String comment) {

        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        User citizen = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (complaint.getStatus() != ComplaintStatus.RESOLVED) {
            throw new IllegalStateException(
                    "Feedback can only be submitted for resolved complaints.");
        }

        if (!complaint.getCitizen().getId().equals(citizen.getId())) {
            throw new IllegalStateException(
                    "You are not authorized to give feedback for this complaint.");
        }

        if (feedbackRepository.existsByComplaintId(complaintId)) {
            throw new IllegalStateException(
                    "Feedback has already been submitted for this complaint.");
        }

        Feedback feedback = new Feedback();
        feedback.setComplaint(complaint);
        feedback.setCitizen(citizen);
        feedback.setRating(rating);
        feedback.setComment(comment);

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc();
    }

    public Double getAverageRating() {
        Double average = feedbackRepository.findAverageRating();
        return average == null ? 0.0 : average;
    }

    public long getTotalFeedback() {
        return feedbackRepository.count();
    }

    public boolean hasFeedback(Long complaintId) {
        return feedbackRepository.existsByComplaintId(complaintId);
    }
}
