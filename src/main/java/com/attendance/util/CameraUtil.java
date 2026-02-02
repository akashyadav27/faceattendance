package com.attendance.util;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;

public class CameraUtil {

    // Single shared camera instance
    private static VideoCapture camera;

    public static Mat captureFrame() {

        // Open camera only once
        if (camera == null) {
            camera = new VideoCapture(0);

            if (!camera.isOpened()) {
                System.err.println("❌ Camera not opened");
                return null;
            }
        }

        Mat frame = new Mat();
        camera.read(frame);

        // Safety check
        if (frame.empty()) {
            System.err.println("❌ Empty frame captured");
            return null;
        }

        return frame;
    }
}