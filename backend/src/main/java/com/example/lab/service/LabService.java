package com.example.lab.service;

import com.example.lab.entity.Lab;
import com.example.lab.repository.LabRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LabService {
    @Autowired
    private LabRepository labRepository;

    public Lab save(Lab lab) {
        return labRepository.save(lab);
    }

    public List<Lab> findAll() {
        return labRepository.findAll();
    }

    public void delete(Long id) {
        labRepository.deleteById(id);
    }
}
