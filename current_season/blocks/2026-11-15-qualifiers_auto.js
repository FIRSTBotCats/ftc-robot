// IDENTIFIERS_USED=BackLeftWheelAsDcMotor,BackRightWheelAsDcMotor,FrontLeftWheelAsDcMotor,FrontRightWheelAsDcMotor,MiddleStageAsServo

/**
 * Describe this function...
 */
function runOpMode() {
  Initialization_Blocks();
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    FrontLeftWheelAsDcMotor.setDualPower(0.25, FrontRightWheelAsDcMotor, 0.25);
    BackLeftWheelAsDcMotor.setDualPower(0.25, BackRightWheelAsDcMotor, 0.25);
    linearOpMode.sleep(250);
    FrontLeftWheelAsDcMotor.setDualPower(-0.25, FrontRightWheelAsDcMotor, 0.25);
    BackLeftWheelAsDcMotor.setDualPower(0.25, BackRightWheelAsDcMotor, -0.25);
    linearOpMode.sleep(400);
    linearOpMode.sleep(400);
    while (linearOpMode.opModeIsActive()) {
      FrontLeftWheelAsDcMotor.setDualPower(0, FrontRightWheelAsDcMotor, 0);
      BackLeftWheelAsDcMotor.setDualPower(0, BackRightWheelAsDcMotor, 0);
      telemetry.update();
    }
  }
}

/**
 * Describe this function...
 */
function Initialization_Blocks() {
  FrontLeftWheelAsDcMotor.setDirection("REVERSE");
  FrontRightWheelAsDcMotor.setDirection("FORWARD");
  BackLeftWheelAsDcMotor.setDirection("REVERSE");
  BackRightWheelAsDcMotor.setDirection("FORWARD");
  FrontLeftWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontRightWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackLeftWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackRightWheelAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontLeftWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontRightWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  BackLeftWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  BackRightWheelAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontLeftWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  FrontRightWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackLeftWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackRightWheelAsDcMotor.setZeroPowerBehavior("BRAKE");
  MiddleStageAsServo.setPosition(0.6);
}
