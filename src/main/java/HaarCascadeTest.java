import org.opencv.core.Core;
import org.opencv.objdetect.CascadeClassifier;

public class HaarCascadeTest {

    public static void main(String[] args) {

        String haarPath = "C:\\JavaProject\\FaceAttendance\\faceattendance\\src\\main\\resources\\haarcascade_frontalface_default.xml";

        CascadeClassifier detector = new CascadeClassifier(haarPath);

        if (detector.empty()) {
            System.out.println("❌ Haar Cascade NOT loaded");
        } else {
            System.out.println("✅ Haar Cascade loaded successfully");
        }
    }
}