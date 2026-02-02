package com.attendance.service;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Size;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.springframework.stereotype.Service;

import java.io.File;

import static org.bytedeco.opencv.global.opencv_imgproc.COLOR_BGR2GRAY;
import static org.bytedeco.opencv.global.opencv_imgproc.cvtColor;
import static org.bytedeco.opencv.global.opencv_imgproc.equalizeHist;
import static org.bytedeco.opencv.global.opencv_imgproc.resize;

@Service
public class FaceRecognitionService {

    // 📁 Directory where enrollment saves LBPH models
    private static final String MODEL_DIR = "models";

    // 🎯 LBPH confidence threshold (lower = stricter)
    private static final double CONFIDENCE_THRESHOLD = 80.0;

    /**
     * Recognize a live face using trained LBPH models.
     *
     * @param liveFace preprocessed face (from controller)
     * @return employeeId if matched, otherwise null
     */
    public Long recognize(Mat liveFace) {

        // 🔒 Safety checks
        if (liveFace == null || liveFace.empty()) {
            System.out.println("❌ Live face is null or empty");
            return null;
        }

        // ✅ Ensure grayscale
        Mat gray = new Mat();
        if (liveFace.channels() == 3) {
            cvtColor(liveFace, gray, COLOR_BGR2GRAY);
        } else {
            gray = liveFace.clone();
        }

        // ✅ Must match enrollment preprocessing
        resize(gray, gray, new Size(200, 200));
        equalizeHist(gray, gray);

        File modelDir = new File(MODEL_DIR);
        if (!modelDir.exists() || modelDir.listFiles() == null) {
            System.out.println("❌ No trained models found");
            return null;
        }

        Long bestEmployeeId = null;
        double bestConfidence = Double.MAX_VALUE;

        // 🔍 Try each trained model
        for (File modelFile : modelDir.listFiles()) {

            if (!modelFile.getName().endsWith(".yml")) {
                continue;
            }

            LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create();
            recognizer.read(modelFile.getAbsolutePath());

            int[] predictedLabel = new int[1];
            double[] confidence = new double[1];

            recognizer.predict(gray, predictedLabel, confidence);

            System.out.println(
                    "🔎 Model: " + modelFile.getName() +
                            " | Predicted ID: " + predictedLabel[0] +
                            " | Confidence: " + confidence[0]);

            // lower confidence = better match
            if (confidence[0] < bestConfidence) {
                bestConfidence = confidence[0];
                bestEmployeeId = (long) predictedLabel[0];
            }
        }

        // 🎯 Final decision
        if (bestEmployeeId != null && bestConfidence < CONFIDENCE_THRESHOLD) {
            System.out.println(
                    "✅ MATCHED Employee ID: " + bestEmployeeId +
                            " | Final Confidence: " + bestConfidence);
            return bestEmployeeId;
        }

        System.out.println("❌ Unknown face (confidence too high)");
        return null;
    }
}