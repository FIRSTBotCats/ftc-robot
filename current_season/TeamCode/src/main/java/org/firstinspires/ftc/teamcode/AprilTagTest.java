package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

/**
 * Shows every AprilTag the webcam can see, with how far away it is and at
 * what angle. A first step toward using tags to find the robot's position.
 *
 *   AprilTag: a square black-and-white marker, like a simple QR code. Each
 *     tag has an ID number. The field has tags at known spots, so seeing one
 *     tells the robot where it is.
 *   VisionPortal: the FTC SDK part that opens the webcam and passes each
 *     camera frame to "processors" that look for things in the picture.
 *   AprilTagProcessor: the processor that finds AprilTags in each frame.
 *   Tag library: the list of tags the SDK knows (ID, name, printed size). The
 *     default is this season's field tags plus a few test tags. A tag that
 *     isn't in the library is still found, but without its size the SDK can't
 *     tell how far away it is.
 *   Tag cluster: new in SDK 12.0. Several tags the library says belong
 *     together are reported as ONE detection, which is steadier than one tag.
 *   TeleOp: a driver-controlled OpMode (robot program).
 *
 * Needs a robot configuration with a webcam named "Logitech Cam": either
 * "2026-2027 Java Bot Config" on the robot, or "2026 Webcam Test" on the
 * second Control Hub (see docs/robot-hardware.md). It uses no motors, so it is
 * safe to run with the robot on the bench.
 *
 * How to test:
 *   1. Press INIT. On the Driver Station, open the menu and choose
 *      "Camera Stream" to see what the webcam sees.
 *   2. Press START and hold a tag in front of the camera.
 *   3. Check the numbers: move the tag closer/farther (Range should change),
 *      left/right (Bearing), and turn it (Yaw). Measure with a tape
 *      measure to see how accurate Range is.
 */
@TeleOp(name = "AprilTag Test", group = "Test")
public class AprilTagTest extends LinearOpMode {

    // Must match the webcam's name in the robot configuration.
    private static final String WEBCAM_NAME = "Logitech Cam";

    private VisionPortal visionPortal;
    private AprilTagProcessor aprilTag;

    @Override
    public void runOpMode() {
        // The defaults are fine for a first test: this season's tag library,
        // distances in inches, angles in degrees.
        aprilTag = new AprilTagProcessor.Builder().build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, WEBCAM_NAME))
                .addProcessor(aprilTag)
                .build();

        telemetry.addLine("Ready. Open Camera Stream to aim the webcam, then press START.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            showDetections();

            // The camera sends about 30 frames a second, so checking faster
            // than this only repeats the same answer.
            sleep(20);
        }

        // Release the webcam so the next OpMode can use it.
        visionPortal.close();
    }

    private void showDetections() {
        List<AprilTagDetection> detections = aprilTag.getDetections();

        telemetry.addData("Camera", visionPortal.getCameraState());
        telemetry.addData("Tags seen", detections.size());

        for (AprilTagDetection detection : detections) {
            telemetry.addLine();
            if (detection instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection tag = (AprilTagSingleDetection) detection;
                if (tag.metadata != null) {
                    telemetry.addLine(String.format("ID %d  %s", tag.id, tag.metadata.name));
                    showPose(detection);
                } else {
                    // Not in the tag library, so we know where it is in the
                    // picture but not how far away.
                    telemetry.addLine(String.format("ID %d  (unknown tag, no distance)", tag.id));
                    telemetry.addData("Center", "%.0f, %.0f pixels", tag.center.x, tag.center.y);
                }
            } else {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
                telemetry.addLine(String.format("Cluster  %s  (%d%% of its tags seen)",
                        cluster.metadata.name, cluster.percentClusterFound));
                showPose(detection);
            }
        }

        telemetry.update();
    }

    // ftcPose is measured from the CAMERA, not the robot's center.
    //   Range:   straight-line distance to the tag
    //   Bearing: how far left (+) or right (-) of straight ahead the tag is
    //   Yaw:     how much the tag is turned away from facing the camera
    private void showPose(AprilTagDetection detection) {
        telemetry.addData("Range", "%.1f in", detection.ftcPose.range);
        telemetry.addData("Bearing", "%.1f deg", detection.ftcPose.bearing);
        telemetry.addData("Yaw", "%.1f deg", detection.ftcPose.yaw);
        telemetry.addData("X / Y / Z", "%.1f / %.1f / %.1f in (right / forward / up)",
                detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z);
    }
}
