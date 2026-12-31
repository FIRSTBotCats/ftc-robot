package org.firstinspires.ftc.teamcode.subsystems;

/**
 * The "brain" of the push guard: decides when the robot has been pushed, and
 * how hard to push back. It only does math. It never touches a motor or sensor
 * (PushGuard.java does that), so it can be tested without the robot.
 *
 * How it decides:
 *   1. The driver lets go of the sticks. Wait for the robot to stop (SETTLING),
 *      then remember this spot. We call it the "anchor".
 *   2. The odometry pods say the robot left the anchor, but the driver didn't
 *      move it. So something pushed it. Drive back to the anchor (PUSHING_BACK).
 *   3. While driving back, check motor current (amps: how hard the motors are
 *      working). High current + not getting closer = another robot is in the way,
 *      so push harder. Low current = nothing in the way, so return gently.
 *
 * Why not detect the push with current? A parked robot's motors aren't trying
 * to do anything, so their current can't be trusted to show a push. The pods
 * roll on the floor by themselves, so they always notice.
 *
 * Directions: x, y and heading are measured from where the robot was at Init.
 * x = forward, y = LEFT, heading = counterclockwise, like Pedro Pathing.
 * Distances are inches, angles are radians unless the name says degrees.
 */
public class PushGuardLogic {

    public enum State {
        OFF,           // guard is switched off
        DRIVING,       // the driver is using the sticks, so the guard stays out of the way
        SETTLING,      // sticks released, waiting for the robot to stop
        GUARDING,      // parked at the anchor, watching for a push
        PUSHING_BACK,  // pushed off the anchor, driving back to it
        GAVE_UP        // couldn't win, so brakes only until the driver moves a stick
    }

    // ---- When do we call it a push? ----
    // Too small: the robot twitches by itself. Too big: we lose more ground first.
    private static final double PUSHED_INCHES = 1.0;
    private static final double PUSHED_DEGREES = 5.0;
    // Close enough to the anchor to stop pushing. Must be smaller than the two
    // numbers above, or the robot would flick between pushing and stopping.
    private static final double BACK_INCHES = 0.5;
    private static final double BACK_DEGREES = 2.5;

    // ---- Remembering the anchor ----
    // Slower than this counts as stopped (inches per second, degrees per second).
    private static final double STOPPED_SPEED = 2.0;
    private static final double STOPPED_TURN_SPEED = 10.0;
    // If we're shoved right after letting go, we never "stop". Set the anchor anyway.
    private static final double SETTLE_TIMEOUT_SECONDS = 0.6;

    // ---- How hard to push back (motor power, 0 to 1) ----
    private static final double POWER_PER_INCH = 0.15;
    private static final double POWER_PER_DEGREE = 0.02;
    // Against a steady push, the power above can balance out a few inches short of
    // the anchor. So while we're stuck, keep adding a bit more (power per second).
    // Once we're moving back, take it away faster so we don't fly past.
    private static final double STUCK_POWER_RATE = 0.8;
    private static final double UNSTUCK_POWER_RATE = 3.0;
    // Takes away power when already moving fast, so we don't fly past the anchor.
    private static final double POWER_PER_INCH_PER_SECOND = 0.012;
    private static final double POWER_PER_DEGREE_PER_SECOND = 0.0015;
    // Most power with nothing in the way, and with another robot in the way.
    // More isn't always better: spinning wheels grip LESS than rolling ones.
    private static final double GENTLE_POWER = 0.35;
    private static final double CONTACT_POWER = 0.70;
    private static final double MAX_TURN_POWER = 0.35;

    // ---- Current (amps, all four drive motors added together) ----
    // Starting guess, the same as WALL_CURRENT_AMPS in the Shoot&Park auto.
    // Measure it with "Push Guard Test", a test program on the Driver Station.
    private static final double CONTACT_AMPS = 8.0;
    private static final double CONTACT_CONFIRM_SECONDS = 0.15;
    // Getting closer to the anchor faster than this means nothing is stopping us.
    private static final double BLOCKED_SPEED = 3.0;
    // Above this, ease off. The robot's main fuse is 20 A and the launcher needs some.
    private static final double MAX_AMPS = 15.0;
    // How fast the power limit goes down and up, in power per second.
    private static final double EASE_OFF_RATE = 3.0;
    private static final double RAMP_UP_RATE = 2.0;
    private static final double MIN_POWER_LIMIT = 0.15;

