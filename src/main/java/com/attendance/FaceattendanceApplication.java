package com.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.attendance")
public class FaceattendanceApplication {
	public static void main(String[] args) {
		SpringApplication.run(FaceattendanceApplication.class, args);
	}
}
