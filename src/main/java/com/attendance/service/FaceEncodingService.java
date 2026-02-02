package com.attendance.service;

import com.attendance.repository.EmployeeRepository;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.MatVector;
import org.bytedeco.opencv.opencv_core.Size;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;

import static org.bytedeco.opencv.global.opencv_imgproc.resize;
import static org.bytedeco.opencv.global.opencv_imgproc.equalizeHist;
import static org.bytedeco.opencv.global.opencv_core.CV_32SC1;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class FaceEncodingService {

    @Autowired
    private EmployeeRepository employeeRepository;

    // ==================================================
    // ✅ SINGLE SAMPLE (already working – KEEP IT)
    // ==================================================
    public String trainAndSaveModel(Long employeeId, Mat face) {

        if (face == null || face.empty()) {
            throw new RuntimeException("Face image is empty");
        }

        if (face.channels() != 1) {
            throw new RuntimeException("Face must be grayscale before encoding");
        }

        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Mat processed = new Mat();
        resize(face, processed, new Size(200, 200));
        equalizeHist(processed, processed);

        MatVector images = new MatVector(1);
        images.put(0, processed);

        Mat labels = new Mat(1, 1, CV_32SC1);
        labels.ptr(0).putInt(employeeId.intValue());

        LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create(
                1, 8, 8, 8, 80);
        recognizer.train(images, labels);

        File modelDir = new File("models");
        if (!modelDir.exists())
            modelDir.mkdirs();

        String modelPath = "models/emp_" + employeeId + ".yml";
        recognizer.save(modelPath);

        return modelPath;
    }

    // ==================================================
    // ✅ MULTIPLE SAMPLES (ACCURACY BOOST)
    // ==================================================
    public String trainAndSaveMultiple(Long employeeId, List<Mat> faces) {

        if (faces == null || faces.isEmpty()) {
            throw new RuntimeException("No face samples provided");
        }

        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        MatVector images = new MatVector(faces.size());
        Mat labels = new Mat(faces.size(), 1, CV_32SC1);

        int index = 0;

        for (Mat face : faces) {

            if (face == null || face.empty())
                continue;
            if (face.channels() != 1)
                continue;

            Mat processed = new Mat();
            resize(face, processed, new Size(200, 200));
            equalizeHist(processed, processed);

            images.put(index, processed);
            labels.ptr(index).putInt(employeeId.intValue());
            index++;
        }

        if (index < 3) {
            throw new RuntimeException("Not enough valid face samples");
        }

        LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create(
                1, 8, 8, 8, 80);
        recognizer.train(images, labels);

        File modelDir = new File("models");
        if (!modelDir.exists())
            modelDir.mkdirs();

        String modelPath = "models/emp_" + employeeId + ".yml";
        recognizer.save(modelPath);

        return modelPath;
    }
}