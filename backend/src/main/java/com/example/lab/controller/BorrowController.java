package com.example.lab.controller;

import com.example.lab.entity.Borrow;
import com.example.lab.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {
    @Autowired
    private BorrowService borrowService;

    @GetMapping
    public List<Borrow> getAll(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return borrowService.findByApplicant(userId);
        }
        return borrowService.findAll();
    }

    @GetMapping("/overdue/stats")
    public Map<String, Object> getOverdueStats() {
        return borrowService.getOverdueStats();
    }

    @GetMapping("/overdue")
    public List<Borrow> getOverdueList() {
        return borrowService.findOverdue();
    }

    @PostMapping
    public Borrow apply(@RequestBody Borrow borrow) {
        return borrowService.apply(borrow);
    }

    @PutMapping("/{id}/approve")
    public Borrow approve(@PathVariable Long id, @RequestParam Long approverId) {
        return borrowService.approve(id, approverId);
    }

    @PutMapping("/{id}/reject")
    public Borrow reject(@PathVariable Long id) {
        return borrowService.reject(id);
    }

    @PutMapping("/{id}/return")
    public Borrow returnEquipment(@PathVariable Long id) {
        return borrowService.returnEquipment(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        borrowService.delete(id);
    }
}
