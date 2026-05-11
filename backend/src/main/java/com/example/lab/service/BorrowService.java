package com.example.lab.service;

import com.example.lab.entity.Borrow;
import com.example.lab.entity.Equipment;
import com.example.lab.entity.User;
import com.example.lab.repository.BorrowRepository;
import com.example.lab.repository.EquipmentRepository;
import com.example.lab.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BorrowService {
    @Autowired
    private BorrowRepository borrowRepository;
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Borrow apply(Borrow borrow) {
        List<Borrow> conflicts = borrowRepository.findConflicts(
                borrow.getEquipment().getId(), 
                borrow.getStartTime(), 
                borrow.getEndTime());
        
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("该时间段设备已被预约");
        }
        
        borrow.setStatus("PENDING");
        return borrowRepository.save(borrow);
    }

    @Transactional
    public Borrow approve(Long borrowId, Long approverId) {
        Borrow borrow = borrowRepository.findById(borrowId).orElseThrow();
        User approver = userRepository.findById(approverId).orElseThrow();
        borrow.setStatus("APPROVED");
        borrow.setApprover(approver);
        borrow.setApproveDate(LocalDateTime.now());
        Equipment eq = borrow.getEquipment();
        eq.setStatus("BORROWED");
        equipmentRepository.save(eq);
        
        return borrowRepository.save(borrow);
    }
    
    @Transactional
    public Borrow reject(Long borrowId, Long approverId) {
        Borrow borrow = borrowRepository.findById(borrowId).orElseThrow();
        User approver = userRepository.findById(approverId).orElseThrow();
        borrow.setStatus("REJECTED");
        borrow.setApprover(approver);
        borrow.setApproveDate(LocalDateTime.now());
        return borrowRepository.save(borrow);
    }

    @Transactional
    public Borrow returnEquipment(Long borrowId) {
        Borrow borrow = borrowRepository.findById(borrowId).orElseThrow();
        borrow.setStatus("RETURNED");
        
        Equipment eq = borrow.getEquipment();
        eq.setStatus("NORMAL");
        equipmentRepository.save(eq);
        
        return borrowRepository.save(borrow);
    }

    public List<Borrow> findAll() {
        return borrowRepository.findAll();
    }
    
    public List<Borrow> findByApplicant(Long applicantId) {
        return borrowRepository.findByApplicant_Id(applicantId);
    }
    
    public List<Borrow> findByFilters(Long applicantId, String status, Boolean overdue) {
        LocalDateTime now = LocalDateTime.now();
        if (applicantId != null) {
            return borrowRepository.findByApplicantAndFilters(applicantId, status, overdue, now);
        }
        return borrowRepository.findByFilters(status, overdue, now);
    }

    public void delete(Long id) {
        borrowRepository.deleteById(id);
    }
    
    public long countOverdue() {
        return borrowRepository.countOverdue(LocalDateTime.now());
    }
    
    public List<Borrow> findOverdue() {
        return borrowRepository.findOverdue(LocalDateTime.now());
    }
    
    public boolean isOverdue(Borrow borrow) {
        return "APPROVED".equals(borrow.getStatus()) && 
               borrow.getEndTime() != null && 
               borrow.getEndTime().isBefore(LocalDateTime.now());
    }
    
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<Borrow> allBorrows = borrowRepository.findAll();
        stats.put("borrowCount", allBorrows.stream().filter(b -> "APPROVED".equals(b.getStatus())).count());
        stats.put("overdueCount", countOverdue());
        stats.put("pendingCount", allBorrows.stream().filter(b -> "PENDING".equals(b.getStatus())).count());
        return stats;
    }
}
