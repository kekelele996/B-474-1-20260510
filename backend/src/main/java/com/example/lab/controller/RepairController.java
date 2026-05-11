package com.example.lab.controller;

import com.example.lab.entity.Repair;
import com.example.lab.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repairs")
public class RepairController {
    @Autowired
    private RepairService repairService;

    @GetMapping
    public List<Repair> getAll() {
        return repairService.findAll();
    }

    @PostMapping
    public Repair report(@RequestBody Repair repair) {
        return repairService.report(repair);
    }

    @PutMapping("/{id}/finish")
    public Repair finish(@PathVariable Long id) {
        return repairService.finish(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repairService.delete(id);
    }
}
