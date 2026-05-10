package com.example.lab.controller;

import com.example.lab.entity.Lab;
import com.example.lab.service.LabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/labs")
public class LabController {
    @Autowired
    private LabService labService;

    @GetMapping
    public List<Lab> getAll() {
        return labService.findAll();
    }

    @PostMapping
    public Lab create(@RequestBody Lab lab) {
        return labService.save(lab);
    }

    @PutMapping("/{id}")
    public Lab update(@PathVariable Long id, @RequestBody Lab lab) {
        lab.setId(id);
        return labService.save(lab);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        labService.delete(id);
    }
}
