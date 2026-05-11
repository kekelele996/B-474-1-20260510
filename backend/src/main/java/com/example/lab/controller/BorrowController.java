package com.example.lab.controller;

import com.example.lab.entity.Borrow;
import com.example.lab.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {
    @Autowired
    private BorrowService borrowService;

    @GetMapping
    public List<Borrow> getAll(@RequestParam(required = false) Long userId,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false) Boolean overdue) {
        if (userId != null || status != null || overdue != null) {
            return borrowService.findByFilters(userId, status, overdue);
        }
        return borrowService.findAll();
    }
    
    @GetMapping("/overdue/count")
    public Map<String, Long> getOverdueCount() {
        Map<String, Long> result = new HashMap<>();
        result.put("count", borrowService.countOverdue());
        return result;
    }
    
    @GetMapping("/overdue")
    public List<Borrow> getOverdue() {
        return borrowService.findOverdue();
    }
    
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        return borrowService.getStatistics();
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
    public Borrow reject(@PathVariable Long id, @RequestParam Long approverId) {
        return borrowService.reject(id, approverId);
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
