package com.attendance.config;

import jakarta.annotation.PostConstruct;
import org.opencv.core.*;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenCVConfig {

    @PostConstruct
    public void init() {
        System.out.println("✅ OpenCV native library loaded");
    }
}