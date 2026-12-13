// IDENTIFIERS_USED=BackLeftWheelAsDcMotor,BackRightWheelAsDcMotor,FrontLeftWheelAsDcMotor,FrontRightWheelAsDcMotor,gamepad1,IntakeMotorAsDcMotor,LauncherMotorAsDcMotor,MiddleStageAsServo,RightArmServoAsServo

var Forward, Strafe, Turn, Denominator, Int, RightTrigger, LeftTrigger, LeftBumper, A, X;

/**
 * Describe this function...
 */
function runOpMode() {
  Initialization_Blocks();
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    LauncherMotorAsDcMotor.setVelocity(990);
    while (linearOpMode.opModeIsActive()) {
      Mecanum_Wheel_Code();
      if (gamepad1.getRightBumperWasPressed()) {
        if (Int == 1) {
          Int = 2;
        } else {
          Int = 1;
        }
      }
      if (gamepad1.getBWasPressed()) {
        MiddleStageAsServo.setPosition(0.85);
        linearOpMode.sleep(2000);
        MiddleStageAsServo.setPosition(0.6);
      }
      if (gamepad1.getRightTriggerWasPressed()) {
        if (RightTrigger == 0) {
          RightTrigger = 1;
          LauncherMotorAsDcMotor.setVelocity(970);
        } else {
          RightTrigger = 0;
          LauncherMotorAsDcMotor.setVelocity(0);
        }
      }
      if (gamepad1.getLeftTriggerWasPressed()) {
        if (LeftTrigger == 0) {
          LeftTrigger = 1;
          IntakeMotorAsDcMotor.setPower(1);
        } else {
          LeftTrigger = 0;
          IntakeMotorAsDcMotor.setPower(0);
        }
      }
      if (gamepad1.getLeftBumperWasPressed()) {
        if (LeftBumper == 0) {
          LeftBumper = 1;
          IntakeMotorAsDcMotor.setPower(-1);
        } else {
          LeftBumper = 0;
          IntakeMotorAsDcMotor.setPower(0);
        }
      }
      if (gamepad1.getAWasPressed()) {
        if (A == 0) {
          A = 1;
          LauncherMotorAsDcMotor.setPower(-1);
        } else {
          A = 0;
          LauncherMotorAsDcMotor.setPower(0);
        }
      }
      telemetry.addNumericData('X', X);
      if (gamepad1.getXWasPressed()) {
        if (X == 0) {
          X = 1;
          RightArmServoAsServo.setPosition(0.95);
        } else {
          X = 0;
          RightArmServoAsServo.setPosition(0.6);
        }
      }
      telemetry.addNumericData('Velocity', LauncherMotorAsDcMotor.getVelocity());
      telemetry.update();
    }
  }
}

/**
 * Describe this function...
 */
function Mecanum_Wheel_Code() {
  Forward = -gamepad1.getLeftStickY();
  Strafe = gamepad1.getLeftStickX();
  Turn = gamepad1.getRightStickX();
  Denominator = Math.max.apply(null, [1, Math.abs(Forward) + Math.abs(Strafe) + Math.abs(Turn)]);
  if (gamepad1.getDpadUp()) {
    Forward = 0.5;
  }
  if (gamepad1.getDpadDown()) {
    Forward = -0.5;
  }
  if (gamepad1.getDpadLeft()) {
    Strafe = -0.5;
  }
  if (gamepad1.getDpadRight()) {
    Strafe = 0.5;
  }
  FrontLeftWheelAsDcMotor.setDualPower(((Forward + Strafe + Turn) / Denominator) / Int, FrontRightWheelAsDcMotor, (((Forward - Strafe) - Turn) / Denominator) / Int);
  BackLeftWheelAsDcMotor.setDualPower((((Forward - Strafe) + Turn) / Denominator) / Int, BackRightWheelAsDcMotor, ((Forward + (Strafe - Turn)) / Denominator) / Int);
}

/**
 * Describe this function...
 */
function Initialization_Blocks() {
  FrontLeftWheelAsDcMotor.setDirection("REVERSE");
  FrontRightWheelAsDcMotor.setDirection("FORWARD");
  BackLeftWheelAsDcMotor.setDirection("REVERSE");
  BackRightWheelAsDcMotor.setDirection("FORWARD");
  IntakeMotorAsDcMotor.setDirection("FORWARD");
  LauncherMotorAsDcMotor.setDirection("FORWARD");
  FrontLeftWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontRightWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackLeftWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackRightWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  IntakeMotorAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  LauncherMotorAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontLeftWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontRightWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  BackLeftWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  BackRightWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  IntakeMotorAsDcMotor.setMode("RUN_USING_ENCODER");
  LauncherMotorAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontLeftWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  FrontRightWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackLeftWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackRightWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  IntakeMotorAsDcMotor.setZeroPowerBehavior("FLOAT");
  LauncherMotorAsDcMotor.setZeroPowerBehavior("FLOAT");
  BackLeftWheelAsDcMotor.setVelocityPIDFCoefficients(10, 0, 0, 13.5);
  RightTrigger = 1;
  LeftTrigger = 0;
  LeftBumper = 0;
  Int = 1;
}
