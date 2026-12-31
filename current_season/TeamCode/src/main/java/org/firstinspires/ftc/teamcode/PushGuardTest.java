package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.PushGuard;

/**
 * Tests and tunes the push guard (PushGuard.java) without the rest of the robot.
 * An OpMode is one program the robot can run. This one is a TeleOp, so you can drive.
 *
 * SAFETY: when the guard is on, the robot moves BY ITSELF. Push it with a piece
 * of wood or another robot, never your hands or feet. Keep a thumb on Stop.
 *
 * Do these in order. The guard starts OFF.
 *   1. Position (guard OFF). Drive forward: x goes up. Strafe left: y goes up.
 *      Then spin in place one full turn: x and y should end within about 1 inch
 *      of where they started. Don't go on until this works, because wrong
 *      directions make the robot run AWAY from its spot.
 *   2. Guard ON, with at least 4 feet of clear floor on every side. Nudge the
 *      robot 2 inches with the wood and let go. It should come back and stop.
 *      If it runs away instead, press Stop and go back to step 1. If it wobbles,
 *      lower POWER_PER_INCH. Repeat sideways, turned, and facing another way.
 *   3. Current. Turn the guard OFF and hold A: the robot drives forward gently.
 *      Write down "Highest amps" in the open, then again against a wall (X
 *      clears it). Set CONTACT_AMPS halfway between the two.
 *   4. Have another robot push ours for less than 3 seconds.
 * All the tuning numbers are at the top of PushGuardLogic.java.
 *
 * Buttons: left bumper = guard on/off, A (hold) = current test, X = clear highest amps
 */
@TeleOp(name = "Push Guard Test", group = "Test")
public class PushGuardTest extends LinearOpMode {

    private static final double DRIVE_SPEED = 0.4;
    // Same as GENTLE_POWER in PushGuardLogic, so the amps match a real push back.
    private static final double CURRENT_TEST_POWER = 0.35;
    // Starting to move uses extra current, so don't count the first moment.
    private static final double IGNORE_START_SECONDS = 0.4;

    @Override
    public void runOpMode() {
        MecanumDrive drive = new MecanumDrive(hardwareMap);
        PushGuard pushGuard = new PushGuard(hardwareMap, drive);
        double highestAmps = 0;
        double currentTestStart = 0;

        telemetry.addLine("Ready. Read the steps at the top of PushGuardTest.java first.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.leftBumperWasPressed()) {
                pushGuard.toggle();
            }
            if (gamepad1.xWasPressed()) {
                highestAmps = 0;
            }
            if (gamepad1.aWasPressed()) {
                currentTestStart = getRuntime();
            }

            double amps = drive.getTotalCurrentAmps();
            if (gamepad1.a) {
                // push() sets power the same way the guard does.
                drive.push(CURRENT_TEST_POWER, 0, 0);
                if (getRuntime() - currentTestStart > IGNORE_START_SECONDS) {
                    highestAmps = Math.max(highestAmps, amps);
                }
            } else {
                pushGuard.drive(
                        -gamepad1.left_stick_y * DRIVE_SPEED,
                        gamepad1.left_stick_x * DRIVE_SPEED,
                        gamepad1.right_stick_x * DRIVE_SPEED);
            }
            if (pushGuard.pushJustStarted()) {
                gamepad1.rumble(200);
            }

            pushGuard.addTelemetry(telemetry);
            pushGuard.addTuningTelemetry(telemetry);
            telemetry.addData("Drive amps", "%.1f", amps);
            telemetry.addData("Highest amps (hold A)", "%.1f", highestAmps);
            telemetry.update();
        }
    }
}
