package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Feeder;
import org.firstinspires.ftc.teamcode.subsystems.Launcher;

// When this Autonomous ends, the Driver Station automatically selects the
// driver-controlled TeleOp, so drivers only need to press Init and Start.
@Autonomous(name = "Shoot&Park AutoPath", group = "Autonomous",
        preselectTeleOp = CompetitionTeleOp.NAME)
public class AutoPath extends LinearOpMode {

    // Shoot once the flywheel reaches 95% of its target speed (encoder ticks per second).
    private static final double LAUNCHER_READY_VELOCITY = 0.95 * Launcher.SHOOTING_VELOCITY;
    // Don't wait longer than this for the flywheel, so a slow spin-up can't stall the auto.
    private static final double SPIN_UP_TIMEOUT_MS = 2000;

    // Drive 30% slower than full speed (about 61 inches per second), because
    // full speed was too fast for this route (2026-12-18).
    private static final double MAX_PATH_SPEED = 0.7 * Constants.foresightConfig.maxAchievableForwardVelocity.get();

    // After the 4 normal shots, wait and feed once more, in case a slow game
    // piece didn't reach the launcher in time (on 2026-12-18 only 3 of 4 went).
    // shoot() then waits about 2 seconds for the feeder before the robot drives on.
    private static final double EXTRA_SHOT_DELAY_MS = 3000;

    // ---- Parking against the wall ----
    // Path 5 stops this many inches short of the park spot; then the robot
    // strafes left slowly until it bumps the wall.
    private static final double WALL_APPROACH_GAP_INCHES = 4;
    // Strafe power for the final push. In Pedro, positive strafe is LEFT. If the
    // robot slides right instead, make this negative.
    private static final double WALL_PUSH_STRAFE_POWER = 0.35;
    // Wheels pushing against a wall draw more electrical current (amps) than
    // wheels that are moving, because they're working harder. When the four
    // drive motors together draw more than this for WALL_CONFIRM_MS, we've hit
    // the wall. Starting guess: watch "Drive current" on the Driver Station
    // while it slides and while it pushes, and set this between the two.
    private static final double WALL_CURRENT_AMPS = 8.0;
    private static final double WALL_CONFIRM_MS = 150;
    // Starting to move also draws extra current, so ignore the first moment.
    private static final double WALL_IGNORE_START_MS = 400;
    // Stop pushing after this long even if the wall is never detected.
    private static final double WALL_PUSH_TIMEOUT_MS = 3000;
    // The robot must not be touching the wall when Autonomous ends, so after
    // finding the wall it moves this far back to the right (away from it).
    private static final double WALL_BACK_OFF_INCHES = 2;
    // Give up on the back-off move after this long, so it can't get stuck.
    private static final double WALL_BACK_OFF_TIMEOUT_MS = 1500;

    private static final String[] DRIVE_MOTOR_NAMES = {
            "Front Left Wheel", "Back Left Wheel", "Front Right Wheel", "Back Right Wheel"};

    private Follower follower;
    private Launcher launcher;
    private Feeder feeder;
    private final DcMotorEx[] driveMotors = new DcMotorEx[DRIVE_MOTOR_NAMES.length];

