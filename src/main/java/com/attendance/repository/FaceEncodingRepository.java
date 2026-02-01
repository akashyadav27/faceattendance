package com.attendance.repository;

import com.attendance.model.FaceEncoding;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FaceEncodingRepository
        extends JpaRepository<FaceEncoding, Long> {
}