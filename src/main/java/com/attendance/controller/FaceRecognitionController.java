package com.attendance.controller;

import jakarta.annotation.PostConstruct;

import com.attendance.model.FaceModel;
import com.attendance.repository.FaceModelRepository;
import com.attendance.service.AttendanceService;
import com.attendance.service.FaceDetectionService;
import com.attendance.service.FaceEncodingService;
import com.attendance.service.FacePreprocessService;
import com.attendance.service.FaceRecognitionService;
import com.attendance.util.CameraTest;

import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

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
    private FaceEncodingService encodingService;

    @Autowired
    private FaceModelRepository faceModelRepository;

    @Autowired
    private CameraTest cameraTest;

    @PostConstruct
    public void init() {
        System.out.println("🔥 FaceRecognitionController LOADED 🔥");
    }

    // ==================================================
    // ✅ STEP 1 — MULTI-SAMPLE FACE ENROLLMENT
    // ==================================================
    @PostMapping("/register/{employeeId}")
    public String register(@PathVariable Long employeeId) {

        if (faceModelRepository.existsByEmployeeId(employeeId)) {
            return "Face already registered for this employee";
        }

        List<Mat> faceSamples = new ArrayList<>();

        System.out.println("📸 Capturing face samples...");

        for (int i = 0; i < 8; i++) {

            Mat frame = cameraTest.captureFrame();
            if (frame == null || frame.empty())
                continue;

            var faces = detectionService.detectFaces(frame);
            if (faces == null || faces.isEmpty())
                continue;

            Mat processed = preprocessService.preprocess(faces.get(0));
            if (processed == null || processed.empty())
                continue;

            faceSamples.add(processed);

            try {
                Thread.sleep(400);
            } catch (InterruptedException ignored) {
            }
        }

        if (faceSamples.size() < 4) {
            return "Not enough face samples captured";
            // System.out.println("✅ Face samples captured: " + faceSamples.size());
        }

        String modelPath = encodingService.trainAndSaveMultiple(employeeId, faceSamples);

        FaceModel model = new FaceModel();
        model.setEmployeeId(employeeId);
        model.setModelPath(modelPath);

        faceModelRepository.save(model);

        return "Face registered with multiple samples";
    }

    // ==================================================
    // ✅ STEP 2 — FACE SCAN & ATTENDANCE
    // ==================================================
    @PostMapping("/scan")
    public String scanAndMark() {

        Mat frame = cameraTest.captureFrame();
        if (frame == null || frame.empty()) {
            return "Camera not accessible";
        }

        var faces = detectionService.detectFaces(frame);
        if (faces == null || faces.isEmpty()) {
            return "No face detected";
        }

        Mat processedFace = preprocessService.preprocess(faces.get(0));
        if (processedFace == null || processedFace.empty()) {
            return "Face preprocessing failed";
        }

        Long employeeId = recognitionService.recognize(processedFace);
        if (employeeId == null) {
            return "Unknown face";
        }

        return attendanceService.markAttendance(employeeId);
    }
}