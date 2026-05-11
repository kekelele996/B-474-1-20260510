package com.example.lab.repository;

import com.example.lab.entity.Borrow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {
    List<Borrow> findByApplicant_Id(Long applicantId);
    List<Borrow> findByStatus(String status);
    
    // Check for conflicts: Overlapping time for same equipment and status is APPROVED or PENDING
    @Query("SELECT b FROM Borrow b WHERE b.equipment.id = :equipmentId " +
           "AND b.status IN ('PENDING', 'APPROVED') " +
           "AND ((b.startTime BETWEEN :start AND :end) OR (b.endTime BETWEEN :start AND :end) OR (:start BETWEEN b.startTime AND b.endTime))")
    List<Borrow> findConflicts(@Param("equipmentId") Long equipmentId, 
                               @Param("start") LocalDateTime start, 
                               @Param("end") LocalDateTime end);
}
