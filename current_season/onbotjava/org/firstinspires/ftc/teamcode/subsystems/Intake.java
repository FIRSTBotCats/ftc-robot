package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * The intake motor that pulls game pieces into the robot.
 * (The loader arm has its own class: LoaderArm.)
 */
public class Intake {

    private static final String MOTOR_NAME = "Intake Motor";

    private static final double INTAKE_POWER = 1.0;
    private static final double EJECT_POWER = -1.0;

    public enum State { OFF, INTAKING, EJECTING }

    private final DcMotor motor;
    private State state = State.OFF;

    public Intake(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotor.class, MOTOR_NAME);

        motor.setDirection(DcMotorSimple.Direction.FORWARD);

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // FLOAT lets the intake coast to a stop instead of braking hard.
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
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
    }
}
