package com.example.lab.service;

import com.example.lab.entity.Borrow;
import com.example.lab.entity.Equipment;
import com.example.lab.repository.BorrowRepository;
import com.example.lab.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BorrowService {
    @Autowired
    private BorrowRepository borrowRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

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
        borrow.setStatus("APPROVED");
        Equipment eq = borrow.getEquipment();
        eq.setStatus("BORROWED");
        equipmentRepository.save(eq);

        return borrowRepository.save(borrow);
    }

    @Transactional
    public Borrow reject(Long borrowId) {
        Borrow borrow = borrowRepository.findById(borrowId).orElseThrow();
        borrow.setStatus("REJECTED");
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
        return findAll(null, null, null);
    }

    public List<Borrow> findByApplicant(Long applicantId) {
        return findAll(applicantId, null, null);
    }

    public List<Borrow> findByStatus(String status) {
        return findAll(null, status, null);
    }

    public List<Borrow> findOverdue() {
        return findAll(null, null, true);
    }

    public List<Borrow> findAll(Long userId, String status, Boolean overdue) {
        List<Borrow> all = enrichOverdue(borrowRepository.findAll());
        return all.stream().filter(b -> {
            if (userId != null && (b.getApplicant() == null || !userId.equals(b.getApplicant().getId()))) {
                return false;
            }
            if (status != null && !status.equals(b.getStatus())) {
                return false;
            }
            if (overdue != null && !overdue.equals(b.getOverdue())) {
                return false;
            }
            return true;
        }).collect(Collectors.toList());
    }

    public void delete(Long id) {
        borrowRepository.deleteById(id);
    }

    public Map<String, Long> getStatistics() {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Long> stats = new HashMap<>();
        stats.put("overdue", borrowRepository.countOverdue(now));
        stats.put("approved", borrowRepository.findByStatus("APPROVED").stream()
                .filter(b -> b.getEndTime() != null && !b.getEndTime().isBefore(now)).count());
        stats.put("pending", (long) borrowRepository.findByStatus("PENDING").size());
        return stats;
    }

    private List<Borrow> enrichOverdue(List<Borrow> borrows) {
        LocalDateTime now = LocalDateTime.now();
        return borrows.stream().map(b -> {
            boolean overdue = "APPROVED".equals(b.getStatus())
                    && b.getEndTime() != null
                    && b.getEndTime().isBefore(now);
            b.setOverdue(overdue);
            return b;
        }).collect(Collectors.toList());
    }
}
