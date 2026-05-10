package com.example.lab.service;

import com.example.lab.entity.Equipment;
import com.example.lab.entity.Lab;
import com.example.lab.repository.EquipmentRepository;
import com.example.lab.repository.LabRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private LabRepository labRepository;

    @Transactional
    public Equipment addEquipment(Equipment equipment) {
        // Generate Code: LAB{labId}-{seq}
        // Ideally we should lock or use atomic sequence, but for simplicity:
        // Count how many equipments this lab has or just use a random/time based or max id.
        // Better: Count existing equipments in this lab.
        Lab lab = labRepository.findById(equipment.getLab().getId()).orElseThrow(() -> new RuntimeException("Lab not found"));
        equipment.setLab(lab);
        
        long count = equipmentRepository.findByLab_Id(lab.getId()).size();
        String code = String.format("LAB%02d-%03d", lab.getId(), count + 1);
        equipment.setCode(code);
        equipment.setStatus("NORMAL");
        
        return equipmentRepository.save(equipment);
    }

    public Equipment updateEquipment(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }

    public void deleteEquipment(Long id) {
        equipmentRepository.deleteById(id);
    }

    public List<Equipment> findAll() {
        return equipmentRepository.findAll();
    }
    
    public Equipment findById(Long id) {
        return equipmentRepository.findById(id).orElse(null);
    }
}
