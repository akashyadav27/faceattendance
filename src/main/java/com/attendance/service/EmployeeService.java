package com.attendance.service;

import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    public String addEmployee() {
        return "Employee added via service";
    }
}