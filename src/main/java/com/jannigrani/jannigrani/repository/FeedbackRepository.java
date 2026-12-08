
package com.jannigrani.jannigrani.repository;

import com.jannigrani.jannigrani.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    Optional<Feedback> findByComplaintId(Long complaintId);

    boolean existsByComplaintId(Long complaintId);

    List<Feedback> findAllByOrderByCreatedAtDesc();

    @Query("SELECT AVG(f.rating) FROM Feedback f")
    Double findAverageRating();

    long count();
}
