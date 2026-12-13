package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Pedro Pathing's mecanum drivetrain, but power ramps UP gradually instead of
 * jumping straight to full. Slowing down is never limited, so braking is unchanged.
 *
 * Why: at full power from a stop, the robot jerked hard enough to lift the
 * odometry pods (the small measuring wheels) off the mat, so they missed counts
 * and the robot's position drifted a little more on every lap of the Curve Test.
 *
 * Only forward and strafe (sideways) power are ramped. Turn power is not, so
 * heading correction (keeping the robot pointed the right way) still reacts fast.
 *
 * (Pedro's own maxAccelerationConstraint setting doesn't work for this: from a
 * stop it asks for so little power that the robot never moves.)
 */
public class SmoothStartMecanum extends Mecanum {

    /**
     * How fast power may rise, in power per second. Power goes from 0 to 1
     * (full), so 2.5 means 0 to full in 0.4 seconds. Lower = gentler starts.
     */
    public static double RAMP_UP_PER_SECOND = 2.5;

    private double lastForward = 0;
    private double lastStrafe = 0;
    private long lastTimeNanos = 0;

    public SmoothStartMecanum(HardwareMap hardwareMap, MecanumConfig config) {
        super(hardwareMap, config);
    }

    @Override
    public void applyDrive(DrivePowers powers) {
        long now = System.nanoTime();
        // On the first loop (or after a long pause) assume a normal 20 ms loop.
        double seconds = (lastTimeNanos == 0) ? 0.02 : Math.min((now - lastTimeNanos) / 1e9, 0.1);
        lastTimeNanos = now;
        double maxStep = RAMP_UP_PER_SECOND * seconds;

        lastForward = rampUp(powers.forward(), lastForward, maxStep);
        lastStrafe = rampUp(powers.strafe(), lastStrafe, maxStep);
        super.applyDrive(new DrivePowers(lastForward, lastStrafe, powers.turn()));
    }

    @Override
    public void stop(boolean brake) {
        super.stop(brake);
        // The robot is stopping, so the next start should ramp up from zero.
        lastForward = 0;
        lastStrafe = 0;
        lastTimeNanos = 0;
    }

    /** Limits how fast power grows; lets it shrink (or reach zero) right away. */
    private static double rampUp(double target, double last, double maxStep) {
        if (target * last < 0) {
            last = 0;  // Reversing direction: drop to zero at once, then ramp up.
        }
        if (Math.abs(target) <= Math.abs(last)) {
            return target;  // Slowing down: no limit.
        }
        double step = Math.min(Math.abs(target) - Math.abs(last), maxStep);
        return last + Math.signum(target) * step;
    }
}
