package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * The "Middle Stage" servo that pushes a game piece up into the launcher,
 * plus the agitation cam servo, which turns about 140 degrees clockwise each feed.
 *
 * feed() pushes and starts the agitation cam. update() stops the agitation cam
 * after AGITATION_CAM_TURN_SECONDS, and brings the Middle Stage back
 * after FEED_SECONDS. The OpMode must call update() every loop.
 *
 * The agitation cam servo (a REV Smart Robot Servo, REV-41-1097) is set to
 * continuous rotation: setPower() makes it spin like a small motor, but it
 * can't tell where it is. So "140 degrees" means "spin for a set time", and
 * the angle can drift a little over many presses.
 */
public class Feeder {

    private static final String SERVO_NAME = "Middle Stage";
    // Control Hub servo port 0, set up as a Continuous Rotation Servo in
    // "2026-2027 Java Bot Config". (It used to be "Left Intake Servo".)
    private static final String AGITATION_CAM_SERVO_NAME = "Agitation Cam Servo";

    private static final double REST_POSITION = 0.6;
    private static final double FEED_POSITION = 0.85;

    // How long to hold the servo in the feed position.
    private static final double FEED_SECONDS = 2.0;

    // Negative is clockwise for this servo (checked on the robot 2026-12-18).
    private static final double AGITATION_CAM_CLOCKWISE_POWER = -1.0;

    // How long to spin each feed, at full power. On 2026-12-18 it turned about
    // 1.7 turns (610 degrees) in 2 seconds, so we tried 0.46 seconds for about
    // 140 degrees. That turned too little, so this is 70% longer.
    // Turns too far: lower this. Too short: raise it.
    private static final double AGITATION_CAM_TURN_SECONDS = 0.78;

    private final Servo servo;
    private final CRServo agitationCamServo;
    private final ElapsedTime feedTimer = new ElapsedTime();
    private boolean feeding = false;
    private final ElapsedTime agitationCamTimer = new ElapsedTime();
    private boolean agitationCamTurning = false;

    public Feeder(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, SERVO_NAME);
        agitationCamServo = hardwareMap.get(CRServo.class, AGITATION_CAM_SERVO_NAME);
        // Don't move the servo here: TeleOp didn't move it during init in Blocks.
        // Autonomous calls rest() itself.
    }

    public void rest() {
        servo.setPosition(REST_POSITION);
        feeding = false;
        stopAgitationCam();
    }

    private void stopAgitationCam() {
        agitationCamServo.setPower(0);
        agitationCamTurning = false;
    }

    /**
     * Push a game piece into the launcher and turn the agitation cam about
     * 140 degrees. Pressing again restarts both timers.
     */
    public void feed() {
        servo.setPosition(FEED_POSITION);
        feedTimer.reset();
        feeding = true;
        agitationCamServo.setPower(AGITATION_CAM_CLOCKWISE_POWER);
        agitationCamTimer.reset();
        agitationCamTurning = true;
    }

    /** Call once per loop so the servos stop and return on time. */
    public void update() {
        if (agitationCamTurning && agitationCamTimer.seconds() >= AGITATION_CAM_TURN_SECONDS) {
            stopAgitationCam();
        }
        if (feeding && feedTimer.seconds() >= FEED_SECONDS) {
            rest();
        }
    }

    public boolean isFeeding() {
        return feeding;
    }

    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Feeder", feeding ? "Feeding" : "Rest");
    }
}
