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
    
    @Query("SELECT b FROM Borrow b WHERE b.equipment.id = :equipmentId " +
           "AND b.status IN ('PENDING', 'APPROVED') " +
           "AND ((b.startTime BETWEEN :start AND :end) OR (b.endTime BETWEEN :start AND :end) OR (:start BETWEEN b.startTime AND b.endTime))")
    List<Borrow> findConflicts(@Param("equipmentId") Long equipmentId, 
                               @Param("start") LocalDateTime start, 
                               @Param("end") LocalDateTime end);
    
    @Query("SELECT b FROM Borrow b WHERE b.status = 'APPROVED' AND b.endTime < :now")
    List<Borrow> findOverdue(@Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(b) FROM Borrow b WHERE b.status = 'APPROVED' AND b.endTime < :now")
    long countOverdue(@Param("now") LocalDateTime now);
    
    @Query("SELECT b FROM Borrow b WHERE b.applicant.id = :applicantId " +
           "AND (:status IS NULL OR b.status = :status) " +
           "AND (:overdue IS NULL OR (b.status = 'APPROVED' AND b.endTime < :now AND :overdue = true) OR (b.status = 'APPROVED' AND b.endTime >= :now AND :overdue = false))")
    List<Borrow> findByApplicantAndFilters(@Param("applicantId") Long applicantId,
                                           @Param("status") String status,
                                           @Param("overdue") Boolean overdue,
                                           @Param("now") LocalDateTime now);
    
    @Query("SELECT b FROM Borrow b WHERE " +
           "(:status IS NULL OR b.status = :status) " +
           "AND (:overdue IS NULL OR (b.status = 'APPROVED' AND b.endTime < :now AND :overdue = true) OR (b.status = 'APPROVED' AND b.endTime >= :now AND :overdue = false))")
    List<Borrow> findByFilters(@Param("status") String status,
                               @Param("overdue") Boolean overdue,
                               @Param("now") LocalDateTime now);
}
