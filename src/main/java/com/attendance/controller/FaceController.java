package com.attendance.controller;

import com.attendance.service.FaceDetectionService;
import com.attendance.util.CameraTest;
import org.bytedeco.opencv.opencv_core.Mat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/face")
public class FaceController {

    @Autowired
    private FaceDetectionService faceDetectionService;

    @Autowired
    private CameraTest cameraTest;

    @PostMapping("/capture")
    public ResponseEntity<String> captureFace() {

        // 1️⃣ Capture frame
        Mat frame = cameraTest.captureFrame();
        if (frame == null || frame.empty()) {
            return ResponseEntity.badRequest().body("Camera not accessible");
        }

        // 2️⃣ Detect faces (EXPLICIT TYPE — no var)
        List<Mat> faces = faceDetectionService.detectFaces(frame);

        if (faces.isEmpty()) {
            return ResponseEntity.ok("No face detected");
        }

        // 3️⃣ Take first face
        Mat face = faces.get(0);

        // (You can save / encode this face later)
        return ResponseEntity.ok("Face captured successfully");
    }
}