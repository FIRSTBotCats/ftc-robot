package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/**
 * Move & Park (right): drive out from the wall and back, without shooting.
 * Pick this instead of Shoot&Park AutoPath when shooting isn't wanted.
 *
 * Paths come from the Pedro Visualizer file pedropath_json/move_and_park_right.pp.json.
 * Place the robot against the LEFT wall at the start pose (about 18 in lower on
 * the field than Move&Park Left), FACING RIGHT (0 degrees). It never turns: it
 * drives straight right about 23 in, then straight back to park.
 * The driving code is shared with Move&Park Left in MoveAndParkAuto.java.
 */
// When this Autonomous ends, the Driver Station automatically selects the
// driver-controlled TeleOp, so drivers only need to press Init and Start.
@Autonomous(name = "Move&Park Right AutoPath", group = "Autonomous",
        preselectTeleOp = CompetitionTeleOp.NAME)
public class MoveAndParkRight extends MoveAndParkAuto {

    private static final PoseFactory POSES = PoseFactory.degrees();

    public MoveAndParkRight() {
        // The Visualizer file said the start faces 90 degrees, but the robot is
        // placed facing right (0 degrees) to match the paths, so it never turns.
        super(
            POSES.of(8.5957, 97.7104, 0),   // start, against the left wall
            POSES.of(32.0165, 98.1890, 0),  // drive out about 23 in
            POSES.of(9.0096, 97.5863, 0));  // park, back near the start
    }
}