    // ---- When to stop trying ----
    // Rule G421: holding an opponent so it can't move for more than 3 seconds is a
    // PIN, and a major foul. 2 seconds leaves room for the driver to react.
    // It also saves the motors and battery.
    private static final double GIVE_UP_SECONDS = 2.0;
    // The 2 seconds only start over after this long with no push.
    private static final double CALM_SECONDS = 1.0;
    // Pushed this far? Don't charge back across the field (or a pod is unplugged).
    private static final double GIVE_UP_INCHES = 18.0;

    private State state = State.OFF;
    private double secondsInState = 0;

    private double anchorX, anchorY, anchorHeading;
    private double lastX, lastY, lastHeading;
    private double speedX, speedY, turnSpeed;
    private boolean hasLastPosition = false;

    private double distanceFromAnchor = 0;
    private double degreesFromAnchor = 0;
    private double pushingSeconds = 0;
    private double highCurrentSeconds = 0;
    private boolean contact = false;
    private double powerLimit = GENTLE_POWER;
    private double stuckPower = 0;

    private double forwardPower, strafePower, turnPower;

    public void setEnabled(boolean enabled) {
        changeState(enabled ? State.DRIVING : State.OFF);
    }

    public boolean isEnabled() {
        return state != State.OFF;
    }

    /**
     * Call once per loop.
     *
     * @param seconds      time since the last call
     * @param driverActive true if the driver is touching the sticks or D-pad
     * @param driveAmps    total current of the four drive motors (only used while pushing back)
     */
    public void update(double seconds, boolean driverActive,
                       double x, double y, double heading, double driveAmps) {
        measureSpeed(seconds, x, y, heading);
        forwardPower = 0;
        strafePower = 0;
        turnPower = 0;
        secondsInState += seconds;

        if (state == State.OFF) {
            return;
        }
        // The driver always wins, in every state.
        if (driverActive) {
            changeState(State.DRIVING);
            pushingSeconds = 0;
            return;
        }

        double errorX = anchorX - x;
        double errorY = anchorY - y;
        double errorHeading = wrapAngle(anchorHeading - heading);

        switch (state) {
            case DRIVING:
                changeState(State.SETTLING);
                break;

            case SETTLING:
                boolean stopped = Math.hypot(speedX, speedY) < STOPPED_SPEED
                        && Math.abs(Math.toDegrees(turnSpeed)) < STOPPED_TURN_SPEED;
                if (stopped || secondsInState >= SETTLE_TIMEOUT_SECONDS) {
                    anchorX = x;
                    anchorY = y;
                    anchorHeading = heading;
                    distanceFromAnchor = 0;
                    degreesFromAnchor = 0;
                    changeState(State.GUARDING);
                }
                break;

            case GUARDING:
                measureDistance(errorX, errorY, errorHeading);
                if (secondsInState >= CALM_SECONDS) {
                    pushingSeconds = 0;
                }
                if (distanceFromAnchor > PUSHED_INCHES || degreesFromAnchor > PUSHED_DEGREES) {
                    contact = false;
                    highCurrentSeconds = 0;
                    powerLimit = GENTLE_POWER;
                    stuckPower = 0;
                    changeState(State.PUSHING_BACK);
                }
                break;

            case PUSHING_BACK:
                measureDistance(errorX, errorY, errorHeading);
                pushingSeconds += seconds;
                if (pushingSeconds >= GIVE_UP_SECONDS || distanceFromAnchor > GIVE_UP_INCHES) {
                    changeState(State.GAVE_UP);
                } else if (distanceFromAnchor < BACK_INCHES && degreesFromAnchor < BACK_DEGREES) {
                    changeState(State.GUARDING);
                } else {
                    updatePowerLimit(seconds, driveAmps, errorX, errorY);
                    pushTowardAnchor(errorX, errorY, errorHeading, heading);
                }
                break;

            default:  // GAVE_UP: brakes only, until the driver moves a stick
                measureDistance(errorX, errorY, errorHeading);
                break;
        }
    }

    private void measureSpeed(double seconds, double x, double y, double heading) {
        if (hasLastPosition && seconds > 0) {
            // Blend with the old value, because one loop's reading is jumpy.
            double blend = 0.4;
            speedX += blend * ((x - lastX) / seconds - speedX);
            speedY += blend * ((y - lastY) / seconds - speedY);
            turnSpeed += blend * (wrapAngle(heading - lastHeading) / seconds - turnSpeed);
        }
        lastX = x;
        lastY = y;
        lastHeading = heading;
        hasLastPosition = true;
    }

