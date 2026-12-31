package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Push guard: when the driver isn't driving and another robot pushes us, drive
 * back to where we were.
 *
 * This file reads the sensors and runs the wheels. The decisions (what counts
 * as a push, how hard to push back, when to give up) and all the tuning numbers
 * are in PushGuardLogic.java.
 *
 * Sensors:
 *   Odometry pods: two small unpowered wheels that measure how far the robot
 *     moved, even if the drive wheels are locked or slipping.
 *   IMU (Inertial Measurement Unit): the Control Hub's built-in gyroscope, for
 *     which way the robot is facing.
 *   Drive motor current (amps): how hard the motors are working.
 *
 * Use drive() here INSTEAD of MecanumDrive.drive(), once per loop.
 * Only for TeleOp (driver-controlled programs): in Autonomous, Pedro Pathing (our
 * path-following library) already controls the wheels.
 */
public class PushGuard {

    // Same names as pedro/Constants.java and docs/robot-hardware.md.
    private static final String FORWARD_POD_NAME = "lf";
    private static final String SIDEWAYS_POD_NAME = "rr";
    private static final String IMU_NAME = "imu";

    // Sticks don't always spring back to exactly 0, so ignore tiny values.
    private static final double STICK_DEADBAND = 0.05;

    // From AutoTune (Pedro's measuring tool), so there's only one copy to update.
    private final double forwardInchesPerCount = Constants.localizerConfig.forwardTicksToInches.get();
    private final double sidewaysInchesPerCount = Constants.localizerConfig.strafeTicksToInches.get();
    private final double forwardPodInchesLeft = Constants.localizerConfig.xPodOffset.get();
    private final double sidewaysPodInchesForward = Constants.localizerConfig.yPodOffset.get();

    private final MecanumDrive drive;
    private final DcMotor forwardPod;
    private final DcMotor sidewaysPod;
    private final IMU imu;
    private final PushGuardLogic logic = new PushGuardLogic();
    private final ElapsedTime loopTimer = new ElapsedTime();

    private int lastForwardCount;
    private int lastSidewaysCount;
    private double lastHeading;
    private double x = 0;
    private double y = 0;
    private double driveAmps = 0;
    private boolean pushJustStarted = false;

    public PushGuard(HardwareMap hardwareMap, MecanumDrive drive) {
        this.drive = drive;

        // The pods plug into motor ENCODER ports, so the SDK reads them as
        // "motors". Never set power on them.
        forwardPod = hardwareMap.get(DcMotor.class, FORWARD_POD_NAME);
        sidewaysPod = hardwareMap.get(DcMotor.class, SIDEWAYS_POD_NAME);
        for (DcMotor pod : new DcMotor[] {forwardPod, sidewaysPod}) {
            pod.setDirection(DcMotorSimple.Direction.FORWARD);
            pod.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        // The Control Hub is on its side: REV logo facing LEFT, USB ports facing UP.
        imu = hardwareMap.get(IMU.class, IMU_NAME);
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.LEFT,
                RevHubOrientationOnRobot.UsbFacingDirection.UP)));

        lastForwardCount = forwardPod.getCurrentPosition();
        lastSidewaysCount = sidewaysPod.getCurrentPosition();
        lastHeading = readHeading();
    }

    public void toggle() {
        logic.setEnabled(!logic.isEnabled());
    }

    /**
     * Drive the robot, and push back if we get pushed while all three are 0.
     * Same inputs as MecanumDrive.drive().
     */
    public void drive(double forward, double strafe, double turn) {
        double seconds = loopTimer.seconds();
        loopTimer.reset();
        updatePosition();

        // Reading current takes extra time each loop, so only do it when it's needed.
        boolean wasPushingBack = logic.getState() == PushGuardLogic.State.PUSHING_BACK;
        driveAmps = wasPushingBack ? drive.getTotalCurrentAmps() : 0;

        boolean driverActive = Math.abs(forward) > STICK_DEADBAND
                || Math.abs(strafe) > STICK_DEADBAND
                || Math.abs(turn) > STICK_DEADBAND;
        logic.update(seconds, driverActive, x, y, lastHeading, driveAmps);

        boolean pushingBack = logic.getState() == PushGuardLogic.State.PUSHING_BACK;
        pushJustStarted = pushingBack && !wasPushingBack;
        if (pushingBack) {
            drive.push(logic.getForwardPower(), logic.getStrafePower(), logic.getTurnPower());
        } else {
            drive.drive(forward, strafe, turn);
        }
    }

    /** Adds this loop's small movement to x and y. */
    private void updatePosition() {
        int forwardCount = forwardPod.getCurrentPosition();
        int sidewaysCount = sidewaysPod.getCurrentPosition();
        double heading = readHeading();

        double turned = PushGuardLogic.wrapAngle(heading - lastHeading);
        // Turning in place also rolls the pods, because they aren't at the robot's
        // center. Take that part out, so only real movement is left.
        double movedForward = (forwardCount - lastForwardCount) * forwardInchesPerCount
                + turned * forwardPodInchesLeft;
        double movedLeft = (sidewaysCount - lastSidewaysCount) * sidewaysInchesPerCount
                - turned * sidewaysPodInchesForward;

        // Turn "forward and left" into field directions, using the heading
        // halfway through the movement.
        double middleHeading = lastHeading + turned / 2;
        x += movedForward * Math.cos(middleHeading) - movedLeft * Math.sin(middleHeading);
        y += movedForward * Math.sin(middleHeading) + movedLeft * Math.cos(middleHeading);

        lastForwardCount = forwardCount;
        lastSidewaysCount = sidewaysCount;
        lastHeading = heading;
    }

    private double readHeading() {
        return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
    }

    /** True for one loop when a push is first noticed. The OpMode uses it to rumble the gamepad. */
    public boolean pushJustStarted() {
        return pushJustStarted;
    }

    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Push guard", "%s%s", logic.getState(),
                logic.isContact() ? " (robot in the way)" : "");
        telemetry.addData("Pushed", "%.1f in, %.0f deg",
                logic.getDistanceFromAnchor(), logic.getDegreesFromAnchor());
    }

    /** Extra numbers for tuning, used by PushGuardTest. */
    public void addTuningTelemetry(Telemetry telemetry) {
        telemetry.addData("Position", "x %.1f in, y %.1f in, heading %.0f deg",
                x, y, Math.toDegrees(lastHeading));
        telemetry.addData("Push power", "forward %.2f, strafe %.2f, turn %.2f",
                logic.getForwardPower(), logic.getStrafePower(), logic.getTurnPower());
    }
}
