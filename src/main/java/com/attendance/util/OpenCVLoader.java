package com.attendance.util;

import jakarta.annotation.PostConstruct;
import org.bytedeco.opencv.global.opencv_core;
import org.springframework.stereotype.Component;

@Component
public class OpenCVLoader {

    @PostConstruct
    public void load() {
        // Forces Bytedeco to load native OpenCV
        opencv_core.getBuildInformation();
        System.out.println("✅ OpenCV (Bytedeco) native library loaded");
    }
}