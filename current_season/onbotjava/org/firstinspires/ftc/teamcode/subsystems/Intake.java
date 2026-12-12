package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/** The intake motor and the right arm move independently. */
public class Intake {

    private static final String MOTOR_NAME = "Intake Motor";
    private static final String RIGHT_SERVO_NAME = "Right Intake Servo";

    private static final double ARM_FIRST = 0.60;
    private static final double ARM_SECOND = 0.95;

    private static final double INTAKE_POWER = 1.0;
    private static final double EJECT_POWER = -1.0;

    public enum State { OFF, INTAKING, EJECTING }

    private final DcMotor motor;
    private final Servo rightServo;
    private double armTarget = Double.NaN;
    private State state = State.OFF;

    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, MOTOR_NAME);
        rightServo = hardwareMap.get(Servo.class, RIGHT_SERVO_NAME);

        motor.setDirection(DcMotorSimple.Direction.FORWARD);

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // FLOAT lets the heavy flywheel coast down instead of slamming to a stop.
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }

    // The original X variable starts unset, so the first press selects 0.60.
    // Do not move the arm during initialization or when the intake motor stops.
    public void toggleArm() {
        armTarget = armTarget == ARM_FIRST ? ARM_SECOND : ARM_FIRST;
        rightServo.setPosition(armTarget);
    }

    public void intake() {
        motor.setPower(INTAKE_POWER);
        state = State.INTAKING;
    }

    public void eject() {
        motor.setPower(EJECT_POWER);
        state = State.EJECTING;
    }

    public void stop() {
        motor.setPower(0);
        state = State.OFF;
    }

    public State getState() {
        return state;
    }

    public void addTelemetry(Telemetry telemetry) {
        telemetry.addData("Intake", state);
        if (!Double.isNaN(armTarget)) {
            telemetry.addData("Right arm target", armTarget);
        }
    }
}