    private final ElapsedTime wallPushTimer = new ElapsedTime();
    // When the current first went above WALL_CURRENT_AMPS, or -1 if it's below.
    private double highCurrentSinceMs = -1;
    private double lastDriveCurrentAmps = 0;
    private String parkStatus = "";

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // From the Pedro Visualizer file "Robot shooting and parking" (2026-12-13).
    // Inches from the field's bottom-left corner. The robot faces up the field
    // (90 degrees) the whole time: it never turns, it strafes left on paths 3 and 5.
    // Start: robot's back against the wall (center 8 in out, for a 16 in robot).
    private final Pose start = poseFactory.of(59, 8, 90);
    // Shoot here. Path 1 is 50% longer than in the Visualizer file (20 in
    // instead of 13.3 in), changed on 2026-12-18; it was (58.9546, 21.3497).
    private final Pose point1 = poseFactory.of(58.932, 28.0246, 90);
    private final Pose point2 = poseFactory.of(58.584, 34.1989, 90);
    private final Pose point3 = poseFactory.of(22.7277, 34.2884, 90);
    private final Pose point4 = poseFactory.of(22.4941, 95.7755, 90);
    private final Pose point5 = poseFactory.of(9.6263, 95.6483, 90);   // park
    // Where path 5 now stops: WALL_APPROACH_GAP_INCHES short of the park spot
    // (to the right of it). The push to the wall covers the rest.
    private final Pose nearWall = poseFactory.of(point5.x() + WALL_APPROACH_GAP_INCHES, point5.y(), 90);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
            follow(follower, path1()),
            // Shoot all 4 preloaded game pieces before driving away. Each shoot()
            // waits for the flywheel to get back to speed before feeding again.
            shoot(),
            shoot(),
            shoot(),
            shoot(),
            // One extra feed for a slow game piece.
            waitMs(EXTRA_SHOT_DELAY_MS),
            shoot(),
            follow(follower, path2()),
            follow(follower, path3()),
            follow(follower, path4()),
            follow(follower, path5()),
            parkAgainstWall()
        );
    }

    // Wait until the flywheel is close to shooting speed (but no longer than
    // SPIN_UP_TIMEOUT_MS), push one game piece into it, then wait for the feeder
    // to finish before the robot drives on.
    private Command shoot() {
        return sequential(
            race(
                waitUntil(() -> launcher.getVelocity() >= LAUNCHER_READY_VELOCITY),
                waitMs(SPIN_UP_TIMEOUT_MS)),
            instant(feeder::feed),
            waitUntil(() -> !feeder.isFeeding())
        );
    }

    // Strafe left slowly until the drive motors' current shows the robot is
    // pushing against the wall (or until WALL_PUSH_TIMEOUT_MS), stop, then
    // move WALL_BACK_OFF_INCHES back to the right so it isn't touching the wall.
    private Command parkAgainstWall() {
        return sequential(
            instant(() -> {
                follower.manual(0, WALL_PUSH_STRAFE_POWER, 0);
                wallPushTimer.reset();
                highCurrentSinceMs = -1;
                parkStatus = "Pushing toward wall";
            }),
            race(
                waitUntil(this::againstWall),
                sequential(
                    waitMs(WALL_PUSH_TIMEOUT_MS),
                    instant(() -> parkStatus = "Timed out (wall not detected)"))),
            instant(() -> follower.manual(0, 0, 0)),
            instant(() -> {
                // Start from wherever the robot actually stopped.
                Pose here = follower.pose();
                Pose offWall = poseFactory.of(here.x() + WALL_BACK_OFF_INCHES, here.y(), 90);
                follower.follow(Paths.line(here, offWall).constant(offWall));
                parkStatus += ", backing off " + WALL_BACK_OFF_INCHES + " in";
            }),
            race(
                waitUntil(() -> !follower.following()),
                waitMs(WALL_BACK_OFF_TIMEOUT_MS))
        );
    }

    // True once the total drive current has stayed high for WALL_CONFIRM_MS.
    private boolean againstWall() {
        lastDriveCurrentAmps = totalDriveCurrentAmps();
        double nowMs = wallPushTimer.milliseconds();
        if (nowMs < WALL_IGNORE_START_MS || lastDriveCurrentAmps < WALL_CURRENT_AMPS) {
            highCurrentSinceMs = -1;
            return false;
        }
        if (highCurrentSinceMs < 0) {
            highCurrentSinceMs = nowMs;
        }
        if (nowMs - highCurrentSinceMs >= WALL_CONFIRM_MS) {
            parkStatus = String.format("At wall (%.1f A)", lastDriveCurrentAmps);
            return true;
        }
        return false;
    }

    private double totalDriveCurrentAmps() {
        double total = 0;
        for (DcMotorEx motor : driveMotors) {
            total += motor.getCurrent(CurrentUnit.AMPS);
        }
        return total;
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap, MAX_PATH_SPEED);
        follower.setPose(start);
        follower.update();

        // Only used to read current; Pedro still drives these motors.
        for (int i = 0; i < DRIVE_MOTOR_NAMES.length; i++) {
            driveMotors[i] = hardwareMap.get(DcMotorEx.class, DRIVE_MOTOR_NAMES[i]);
        }

        launcher = new Launcher(hardwareMap);
        feeder = new Feeder(hardwareMap);
        feeder.rest();

        waitForStart();
        // Start the flywheel now so it's at speed by the end of path 1 (about 20 in).
        launcher.spinUp();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();
            feeder.update();  // returns the feeder servo to rest after each push

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            if (!parkStatus.isEmpty()) {
                telemetry.addData("Park", parkStatus);
                telemetry.addData("Drive current (A)", "%.1f (wall at %.1f)",
                        lastDriveCurrentAmps, WALL_CURRENT_AMPS);
            }

            telemetry.update();
        }
    }

    public Path path1() {
        return Paths.line(start, point1).constant(point1);
    }

    public Path path2() {
        return Paths.line(point1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }

    public Path path5() {
        return Paths.line(point4, nearWall).constant(nearWall);
    }
}
