package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * The loader arm on the right side of the robot (by Eli L., from PR #40).
 *
 * It's a regular (position) servo: setPosition(0.60) moves it to 60% of its
 * range and holds it there, unlike a continuous-rotation servo, which spins.
 * Gamepad X alternates it between two positions.
 */
public class LoaderArm {

    // Must match "2026-2027 Java Bot Config" (Expansion Hub servo port 0, type Servo).
    private static final String SERVO_NAME = "Right Arm Servo";

    private static final double FIRST_POSITION = 0.60;
    private static final double SECOND_POSITION = 0.95;

    private final Servo servo;
    // Not set until the first toggle, so the arm doesn't move during Init.
    // Like the original Blocks code, the first press goes to FIRST_POSITION.
    private double target = Double.NaN;

    public LoaderArm(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, SERVO_NAME);
    }

    /** First press: FIRST_POSITION. After that, alternates between the two positions. */
    public void toggle() {
        target = (target == FIRST_POSITION) ? SECOND_POSITION : FIRST_POSITION;
        servo.setPosition(target);
    }

    public void addTelemetry(Telemetry telemetry) {
        if (!Double.isNaN(target)) {
            telemetry.addData("Loader arm", target);
        }
    }
}
