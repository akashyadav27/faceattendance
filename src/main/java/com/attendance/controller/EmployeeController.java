package com.attendance.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.attendance.model.Employee;
import com.attendance.repository.EmployeeRepository;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeRepository repo;

    public EmployeeController(EmployeeRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public Employee addEmployee(@RequestBody Employee employee) {
        return repo.save(employee);
    }

    @GetMapping
    public List<Employee> getAllEmployees() {
        return repo.findAll();
    }
}