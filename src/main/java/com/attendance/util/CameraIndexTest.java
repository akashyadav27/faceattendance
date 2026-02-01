package com.attendance.util;

import org.bytedeco.opencv.opencv_videoio.VideoCapture;

import static org.bytedeco.opencv.global.opencv_videoio.CAP_ANY;

public class CameraIndexTest {

    public static void main(String[] args) {

        System.out.println("Checking available camera indices (Bytedeco)...");

        for (int i = 0; i < 10; i++) {

            VideoCapture cam = new VideoCapture(i, CAP_ANY);
            boolean opened = cam.isOpened();

            System.out.println("Camera " + i + " opened: " + opened);

            if (opened) {
                cam.release();
            }
        }

        System.out.println("Camera index test finished.");
    }
}