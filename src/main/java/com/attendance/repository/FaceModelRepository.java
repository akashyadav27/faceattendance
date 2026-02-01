package com.attendance.repository;

import com.attendance.model.FaceModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FaceModelRepository extends JpaRepository<FaceModel, Long> {

    // Find face model by employeeId (single employee)
    Optional<FaceModel> findByEmployeeId(Long employeeId);

    // Delete face model when employee is removed
    void deleteByEmployeeId(Long employeeId);

    // Check if face model already exists for employee
    boolean existsByEmployeeId(Long employeeId);
}