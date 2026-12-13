// IDENTIFIERS_USED=BackLeftAsDcMotor,BackRightAsDcMotor,FrontLeftAsDcMotor,FrontRightAsDcMotor,MiddleStageAsServo

/**
 * Describe this function...
 */
function runOpMode() {
  Initialization_Blocks();
  linearOpMode.waitForStart();
  if (linearOpMode.opModeIsActive()) {
    FrontLeftAsDcMotor.setDualPower(0.25, FrontRightAsDcMotor, 0.25);
    BackLeftAsDcMotor.setDualPower(0.25, BackRightAsDcMotor, 0.25);
    linearOpMode.sleep(250);
    FrontLeftAsDcMotor.setDualPower(-0.25, FrontRightAsDcMotor, 0.25);
    BackLeftAsDcMotor.setDualPower(0.25, BackRightAsDcMotor, -0.25);
    linearOpMode.sleep(400);
    linearOpMode.sleep(400);
    while (linearOpMode.opModeIsActive()) {
      FrontLeftAsDcMotor.setDualPower(0, FrontRightAsDcMotor, 0);
      BackLeftAsDcMotor.setDualPower(0, BackRightAsDcMotor, 0);
      telemetry.update();
    }
  }
}

/**
 * Describe this function...
 */
function Initialization_Blocks() {
  FrontLeftAsDcMotor.setDirection("REVERSE");
  FrontRightAsDcMotor.setDirection("FORWARD");
  BackLeftAsDcMotor.setDirection("REVERSE");
  BackRightAsDcMotor.setDirection("FORWARD");
  FrontLeftAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontRightAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackLeftAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  BackRightAsDcMotor.setMode("STOP_AND_RESET_ENCODER");
  FrontLeftAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontRightAsDcMotor.setMode("RUN_USING_ENCODER");
  BackLeftAsDcMotor.setMode("RUN_USING_ENCODER");
  BackRightAsDcMotor.setMode("RUN_USING_ENCODER");
  FrontLeftAsDcMotor.setZeroPowerBehavior("BRAKE");
  FrontRightAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackLeftAsDcMotor.setZeroPowerBehavior("BRAKE");
  BackRightAsDcMotor.setZeroPowerBehavior("BRAKE");
  MiddleStageAsServo.setPosition(0.6);
}
