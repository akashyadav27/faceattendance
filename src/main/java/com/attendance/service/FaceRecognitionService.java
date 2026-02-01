package com.attendance.service;

import com.attendance.model.FaceEncoding;
import com.attendance.repository.FaceEncodingRepository;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.IntBuffer;
import java.util.List;

import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_imgcodecs.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;

@Service
public class FaceRecognitionService {

    @Autowired
    private FaceEncodingRepository faceRepo;

    public Long recognize(Mat liveFace) {

        if (liveFace == null || liveFace.empty()) {
            return null;
        }

        // 🔹 PREPROCESS LIVE FACE
        Mat grayLive = new Mat();
        if (liveFace.channels() == 3) {
            cvtColor(liveFace, grayLive, COLOR_BGR2GRAY);
        } else {
            grayLive = liveFace.clone();
        }
        resize(grayLive, grayLive, new Size(200, 200));

        List<FaceEncoding> encodings = faceRepo.findAll();
        if (encodings.isEmpty()) {
            return null;
        }

        // 🔹 MatVector REQUIRED by Bytedeco
        MatVector images = new MatVector(encodings.size());
        Mat labels = new Mat(encodings.size(), 1, CV_32SC1);
        IntBuffer labelBuf = labels.createBuffer();

        int index = 0;

        for (FaceEncoding fe : encodings) {

            if (fe.getFaceImage() == null)
                continue;

            Mat img = imdecode(
                    new Mat(fe.getFaceImage()),
                    IMREAD_GRAYSCALE);

            if (img.empty())
                continue;

            resize(img, img, new Size(200, 200));

            images.put(index, img);
            labelBuf.put(index, fe.getEmployee().getId().intValue());
            index++;
        }

        if (index == 0) {
            return null;
        }

        // 🔹 TRAIN LBPH
        LBPHFaceRecognizer recognizer = LBPHFaceRecognizer.create(
                1, 8, 8, 8, 70);

        recognizer.train(images, labels);

        // 🔹 PREDICT
        int[] predictedLabel = new int[1];
        double[] confidence = new double[1];

        recognizer.predict(grayLive, predictedLabel, confidence);

        System.out.println(
                "Predicted Employee ID: " + predictedLabel[0] +
                        " | Confidence: " + confidence[0]);

        if (confidence[0] < 70) {
            return (long) predictedLabel[0];
        }

        return null;
    }
}