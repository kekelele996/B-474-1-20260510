package com.example.lab.service;

import com.example.lab.entity.Equipment;
import com.example.lab.entity.Repair;
import com.example.lab.repository.EquipmentRepository;
import com.example.lab.repository.RepairRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepairService {
    @Autowired
    private RepairRepository repairRepository;
    
    @Autowired
    private EquipmentRepository equipmentRepository;

    @Transactional
    public Repair report(Repair repair) {
        repair.setStatus("REPORTED");
        repair.setReportDate(LocalDateTime.now());
        
        Equipment eq = equipmentRepository.findById(repair.getEquipment().getId()).orElseThrow();
        eq.setStatus("REPAIRING");
        equipmentRepository.save(eq);
        
        return repairRepository.save(repair);
    }

    @Transactional
    public Repair finish(Long repairId) {
        Repair repair = repairRepository.findById(repairId).orElseThrow();
        repair.setStatus("FINISHED");
        repair.setFinishDate(LocalDateTime.now());
        
        Equipment eq = repair.getEquipment();
        eq.setStatus("NORMAL");
        equipmentRepository.save(eq);
        
        return repairRepository.save(repair);
    }
    
    public List<Repair> findAll() {
        return repairRepository.findAll();
    }

    public void delete(Long id) {
        repairRepository.deleteById(id);
    }
}
