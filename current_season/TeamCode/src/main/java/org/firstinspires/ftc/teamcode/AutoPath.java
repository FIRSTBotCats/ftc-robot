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

@Autonomous(name = "AutoPath", group = "Autonomous")
public class AutoPath extends LinearOpMode {

    // Shoot once the flywheel reaches 95% of its target speed (encoder ticks per second).
    private static final double LAUNCHER_READY_VELOCITY = 0.95 * Launcher.SHOOTING_VELOCITY;
    // Don't wait longer than this for the flywheel, so a slow spin-up can't stall the auto.
    private static final double SPIN_UP_TIMEOUT_MS = 2000;

    private Follower follower;
    private Launcher launcher;
    private Feeder feeder;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(59, 11, 90);
    private final Pose point1 = poseFactory.of(59.0306, 17.6398, 89.736);
    private final Pose point2 = poseFactory.of(58.584, 34.1989, -88.4552);
    private final Pose point3 = poseFactory.of(22.7277, 34.2884, -0.143);
    private final Pose point4 = poseFactory.of(21.8526, 99.2328, -89.228);
    private final Pose point5 = poseFactory.of(5.8825, 99.134, 0.3546);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
            follow(follower, path1()),
            shoot(),  // shoot the preloaded game piece before driving away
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
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        launcher = new Launcher(hardwareMap);
        feeder = new Feeder(hardwareMap);
        feeder.rest();

        waitForStart();
        // Start the flywheel now so it's at speed by the end of path 1 (about 6.6 in).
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
        return Paths.line(start, point1).tangent();
    }

    public Path path2() {
        return Paths.line(point1, point2).reverseTangent();
    }

    public Path path3() {
        return Paths.line(point2, point3).reverseTangent();
    }

    public Path path4() {
        return Paths.line(point3, point4).reverseTangent();
    }

    public Path path5() {
        return Paths.line(point4, point5).reverseTangent();
    }
}
