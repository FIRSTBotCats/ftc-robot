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

    private Follower follower;
    private Launcher launcher;
    private Feeder feeder;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // From the Pedro Visualizer file "Robot shooting and parking" (2026-12-13).
    // Inches from the field's bottom-left corner. The robot faces up the field
    // (90 degrees) the whole time: it never turns, it strafes left on paths 3 and 5.
    // Start: robot's back against the wall (center 8 in out, for a 16 in robot).
    private final Pose start = poseFactory.of(59, 8, 90);
    private final Pose point1 = poseFactory.of(58.9546, 21.3497, 90);  // shoot here
    private final Pose point2 = poseFactory.of(58.584, 34.1989, 90);
    private final Pose point3 = poseFactory.of(22.7277, 34.2884, 90);
    private final Pose point4 = poseFactory.of(22.4941, 95.7755, 90);
    private final Pose point5 = poseFactory.of(9.6263, 95.6483, 90);   // park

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
            follow(follower, path5())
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

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap, MAX_PATH_SPEED);
        follower.setPose(start);
        follower.update();

        launcher = new Launcher(hardwareMap);
        feeder = new Feeder(hardwareMap);
        feeder.rest();

        waitForStart();
        // Start the flywheel now so it's at speed by the end of path 1 (about 13 in).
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
        return Paths.line(point4, point5).constant(point5);
    }
}