    private void measureDistance(double errorX, double errorY, double errorHeading) {
        distanceFromAnchor = Math.hypot(errorX, errorY);
        degreesFromAnchor = Math.abs(Math.toDegrees(errorHeading));
    }

    /** Works out how much power we're allowed: more if another robot is in the way, less if the fuse is at risk. */
    private void updatePowerLimit(double seconds, double driveAmps, double errorX, double errorY) {
        // How fast we're getting closer to the anchor. Negative = still being pushed away.
        double returnSpeed = distanceFromAnchor > 0
                ? (speedX * errorX + speedY * errorY) / distanceFromAnchor : 0;

        if (returnSpeed < BLOCKED_SPEED && distanceFromAnchor > BACK_INCHES) {
            stuckPower = Math.min(CONTACT_POWER, stuckPower + STUCK_POWER_RATE * seconds);
        } else {
            stuckPower = Math.max(0, stuckPower - UNSTUCK_POWER_RATE * seconds);
        }

        // Starting to move also uses extra current, so it must stay high for a moment.
        boolean blocked = driveAmps >= CONTACT_AMPS && returnSpeed < BLOCKED_SPEED;
        highCurrentSeconds = blocked ? highCurrentSeconds + seconds : 0;
        if (highCurrentSeconds >= CONTACT_CONFIRM_SECONDS) {
            contact = true;
        }

        if (driveAmps > MAX_AMPS) {
            powerLimit = Math.max(MIN_POWER_LIMIT, powerLimit - EASE_OFF_RATE * seconds);
        } else {
            double highestAllowed = contact ? CONTACT_POWER : GENTLE_POWER;
            powerLimit = Math.min(highestAllowed, powerLimit + RAMP_UP_RATE * seconds);
        }
    }

    private void pushTowardAnchor(double errorX, double errorY, double errorHeading, double heading) {
        // stuckPower points straight at the anchor, so split it into x and y parts.
        double stuckX = distanceFromAnchor > 0 ? stuckPower * errorX / distanceFromAnchor : 0;
        double stuckY = distanceFromAnchor > 0 ? stuckPower * errorY / distanceFromAnchor : 0;
        double powerX = POWER_PER_INCH * errorX + stuckX - POWER_PER_INCH_PER_SECOND * speedX;
        double powerY = POWER_PER_INCH * errorY + stuckY - POWER_PER_INCH_PER_SECOND * speedY;

        // Too much power? Shrink x and y together so the direction stays the same.
        double power = Math.hypot(powerX, powerY);
        if (power > powerLimit) {
            powerX *= powerLimit / power;
            powerY *= powerLimit / power;
        }

        // x and y are field directions. The wheels need robot directions, so
        // rotate by the robot's heading.
        double cos = Math.cos(heading);
        double sin = Math.sin(heading);
        forwardPower = powerX * cos + powerY * sin;
        double leftPower = -powerX * sin + powerY * cos;
        strafePower = -leftPower;  // MecanumDrive uses positive = right

        double turnLimit = Math.min(MAX_TURN_POWER, powerLimit);
        double counterclockwisePower = POWER_PER_DEGREE * Math.toDegrees(errorHeading)
                - POWER_PER_DEGREE_PER_SECOND * Math.toDegrees(turnSpeed);
        counterclockwisePower = Math.max(-turnLimit, Math.min(turnLimit, counterclockwisePower));
        turnPower = -counterclockwisePower;  // MecanumDrive uses positive = clockwise
    }

    private void changeState(State newState) {
        if (state != newState) {
            state = newState;
            secondsInState = 0;
        }
    }

    /** Keeps an angle between -180 and 180 degrees, so 359 degrees counts as -1. */
    static double wrapAngle(double radians) {
        return Math.atan2(Math.sin(radians), Math.cos(radians));
    }

    public State getState() {
        return state;
    }

    /** True if motor current says another robot (or a wall) is in the way. */
    public boolean isContact() {
        return state == State.PUSHING_BACK && contact;
    }

    public double getDistanceFromAnchor() {
        return distanceFromAnchor;
    }

    public double getDegreesFromAnchor() {
        return degreesFromAnchor;
    }

    public double getForwardPower() {
        return forwardPower;
    }

    public double getStrafePower() {
        return strafePower;
    }

    public double getTurnPower() {
        return turnPower;
    }
}
