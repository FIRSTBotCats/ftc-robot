package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * Shared code for the Move&Park Autonomous OpModes (MoveAndParkLeft, MoveAndParkRight):
 * drive out from the wall and back to park, without shooting.
 *
 * Each side is a small class that "extends" this one (builds on top of it) and
 * only gives its three positions. Fix a bug here and both sides get the fix.
 * "abstract" means this class isn't an OpMode by itself, so it doesn't show up
 * on the Driver Station; only Left and Right do.
 *
 * Uses Pedro Pathing (our path-following library) and Ivy (Pedro's step-by-step
 * scheduler). Positions are in inches from the field's bottom-left corner.
 */
public abstract class MoveAndParkAuto extends LinearOpMode {

    private final Pose start;
    private final Pose pointOut;
    private final Pose park;

    private Follower follower;

    protected MoveAndParkAuto(Pose start, Pose pointOut, Pose park) {
        this.start = start;
        this.pointOut = pointOut;
        this.park = park;
    }

    private Command autoRoutine() {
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

    // Constant heading = keep facing the same way the whole time (no turning).
    private Path driveOut() {
        return Paths.line(start, pointOut).constant(pointOut);
    }

    private Path driveBackAndPark() {
        return Paths.line(pointOut, park).constant(park);
    }
}
