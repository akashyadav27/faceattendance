package com.attendance.service;

import com.attendance.model.Attendance;
import com.attendance.model.Employee;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Transactional
    public String markAttendance(Long employeeId) {

        Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);

        if (optionalEmployee.isEmpty()) {
            return "Employee not found";
        }

        Employee employee = optionalEmployee.get();
        LocalDate today = LocalDate.now();

        boolean alreadyMarked = attendanceRepository.existsByEmployeeAndDate(employee, today);

        if (alreadyMarked) {
            return "Attendance already marked";
        }

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setDate(today);
        attendance.setTime(LocalTime.now());
        attendance.setStatus("PRESENT");

        attendanceRepository.save(attendance);

        return "Attendance marked successfully";
    }
}