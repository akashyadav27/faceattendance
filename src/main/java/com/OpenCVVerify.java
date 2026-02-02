package com;

import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.opencv_core.Mat;

public class OpenCVVerify {

    public static void main(String[] args) {

        System.out.println("OpenCV version: " + opencv_core.CV_VERSION);

        Mat mat = new Mat();

        System.out.println("Mat object created successfully");
        System.out.println("OpenCV verification SUCCESS ✅");
    }
}