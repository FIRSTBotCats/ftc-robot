package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Move & Park (left side): drive out from the left wall and back, without
 * shooting. Pick this instead of Shoot&Park AutoPath when shooting isn't wanted.
 *
 * Uses Pedro Pathing (our path-following library) and Ivy (Pedro's step-by-step
 * scheduler). Paths come from the Pedro Visualizer file
 * pedropath_json/move_and_park_left.pp.json.
 *
 * Field positions are in inches from the field's bottom-left corner.
 * Place the robot against the LEFT wall at the start pose, FACING RIGHT (0 degrees).
 * It never turns: it drives straight right, then straight back left.
 */
// When this Autonomous ends, the Driver Station automatically selects the
// driver-controlled TeleOp, so drivers only need to press Init and Start.
@Autonomous(name = "Move&Park Left AutoPath", group = "Autonomous",
        preselectTeleOp = CompetitionTeleOp.NAME)
public class MoveAndParkLeft extends LinearOpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // The Visualizer file said the start faces 90 degrees, but the robot is placed
    // facing right (0 degrees) to match the paths, so it never has to turn.
    private final Pose start = poseFactory.of(8.7751, 115.3879, 0);
    private final Pose pointOut = poseFactory.of(37.9808, 114.6988, 0);  // about 29 in out from the wall
    private final Pose park = poseFactory.of(8.5405, 115.1779, 0);       // back near the start

    private Follower follower;

    public Command autoRoutine() {
        return sequential(
            follow(follower, driveOut()),
            follow(follower, driveBackAndPark())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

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

    // Constant heading = keep facing right the whole way (no turning).
    private Path driveOut() {
        return Paths.line(start, pointOut).constant(pointOut);
    }

    private Path driveBackAndPark() {
        return Paths.line(pointOut, park).constant(park);
    }
}
