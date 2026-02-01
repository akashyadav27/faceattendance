package com.attendance.repository;

import com.attendance.model.Attendance;
import com.attendance.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    // ✅ Correct method (matches Attendance entity)
    boolean existsByEmployeeAndDate(Employee employee, LocalDate date);
}
