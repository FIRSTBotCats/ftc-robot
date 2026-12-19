package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.config.Configuration;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.Encoder;
import com.pedropathing.revhub.localizers.RevHubIMU;
import com.pedropathing.revhub.localizers.TwoWheelConfig;
import com.pedropathing.revhub.localizers.TwoWheelLocalizer;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Robot measurements for Pedro Pathing, the path-following library we use
 * for Autonomous.
 *
 * Terms:
 *   AutoTune: a webpage the robot serves (http://192.168.43.1:10158, or
 *     http://localhost:10158 over USB) that measures the robot and writes
 *     the values for this file. See current_season/README.md.
 *   Localizer: the code that works out where the robot is on the field, here
 *     from the two odometry pods plus the Control Hub's IMU (its built-in gyro).
 *   Foresight: Pedro's path-following algorithm. Its settings describe how fast
 *     the robot can move and how it brakes.
 *   Follower: the object Autonomous code uses to drive along paths.
 *
 * Pedro measures distance in INCHES and angles in RADIANS. Pedro has no
 * built-in defaults: every value below was measured on our robot with AutoTune.
 * Re-run AutoTune if the drivetrain, pods, or robot weight change a lot.
 *
 * Device names must match "2026-2027 Java Bot Config" (see docs/robot-hardware.md).
 */
public class Constants {

    // The four drive wheels. Same names and directions as subsystems/MecanumDrive.java;
    // AutoTune's "Mecanum" procedure confirmed the directions on 2026-11-20.
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("Front Left Wheel");
        c.backLeftName.set("Back Left Wheel");
        c.frontRightName.set("Front Right Wheel");
        c.backRightName.set("Back Right Wheel");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
        // Hold position when the driver lets go of the sticks (matches our TeleOp's BRAKE).
        c.manualBrakeMode.set(true);
    });

    // Two odometry pods + the Control Hub's IMU (Pedro's "Two Wheel" localizer).
    // The x pod measures forward/back; the y pod measures strafing.
    public static TwoWheelConfig localizerConfig = new TwoWheelConfig(c -> {
        c.xPodName.set("lf");   // back-left pod, forward-facing, Control Hub encoder port 3
        c.yPodName.set("rr");   // back-right pod, sideways, Expansion Hub encoder port 3
        c.imuName.set("imu");
        // The Control Hub is mounted on its side: REV logo facing LEFT, USB ports facing UP.
        c.imu.set(new RevHubIMU(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP)));

        // Measured by AutoTune's "Two Wheel" procedure: forward on 2026-11-20,
        // strafe on 2026-11-29. Inches per encoder count. About 506 counts per
        // inch for both, which matches goBILDA's 4-Bar odometry pods (spec: about 505).
        c.forwardTicksToInches.set(0.001977436636992014);
        c.strafeTicksToInches.set(0.0019774695932648456);
        // Where each pod is, in inches from the robot's center of rotation:
        // the forward pod is 6.2 in to the LEFT (measured by hand on 2026-11-29, same
        // as AutoTune on 2026-11-20), the sideways pod 7.2 in BEHIND ("Two Wheel" on
        // 2026-11-29). (The spin must be 180 degrees COUNTERCLOCKWISE, in place;
        // spinning clockwise flips both signs.)
        c.xPodOffset.set(6.2);
        c.yPodOffset.set(-7.24905377502411);
        // Both FORWARD in Pedro's coordinates, where +y points LEFT. (OdometryPodTest
        // saw the sideways pod count down moving right; that's the same thing.)
        c.xPodDirection.set(Encoder.FORWARD);
        c.yPodDirection.set(Encoder.FORWARD);
    });

    // How the robot moves and brakes, measured by AutoTune's "Foresight" procedure
    // on 2026-11-20. Speeds are in inches per second.
    // If the robot wiggles or shakes while following a path, try lowering
    // headingFeedback (turning correction) and the "Lateral" (sideways)
    // controllers first: ours came out about 3-4x higher than Pedro's example.
    private static final Configuration<ForesightConfig> MEASURED_FORESIGHT = c -> {
        Controller primaryTranslationalForward = Controller.proportional(0.2921471699641384);
        Controller secondaryTranslationalForward = Controller.proportional(0.10794057298559673);
        Controller primaryTranslationalLateral = Controller.proportional(1.1507701949881464);
        Controller secondaryTranslationalLateral = Controller.proportional(0.42517883790219485);

        c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
        c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

        c.coast.set(Controller.proportionalFeedforward(0.016146675606776392));
        c.brake.set(Controller.proportionalFeedforward(0.013724674265759932));

        // Lowered by hand on 2026-11-29 to reduce jitter (AutoTune measured 15.08).
        c.headingFeedback.set(Controller.proportional(4.0));
        c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04855179866887211, 0.0033453057787554367));

        c.linearBrakeCoefficients.set(Matrix.diag(0.06548313375859173, 0.059461349772056755));
        c.quadraticBrakeCoefficients.set(Matrix.diag(0.001344351968330149, 0.0012091657765821663));

        // About 61 in/s (3.5 mph) forward and 49 in/s strafing at full power.
        c.maxAchievableForwardVelocity.set(61.36931016362397);
        c.maxAchievableStrafeVelocity.set(49.29670937450835);
        c.naturalForwardDeceleration.set(30.88193075951379);
        c.naturalStrafeDeceleration.set(64.84657026902705);
    };
    public static ForesightConfig foresightConfig = new ForesightConfig(MEASURED_FORESIGHT);

    /**
     * Creates the Follower: the object an Autonomous OpMode uses to drive along paths.
     * Call this once in init, then call follower.update() every loop.
     */
    public static Follower create(HardwareMap hardwareMap) {
        return new Follower(
                new TwoWheelLocalizer(hardwareMap, localizerConfig),
                new Mecanum(hardwareMap, drivetrainConfig),
                new Foresight(foresightConfig));
    }

    /**
     * Same as create(), but the robot never drives faster than maxPathSpeed
     * (inches per second) along a path. Full speed is about 61 in/s forward.
     * Each call makes its own settings, so other OpModes keep full speed.
     */
    public static Follower create(HardwareMap hardwareMap, double maxPathSpeed) {
        ForesightConfig slowerConfig = new ForesightConfig(c -> {
            MEASURED_FORESIGHT.configure(c);
            c.maxPathSpeed.set(maxPathSpeed);
        });
        return new Follower(
                new TwoWheelLocalizer(hardwareMap, localizerConfig),
                new Mecanum(hardwareMap, drivetrainConfig),
                new Foresight(slowerConfig));
    }
}
