package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;
import org.firstinspires.ftc.teamcode.subsystems.LoaderArm;
import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.PushGuard;

/**
 * Java port of the 2026-11-15 qualifiers Blocks TeleOp.
 *
 * This file is only the "driver controls": it maps gamepad buttons to the
 * subsystems. The details of how each mechanism works are in its own
 * class in the subsystems folder.
 *
 * Controls (gamepad 1):
 *   Left stick       drive forward/back and strafe
 *   Right stick X    turn
 *   D-pad            slow nudge (half speed) forward/back/left/right
 *   Hold Y + D-pad up / down
 *                    launcher speed: +20 / -20 ticks per second, instead of
 *                    nudging. The Driver Station shows "Velocity: actual / target".
 *   Right bumper     toggle slow mode
 *   Left bumper      push guard on / off (starts OFF). When it's on and you let go
 *                    of the sticks, the robot drives back if it gets pushed. The
 *                    gamepad rumbles when that starts. Moving a stick takes over.
 *   Right trigger    launcher: stop / spin, alternating
 *   B                feed one game piece into the launcher, and turn the
 *                    agitation cam clockwise for a set time (see Feeder.java)
 *   X                loader arm: alternate positions (0.60 and 0.95)
 *   Left trigger     intake: run / stop, alternating
 *
 * Controls (gamepad 2, optional):
 *   D-pad up / down  launcher speed: +20 / -20 ticks per second
 *
 * The launcher speed goes back to the starting value
 * (Launcher.SHOOTING_VELOCITY) each time the OpMode starts.
 *
 * Every toggle button keeps its OWN on/off memory, exactly like the Blocks
 * version, so each button does what the driver is used to.
 */
@TeleOp(name = CompetitionTeleOp.NAME, group = "Competition")
public class CompetitionTeleOp extends LinearOpMode {

    // CompetitionAuto uses this name to start this TeleOp automatically when auto ends.
    public static final String NAME = "Qualifiers TeleOp (Java)";

    // D-pad driving speed, for small precise moves.
    private static final double DPAD_SPEED = 0.5;

    @Override
    public void runOpMode() {
        MecanumDrive drive = new MecanumDrive(hardwareMap);
        PushGuard pushGuard = new PushGuard(hardwareMap, drive);
        Launcher launcher = new Launcher(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Feeder feeder = new Feeder(hardwareMap);
        LoaderArm loaderArm = new LoaderArm(hardwareMap);

        // Each toggle button's own memory. These match the Blocks variables
        // named in the comments, including their starting values.
        boolean spinButtonOn = true;     // Blocks "RightTrigger": starts on, because the launcher spins up at start
        boolean intakeButtonOn = false;  // Blocks "LeftTrigger"
        // Launcher reverse (A) and intake eject (left bumper) were removed on
        // 2026-12-18: A got pressed by accident, and a physical blocker now
        // keeps big balls from getting stuck in the intake. Launcher.reverse()
        // and Intake.eject() still exist if a button is wanted again.

        telemetry.addLine("Ready");
        telemetry.update();

        waitForStart();
        if (!opModeIsActive()) {
            return;
        }

        // Start the flywheel right away so it's at speed for the first shot.
        launcher.spinUp();

        while (opModeIsActive()) {
            // ---- Driving ----
            double forward = -gamepad1.left_stick_y; // pushing the stick forward gives a negative y
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            // While Y is held, the D-pad adjusts launcher speed instead of driving.
            boolean adjustingLauncherSpeed = gamepad1.y;
            if (!adjustingLauncherSpeed) {
                if (gamepad1.dpad_up) {
                    forward = DPAD_SPEED;
                }
                if (gamepad1.dpad_down) {
                    forward = -DPAD_SPEED;
                }
                if (gamepad1.dpad_left) {
                    strafe = -DPAD_SPEED;
                }
                if (gamepad1.dpad_right) {
                    strafe = DPAD_SPEED;
                }
            }

            if (gamepad1.rightBumperWasPressed()) {
                drive.toggleSlowMode();
            }
            if (gamepad1.leftBumperWasPressed()) {
                pushGuard.toggle();
            }
            // Drives normally, unless the guard is on and we're being pushed.
            pushGuard.drive(forward, strafe, turn);
            if (pushGuard.pushJustStarted()) {
                gamepad1.rumble(200);
            }

            // ---- Launcher ----
            if (gamepad1.rightTriggerWasPressed()) {
                spinButtonOn = !spinButtonOn;
                if (spinButtonOn) {
                    launcher.spinUp();
                } else {
                    launcher.stop();
                }
            }
            // Read every "was pressed" each loop, even when Y isn't held. Each one
            // remembers a press until it's read, so skipping it would let an
            // earlier driving nudge change the speed the next time Y is held.
            boolean speedUpPressed = gamepad1.dpadUpWasPressed();
            boolean speedDownPressed = gamepad1.dpadDownWasPressed();
            boolean partnerSpeedUpPressed = gamepad2.dpadUpWasPressed();
            boolean partnerSpeedDownPressed = gamepad2.dpadDownWasPressed();
            if ((adjustingLauncherSpeed && speedUpPressed) || partnerSpeedUpPressed) {
                launcher.increaseSpeed();
            }
            if ((adjustingLauncherSpeed && speedDownPressed) || partnerSpeedDownPressed) {
                launcher.decreaseSpeed();
            }

            // ---- Feeder ----
            if (gamepad1.bWasPressed()) {
                feeder.feed();
            }
            feeder.update();

            // ---- Loader arm ----
            if (gamepad1.xWasPressed()) {
                loaderArm.toggle();
            }

            // ---- Intake ----
            if (gamepad1.leftTriggerWasPressed()) {
                intakeButtonOn = !intakeButtonOn;
                if (intakeButtonOn) {
                    intake.intake();
                } else {
                    intake.stop();
                }
            }

            // ---- Driver Station display ----
            drive.addTelemetry(telemetry);
            pushGuard.addTelemetry(telemetry);
            launcher.addTelemetry(telemetry);
            feeder.addTelemetry(telemetry);
            intake.addTelemetry(telemetry);
            loaderArm.addTelemetry(telemetry);
            telemetry.update();
        }
    }
}
