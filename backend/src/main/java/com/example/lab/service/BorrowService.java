package com.example.lab.service;

import com.example.lab.entity.Borrow;
import com.example.lab.entity.Equipment;
import com.example.lab.repository.BorrowRepository;
import com.example.lab.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BorrowService {
    @Autowired
    private BorrowRepository borrowRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    private void markOverdue(Borrow borrow) {
        borrow.setOverdue("APPROVED".equals(borrow.getStatus())
                && borrow.getEndTime() != null
                && borrow.getEndTime().isBefore(LocalDateTime.now()));
    }

    private void markOverdue(List<Borrow> borrows) {
        Set<Long> overdueIds = borrowRepository.findOverdue(LocalDateTime.now())
                .stream().map(Borrow::getId).collect(Collectors.toSet());
        for (Borrow b : borrows) {
            b.setOverdue(overdueIds.contains(b.getId()));
        }
    }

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
        Borrow saved = borrowRepository.save(borrow);
        markOverdue(saved);
        return saved;
    }

    @Transactional
    public Borrow approve(Long borrowId, Long approverId) {
        Borrow borrow = borrowRepository.findById(borrowId).orElseThrow();
        borrow.setStatus("APPROVED");
        Equipment eq = borrow.getEquipment();
        eq.setStatus("BORROWED");
        equipmentRepository.save(eq);

        Borrow saved = borrowRepository.save(borrow);
        markOverdue(saved);
        return saved;
    }

    @Transactional
    public Borrow reject(Long borrowId) {
        Borrow borrow = borrowRepository.findById(borrowId).orElseThrow();
        borrow.setStatus("REJECTED");
        Borrow saved = borrowRepository.save(borrow);
        markOverdue(saved);
        return saved;
    }

    @Transactional
    public Borrow returnEquipment(Long borrowId) {
        Borrow borrow = borrowRepository.findById(borrowId).orElseThrow();
        borrow.setStatus("RETURNED");

        Equipment eq = borrow.getEquipment();
        eq.setStatus("NORMAL");
        equipmentRepository.save(eq);

        Borrow saved = borrowRepository.save(borrow);
        markOverdue(saved);
        return saved;
    }

    public List<Borrow> findAll() {
        List<Borrow> list = borrowRepository.findAll();
        markOverdue(list);
        return list;
    }

    public List<Borrow> findByApplicant(Long applicantId) {
        List<Borrow> list = borrowRepository.findByApplicant_Id(applicantId);
        markOverdue(list);
        return list;
    }

    public List<Borrow> findOverdue() {
        List<Borrow> list = borrowRepository.findOverdue(LocalDateTime.now());
        list.forEach(b -> b.setOverdue(true));
        return list;
    }

    public Map<String, Object> getOverdueStats() {
        long overdueCount = borrowRepository.countOverdue(LocalDateTime.now());
        return Map.of("overdueCount", overdueCount);
    }

    public void delete(Long id) {
        borrowRepository.deleteById(id);
    }
}
