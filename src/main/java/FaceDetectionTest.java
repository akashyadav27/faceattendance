import org.opencv.core.*;
import org.opencv.videoio.VideoCapture;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.imgproc.Imgproc;
import org.opencv.highgui.HighGui;

public class FaceDetectionTest {

    // 🔹 STEP 1: Load OpenCV native library

    public static void main(String[] args) {

        // 🔹 STEP 2: Open webcam (0 = default camera)
        VideoCapture camera = new VideoCapture(0);

        if (!camera.isOpened()) {
            System.out.println("❌ Camera not accessible");
            return;
        }
        System.out.println("✅ Camera opened");

        // 🔹 STEP 3: Load Haar Cascade model
        CascadeClassifier faceDetector = new CascadeClassifier(
                "C:\\JavaProject\\FaceAttendance\\faceattendance\\src\\main\\resources\\haarcascade_frontalface_default.xml");

        if (faceDetector.empty()) {
            System.out.println("❌ Haar Cascade NOT loaded");
            return;
        }
        System.out.println("✅ Haar Cascade loaded");

        Mat frame = new Mat();

        // 🔹 STEP 4: Read frames continuously
        while (camera.read(frame)) {

            if (frame.empty()) {
                System.out.println("❌ No frame captured");
                break;
            }

            // =================================================
            // 🔹 STEP 7 (YOUR QUESTION) — PREPROCESS FRAME
            // =================================================

            // Convert to grayscale
            Mat gray = new Mat();
            Imgproc.cvtColor(frame, gray, Imgproc.COLOR_BGR2GRAY);

            // Improve contrast
            Imgproc.equalizeHist(gray, gray);

            // =================================================
            // 🔹 STEP 8 — FACE DETECTION
            // =================================================

            MatOfRect faces = new MatOfRect();

            faceDetector.detectMultiScale(
                    gray, // grayscale image
                    faces, // detected faces
                    1.1, // scale factor
                    5, // min neighbors
                    0,
                    new Size(100, 100), // min face size
                    new Size() // max face size
            );

            // 🔹 STEP 9 — DRAW RECTANGLES
            for (Rect rect : faces.toArray()) {
                Imgproc.rectangle(
                        frame,
                        new Point(rect.x, rect.y),
                        new Point(rect.x + rect.width, rect.y + rect.height),
                        new Scalar(0, 255, 0),
                        2);
            }

            // 🔹 STEP 10 — SHOW OUTPUT
            HighGui.imshow("Face Detection - Press ESC to Exit", frame);

            // Exit on ESC key
            if (HighGui.waitKey(1) == 27) {
                break;
            }
        }

        // 🔹 STEP 11 — RELEASE RESOURCES
        camera.release();
        HighGui.destroyAllWindows();
        System.out.println("👋 Program terminated");
    }
}