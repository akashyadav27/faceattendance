package com.attendance.util;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import org.springframework.stereotype.Component;

import java.io.File;

import static org.bytedeco.opencv.global.opencv_imgcodecs.imwrite;

@Component
public class CameraTest {

    public Mat captureFrame() {

        VideoCapture camera = null;
        Mat frame = new Mat();

        try {
            // Try camera indices (USB + virtual cameras)
            for (int i = 0; i <= 4; i++) {
                VideoCapture temp = new VideoCapture(i);

                if (temp.isOpened()) {
                    camera = temp;
                    System.out.println("📷 Camera opened at index: " + i);
                    break;
                } else {
                    temp.release();
                }
            }

            if (camera == null) {
                System.out.println("❌ No camera accessible");
                return null;
            }

            // 🔑 IMPORTANT: wait for real frame (virtual cams need warm-up)
            for (int attempt = 0; attempt < 10; attempt++) {
                camera.read(frame);

                if (frame != null && !frame.empty()) {
                    System.out.println("✅ Real frame captured");

                    // Save debug image ONLY if valid
                    new File("debug").mkdirs();
                    imwrite("debug/frame.jpg", frame);

                    return frame;
                }

                try {
                    Thread.sleep(100);
                } catch (InterruptedException ignored) {
                }
            }

            System.out.println("❌ Camera opened but frame is empty");
            return null;

        } finally {
            if (camera != null) {
                camera.release();
            }
        }
    }
}