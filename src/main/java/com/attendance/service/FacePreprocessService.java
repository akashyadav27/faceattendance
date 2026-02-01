package com.attendance.service;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Size;
import org.springframework.stereotype.Service;

import static org.bytedeco.opencv.global.opencv_imgproc.*;

@Service
public class FacePreprocessService {

    /**
     * Preprocess detected face for recognition
     */
    public Mat preprocess(Mat face) {

        if (face == null || face.empty()) {
            return null;
        }

        Mat gray = new Mat();

        // Convert to grayscale only if needed
        if (face.channels() == 3) {
            cvtColor(face, gray, COLOR_BGR2GRAY);
        } else {
            gray = face.clone();
        }

        // Resize to standard size (LBPH / Face encoding)
        Mat resized = new Mat();
        resize(gray, resized, new Size(200, 200));

        // Improve contrast
        equalizeHist(resized, resized);

        return resized;
    }
}