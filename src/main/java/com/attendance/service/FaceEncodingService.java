package com.attendance.service;

import com.attendance.model.Employee;
import com.attendance.model.FaceEncoding;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.FaceEncodingRepository;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.MatVector;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;

import static org.bytedeco.opencv.global.opencv_imgcodecs.imwrite;
import static org.bytedeco.opencv.global.opencv_imgproc.resize;
import static org.bytedeco.opencv.global.opencv_imgproc.equalizeHist;
import static org.bytedeco.opencv.global.opencv_imgproc.cvtColor;
import static org.bytedeco.opencv.global.opencv_imgproc.COLOR_BGR2GRAY;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;

@Service
public class FaceEncodingService {

    @Autowired
    private FaceEncodingRepository faceEncodingRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public String trainAndSaveModel(Long employeeId, Mat face) {

        if (face == null || face.empty()) {
            throw new RuntimeException("Face image is empty");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        // ---------- PREPROCESS ----------
        Mat gray = new Mat();
        cvtColor(face, gray, COLOR_BGR2GRAY);

        Mat processed = new Mat();
        resize(gray, processed, new org.bytedeco.opencv.opencv_core.Size(200, 200));
        equalizeHist(processed, processed);

        // ---------- SAVE FACE IMAGE ----------
        File dir = new File("faces");
        if (!dir.exists())
            dir.mkdirs();

        String imagePath = "faces/emp_" + employeeId + ".png";
        imwrite(imagePath, processed);

        FaceEncoding encoding = new FaceEncoding();
        encoding.setEmployee(employee);

        try {
            encoding.setFaceImage(
                    Files.readAllBytes(new File(imagePath).toPath()));
        } catch (Exception e) {
            throw new RuntimeException("Failed to read face image", e);
        }

        faceEncodingRepository.save(encoding);

        // ---------- TRAIN MODEL ----------
        MatVector images = new MatVector(1);
        images.put(0, processed);

        Mat labels = new Mat(1, 1, org.bytedeco.opencv.global.opencv_core.CV_32SC1);
        labels.ptr(0).putInt(0);

        LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create();
        recognizer.train(images, labels);

        // ---------- SAVE MODEL ----------
        File modelDir = new File("models");
        if (!modelDir.exists())
            modelDir.mkdirs();

        String modelPath = "models/emp_" + employeeId + ".yml";
        recognizer.save(modelPath);

        return modelPath;
    }
}