package com.attendance.controller;

import jakarta.annotation.PostConstruct;

import com.attendance.service.AttendanceService;
import com.attendance.service.FaceDetectionService;
import com.attendance.service.FacePreprocessService;
import com.attendance.service.FaceRecognitionService;
import com.attendance.util.CameraTest;

import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/attendance")
public class FaceRecognitionController {

    @Autowired
    private FaceDetectionService detectionService;

    @Autowired
    private FacePreprocessService preprocessService;

    @Autowired
    private FaceRecognitionService recognitionService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private CameraTest cameraTest;

    // ✅ RUNS ONCE WHEN APP STARTS
    @PostConstruct
    public void init() {
        System.out.println("🔥 FaceRecognitionController LOADED 🔥");

        // 🔍 DEBUG: save one frame to disk

    }

    @PostMapping("/scan")
    public String scanAndMark() {

        // 1️⃣ Capture frame from camera
        Mat frame = cameraTest.captureFrame();
        if (frame == null || frame.empty()) {
            return "Camera not accessible";
        }

        // 2️⃣ Detect faces
        var faces = detectionService.detectFaces(frame);
        if (faces == null || faces.isEmpty()) {
            return "No face detected";
        }

        // 3️⃣ Preprocess first detected face
        Mat processedFace = preprocessService.preprocess(faces.get(0));
        if (processedFace == null || processedFace.empty()) {
            return "Face preprocessing failed";
        }

        // 4️⃣ Recognize face
        Long employeeId = recognitionService.recognize(processedFace);
        if (employeeId == null) {
            return "Unknown face";
        }

        // 5️⃣ Mark attendance
        return attendanceService.markAttendance(employeeId);
    }
}