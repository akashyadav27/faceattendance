package com.attendance.config;

import jakarta.annotation.PostConstruct;
import org.bytedeco.opencv.opencv_core.*;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenCVConfig {

    @PostConstruct
    public void init() {
        System.out.println("✅ OpenCV version: " +
                org.bytedeco.opencv.global.opencv_core.CV_VERSION);
    }
}