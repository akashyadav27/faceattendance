package com;

import org.opencv.core.Core;
import org.opencv.core.Mat;

public class OpenCVVerify {

    public static void main(String[] args) {

        System.out.println("OpenCV version: " + Core.VERSION);

        Mat mat = new Mat();
        System.out.println("Mat object created successfully");

        System.out.println("OpenCV verification SUCCESS ✅");
    }
}