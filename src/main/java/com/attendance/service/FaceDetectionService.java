package com.attendance.service;

import jakarta.annotation.PostConstruct;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import org.springframework.stereotype.Service;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_core.flip;

@Service
public class FaceDetectionService {

    private CascadeClassifier frontal;
    private CascadeClassifier profile;

    @PostConstruct
    public void init() {
        frontal = loadCascade("haarcascade_frontalface_default.xml");
        profile = loadCascade("haarcascade_profileface.xml");
        System.out.println("✅ Face cascades loaded");
    }

    private CascadeClassifier loadCascade(String name) {
        try {
            URL url = getClass().getClassLoader().getResource(name);
            if (url == null)
                throw new RuntimeException(name + " not found in resources");

            CascadeClassifier c = new CascadeClassifier(new File(url.toURI()).getAbsolutePath());

            if (c.empty())
                throw new RuntimeException(name + " failed to load");

            return c;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<Mat> detectFaces(Mat frame) {

        List<Mat> faces = new ArrayList<>();

        if (frame == null || frame.empty())
            return faces;

        // 1️⃣ Convert to grayscale
        Mat gray = new Mat();
        cvtColor(frame, gray, COLOR_BGR2GRAY);
        // improve contrast
        equalizeHist(gray, gray);

        // 2️⃣ Resize for phone cameras (CRITICAL)
        // Mat small = new Mat();
        // resize(gray, small, new Size(), 0.5, 0.5, INTER_LINEAR);

        RectVector detections = new RectVector();

        // 3️⃣ Frontal face detection (high sensitivity)
        frontal.detectMultiScale(
                gray,
                detections,
                1.1,
                2,
                0,
                new Size(40, 40),
                new Size());

        // 4️⃣ If not found → try profile (side face)
        if (detections.size() == 0) {

            profile.detectMultiScale(
                    gray,
                    detections,
                    1.1,
                    2,
                    0,
                    new Size(40, 40),
                    new Size());

            // 5️⃣ Flip image & try again (left-facing profile)
            if (detections.size() == 0) {
                Mat flipped = new Mat();
                flip(gray, flipped, 1);

                profile.detectMultiScale(
                        flipped,
                        detections,
                        1.1,
                        2,
                        0,
                        new Size(40, 40),
                        new Size());
            }
        }

        System.out.println("👤 Faces detected: " + detections.size());

        // 6️⃣ Scale face back to original size
        for (long i = 0; i < detections.size(); i++) {
            Rect r = detections.get(i);

            // Rect scaled = new Rect(
            // r.x() * 2,
            // r.y() * 2,
            // r.width() * 2,
            // r.height() * 2);

            faces.add(new Mat(gray, r));
        }

        return faces;
    }
}