package com.example.lab.repository;

import com.example.lab.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByLab_Id(Long labId);
    List<Equipment> findByStatus(String status);
}
