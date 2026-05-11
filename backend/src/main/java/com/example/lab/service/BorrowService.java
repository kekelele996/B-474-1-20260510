package com.example.lab.service;

import com.example.lab.entity.Borrow;
import com.example.lab.entity.Equipment;
import com.example.lab.repository.BorrowRepository;
import com.example.lab.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowService {
    @Autowired
    private BorrowRepository borrowRepository;
    
    @Autowired
    private EquipmentRepository equipmentRepository;

    @Transactional
    public Borrow apply(Borrow borrow) {
        // Conflict Check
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
        // Update equipment status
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
        return borrowRepository.findAll();
    }
    
    public List<Borrow> findByApplicant(Long applicantId) {
        return borrowRepository.findByApplicant_Id(applicantId);
    }

    public void delete(Long id) {
        borrowRepository.deleteById(id);
    }
}
