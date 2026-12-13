// IDENTIFIERS_USED=BackLeftAsDcMotor,BackRightAsDcMotor,FrontLeftAsDcMotor,FrontRightAsDcMotor,gamepad1,IntakeMotorAsDcMotor,LeftIntakeServoAsServo,MiddleStageAsServo,OutakeMotorAsDcMotor,RightIntakeServoAsServo

var Forward, Strafe, Turn, Denominator, Int, RightTrigger, LeftTrigger, LeftBumper, A, X;

/**
 * Describe this function...
 */
function runOpMode() {
  Initialization_Blocks();
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    OutakeMotorAsDcMotor.setVelocity(990);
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
          OutakeMotorAsDcMotor.setVelocity(970);
        } else {
          RightTrigger = 0;
          OutakeMotorAsDcMotor.setVelocity(0);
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
          OutakeMotorAsDcMotor.setPower(-1);
        } else {
          A = 0;
          OutakeMotorAsDcMotor.setPower(0);
        }
      }
      telemetry.addNumericData('X', X);
      if (gamepad1.getXWasPressed()) {
        if (X == 0) {
          X = 1;
          LeftIntakeServoAsServo.setPosition(0.5);
          RightIntakeServoAsServo.setPosition(0.95);
        } else {
          X = 0;
          LeftIntakeServoAsServo.setPosition(0);
          RightIntakeServoAsServo.setPosition(0.6);
        }
      }
      telemetry.addNumericData('Velocity', OutakeMotorAsDcMotor.getVelocity());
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
  FrontLeftAsDcMotor.setDualPower(((Forward + Strafe + Turn) / Denominator) / Int, FrontRightAsDcMotor, (((Forward - Strafe) - Turn) / Denominator) / Int);
  BackLeftAsDcMotor.setDualPower((((Forward - Strafe) + Turn) / Denominator) / Int, BackRightAsDcMotor, ((Forward + (Strafe - Turn)) / Denominator) / Int);
}

/**
 * Describe this function...
 */
function Initialization_Blocks() {
  FrontLeftAsDcMotor.setDirection("REVERSE");
  FrontRightAsDcMotor.setDirection("FORWARD");
  BackLeftAsDcMotor.setDirection("REVERSE");
  BackRightAsDcMotor.setDirection("FORWARD");
  IntakeMotorAsDcMotor.setDirection("FORWARD");
  OutakeMotorAsDcMotor.setDirection("FORWARD");
  FrontLeftAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontRightAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackLeftAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackRightAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  IntakeMotorAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  OutakeMotorAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontLeftAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontRightAsDcMotor.setMode("RUN_USING_ENCODER");
  BackLeftAsDcMotor.setMode("RUN_USING_ENCODER");
  BackRightAsDcMotor.setMode("RUN_USING_ENCODER");
  IntakeMotorAsDcMotor.setMode("RUN_USING_ENCODER");
  OutakeMotorAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontLeftAsDcMotor.setZeroPowerBehavior("BRAKE");
  FrontRightAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackLeftAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackRightAsDcMotor.setZeroPowerBehavior("BRAKE");
  IntakeMotorAsDcMotor.setZeroPowerBehavior("FLOAT");
  OutakeMotorAsDcMotor.setZeroPowerBehavior("FLOAT");
  BackLeftAsDcMotor.setVelocityPIDFCoefficients(10, 0, 0, 13.5);
  RightTrigger = 1;
  LeftTrigger = 0;
  LeftBumper = 0;
  Int = 1;
}
