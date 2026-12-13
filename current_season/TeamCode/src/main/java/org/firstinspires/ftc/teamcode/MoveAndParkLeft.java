package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Move & Park (left): drive out from the left wall and back, without shooting.
 * Pick this instead of Shoot&Park AutoPath when shooting isn't wanted.
 *
 * Paths come from the Pedro Visualizer file pedropath_json/move_and_park_left.pp.json.
 * Place the robot against the LEFT wall at the start pose, FACING RIGHT (0 degrees).
 * It never turns: it drives straight right about 29 in, then straight back to park.
 * The driving code is shared with Move&Park Right in MoveAndParkAuto.java.
 */
// When this Autonomous ends, the Driver Station automatically selects the
// driver-controlled TeleOp, so drivers only need to press Init and Start.
@Autonomous(name = "Move&Park Left AutoPath", group = "Autonomous",
        preselectTeleOp = CompetitionTeleOp.NAME)
public class MoveAndParkLeft extends MoveAndParkAuto {

    private static final PoseFactory POSES = PoseFactory.degrees();

    public MoveAndParkLeft() {
        // The Visualizer file said the start faces 90 degrees, but the robot is
        // placed facing right (0 degrees) to match the paths, so it never turns.
        super(
            POSES.of(8.7751, 115.3879, 0),   // start, against the left wall
            POSES.of(37.9808, 114.6988, 0),  // drive out about 29 in
            POSES.of(8.5405, 115.1779, 0));  // park, back near the start
    }
}
