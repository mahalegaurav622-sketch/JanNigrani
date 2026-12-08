
package com.jannigrani.jannigrani.repository;

import com.jannigrani.jannigrani.entity.Complaint;
import com.jannigrani.jannigrani.entity.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Optional<Complaint> findByComplaintNumber(String complaintNumber);

    List<Complaint> findByCitizenIdOrderByCreatedAtDesc(Long citizenId);

    List<Complaint> findByAssignedDepartmentIdOrderByCreatedAtDesc(Long departmentId);

    List<Complaint> findByStatus(ComplaintStatus status);

    long countByStatus(ComplaintStatus status);

    List<Complaint> findByLatitudeIsNotNullAndLongitudeIsNotNull();

    long countByCitizenId(Long citizenId);

    boolean existsByComplaintNumber(String complaintNumber);

}
