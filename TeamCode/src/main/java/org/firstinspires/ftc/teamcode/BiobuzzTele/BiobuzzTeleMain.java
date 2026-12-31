package org.firstinspires.ftc.teamcode.BiobuzzTele;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.BiobuzzAuto.AutoState;
import org.firstinspires.ftc.teamcode.mechanisms.Reverse;
import org.firstinspires.ftc.teamcode.mechanisms.RobotHardware;
import org.firstinspires.ftc.teamcode.mechanisms.armFlipper;
import org.firstinspires.ftc.teamcode.mechanisms.caseIntake;
import org.firstinspires.ftc.teamcode.mechanisms.offState;
import org.firstinspires.ftc.teamcode.mechanisms.shootNector;
import org.firstinspires.ftc.teamcode.mechanisms.shootPollen;
import org.firstinspires.ftc.teamcode.pedro.Constants;

//BiobuzzTeleMain
//
//Controls the requested shooter velocity.
//Starts and stops feeding with D-pad UP.
//Displays shooter telemetry.
@TeleOp(name="BiobuzzTeleMain")
public class BiobuzzTeleMain extends OpMode{
    // --------------------------
    // Field Coordinates
    // --------------------------
    private static final double RED_BASKET_X = 48.0;
    private static final double RED_BASKET_Y = 48.0;
    private boolean wasShooting = false;
    private static final double BLUE_BASKET_X = -48.0;
    private static final double BLUE_BASKET_Y = 48.0;
    public double backSpinStep = 0.02;
    private Follower follower;
    private Limelight3A limelight;
    private String alliance = "unknown";
    public static final Pose start =
            new Pose(0,0,90);
    public enum robotstate{
        caseIntake,
        offState,
        reverseState,
        shootPollen,
        shootNector,
        armFlipper
    }
    private robotstate currentState;
    private RobotHardware robot;
    private caseIntake caseIntake;
    private offState offState;
    private Reverse reverseState;
    private shootPollen shootPollen;
    private shootNector shootNector;
    private armFlipper armFlipper;

    public String fieldOrBot="field";
    public double defaultShootPower = -0.85;
    public double defaultShootVelocity = -700;
    public double backSpinMoter = 0.4;
    public double currentShootVelocity = defaultShootVelocity;
    public double defaultAdjusterPosition = 0.38;
    public double currentAdjust = defaultAdjusterPosition;
    public double defaultShootAdjuster = -1;
    public double nectarAdjusterPosition = 0.6;
    private ElapsedTime timer = new ElapsedTime();

    private boolean launchCommandLast;
    @Override
    public void init(){
        robot = new RobotHardware(hardwareMap);
        offState = new offState(robot);
        reverseState = new Reverse(robot);
        caseIntake = new caseIntake(robot);
        shootPollen = new shootPollen(robot);
        currentState = robotstate.offState;
        shootNector = new shootNector(robot);
        armFlipper = new armFlipper(robot);
        // Follower
        // creates new field with robot at (0,0,0) by default
        follower = Constants.create(hardwareMap);
        //change to last location from auto
      // TO DO  follower.setPose(AutoState.lastPose);

        //get alliance from auto
        alliance = AutoState.alliance;

        //  Limelight setup based on alliance
        //limelight = hardwareMap.get(Limelight3A.class,"limeLight");
        /*if (alliance.equals("red")){
            limelight.pipelineSwitch(0);
        } else if (alliance.equals("blue")) {
            limelight.pipelineSwitch(1);
        }*/

        telemetry.addData("Alliance", alliance);
        //telemetry.addData("Stored X",AutoState.pos[0]);
        //telemetry.addData("Stored Y",AutoState.pos[1]);

        telemetry.addData("Stored Heading", Math.toDegrees(AutoState.lastPose.heading()));
        telemetry.addLine("biobuzz telyop ready");

        telemetry.update();
    }

    @Override
    public void start(){
        //limelight.start();
        robot.bangBang.setVelocity(defaultShootVelocity);
        robot.launchAdjuster.setPosition(defaultAdjusterPosition);
        currentState = robotstate.caseIntake;
    }

    @Override
    public void loop() {
        follower.update();

        Pose pose = follower.pose();

        double forward = -gamepad1.left_stick_y *1;
        double strafe = -gamepad1.left_stick_x *1;
        double rotate = gamepad1.right_stick_x*-1;

        double targetX;
        double targetY;
        // Fienld-centric trasnsform
        double heading = pose.heading(); //+ Math.PI / 2.0;
  // add 90 degers to change side! :)
        // Opional alliance adjustment
        if (alliance.equalsIgnoreCase("red")) {
            heading += Math.PI;
// add pickup control hub! new bot!
            //add shootBang
            //add sorter
            //add pickup
        }

      //  double tempForward = forward * Math.cos(-heading) - strafe * Math.sin(-heading);
        //double tempStrafe = forward * Math.sin(-heading) + strafe * Math.cos(-heading);
        //forward = tempForward;
        //strafe = tempStrafe;

        if(alliance.equalsIgnoreCase("red")) {
            targetX = RED_BASKET_X;
            targetY = RED_BASKET_Y;
        } else {
            targetX = BLUE_BASKET_X;
            targetY = BLUE_BASKET_Y;
        }

        //autoaim
        if (gamepad1.right_stick_button) {

            double desiredHeading =
                    Math.atan2(
                            targetY - pose.y(),
                            targetX - pose.x());

            double error = desiredHeading - pose.heading();

            while (error > Math.PI) {
                error -= 2.0 * Math.PI;
            }

            while (error < -Math.PI) {
                error += 2.0 * Math.PI;
            }

            if (Math.abs(error) < Math.toRadians(2)) {
                rotate = 0;
            } else {
                rotate = error * 0.5;

                rotate = Math.max(
                        -0.6,
                        Math.min(0.6, rotate)
                );
            }

            telemetry.addData("Target X", targetX);
            telemetry.addData("Target Y", targetY);
            telemetry.addData("Desired Heading", desiredHeading);
            telemetry.addData("Turn Error", Math.toDegrees(error));
            telemetry.addData("Rotate Cmd", rotate);
            telemetry.addData(
                    "Heading Deg",
                    Math.toDegrees(pose.heading())
            );
        }
        heading = follower.pose().heading();
        double fieldCentricForward = forward * Math.cos(-heading) - strafe * Math.sin(-heading);
        double fieldCentricStrafe = forward * Math.sin(-heading) + strafe * Math.cos(-heading);
        if (gamepad1.backWasReleased()){
            if (fieldOrBot.equals("field")) {
                fieldOrBot = "bot";
            } else {
                 fieldOrBot = "field";
                }
        }
        if (fieldOrBot.equals("field")){
            follower.manual(fieldCentricForward,fieldCentricStrafe,rotate);

        } else {
            follower.manual (forward,strafe,rotate);
        }
        telemetry.addData("field",fieldOrBot);
        telemetry.addData("~~~~~~~~~~~~~~~~RobotState",currentState);
        telemetry.addData("X", pose.x());
        telemetry.addData("Y", pose.y());
        telemetry.addData("Heading", pose.heading());

        telemetry.addLine("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
        telemetry.addLine("   left bumper: +speed-----right bumper: -speed");
        telemetry.addLine("left trigger: shoot ON---right trigger: shoot OFF");
        telemetry.addLine("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
        if (robot.bangBang!= null) {
            if (gamepad1.leftTriggerWasReleased()) {
                //shootbang shooting moter
                robot.bangBang.setVelocity(currentShootVelocity);
            } else if (gamepad1.rightTriggerWasReleased()) {
                robot.bangBang.setVelocity(0);
            } else if (gamepad1.rightBumperWasReleased()) {
                //decrease shoot speed
                currentShootVelocity = currentShootVelocity + 5;
                robot.bangBang.setVelocity(currentShootVelocity);
            } else if (gamepad1.leftBumperWasReleased() ) {
                //increase shoot speed
                currentShootVelocity = currentShootVelocity - 5;
                robot.bangBang.setVelocity(currentShootVelocity);
            }
        }
        telemetry.addData("working in position one!",robot.flower.getPosition());

        if (gamepad2.rightBumperWasReleased() ) {
            //decrease shoot speed
            //robot.flower.setPosition( robot.flower.getPosition() + .01);
          //  robot.shootAdjuster.setPower(1);
            backSpinMoter -= backSpinStep;

        } else if (gamepad2.leftBumperWasReleased() ) {
            //increase shoot speed
            //robot.flower.setPosition( robot.flower.getPosition() - .01);
            //robot.shootAdjuster.setPower(-1);
            backSpinMoter += backSpinStep;
        }
        backSpinMoter = Math.max(0.0, Math.min(1.0, backSpinMoter));

        if (robot.bangBang!= null) {
            telemetry.addData("Shoot Speed ", -robot.bangBang.getPower());
            telemetry.addData("Shoot Velocity", -robot.bangBang.getVelocity());

            //data for controls
            telemetry.addLine("------------------------------------");
            telemetry.addLine("------------Intake-Both------------ ");
            telemetry.addLine("      [Y]  ");
            telemetry.addLine(" [X] OFF                [B] REVERSE");
            telemetry.addLine("      [A] ON ");
            telemetry.addLine("------------------------------------");
            if (gamepad1.b || gamepad2.b){
                reverseState.execute();
                currentState = robotstate.reverseState;
            } else if (gamepad2.dpad_up) {
               // shootPollen.execute(defaultShootAdjuster, currentShootVelocity);

                currentState = robotstate.shootPollen;
            } else {
                switch (currentState) {
                    case caseIntake:
                        caseIntake.execute();
                        break;
                    case offState:
                        offState.execute();
                        break;
                    case reverseState:
                        currentState = robotstate.caseIntake;
                        break;
                    case shootPollen:
                        currentState = robotstate.caseIntake;
                        break;
                    case shootNector:
                        shootNector.execute(currentAdjust, currentShootVelocity);
                        break;
                    case armFlipper:
                        armFlipper.execute();
                }
            }
            if (gamepad2.dpad_down) {
                armFlipper.execute();
                currentState = robotstate.caseIntake;
            } else {
                armFlipper.stop();
            }
            if (gamepad1.xWasReleased() || gamepad2.xWasReleased()){
                //intake OFF
                currentState = robotstate.offState;
            } else if (gamepad1.aWasPressed() || gamepad2.aWasPressed()) {
                //intake ON
                currentState = robotstate.caseIntake;
            } else if (gamepad2.dpad_up ){
                //shoot
                currentState = robotstate.shootPollen;
            }
        }
        //this is the shooter contol
        boolean shooting = gamepad2.dpad_up;
        if (shooting && !wasShooting) {
            shootPollen.startShooting(currentShootVelocity);
            // Call prepareFeeder() here if needed by the mechanism.
        }
        if (shooting) {
            robot.pickup.setVelocity(-(currentShootVelocity * backSpinMoter));
            shootPollen.update();
        } else{
            if (wasShooting) {
                shootPollen.stopShooting(false);
            }
            robot.pickup.setPower(0);
            robot.blockerWheelLeft.setPower(0);
        }
        wasShooting = shooting;
        telemetry.addLine("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~");
        telemetry.addLine("---------Shoot---------------");
        telemetry.addLine("         UP - shoot    ");
        telemetry.addLine("  left                  right   ");
        telemetry.addLine("         Down ");

        telemetry.addData("robotState", currentState);

        telemetry.addData("Pick up motor power: ", robot.pickup.getPower());
        telemetry.addData("Spinner motor power: ", -robot.spinner.getPower());
        telemetry.addData("Left Intake", robot.intakeLeft.getPower());
        telemetry.addData("Right Intake", robot.intakeRight.getPower());
        //telemetry.addData("grey right", robot.blockerWheelRight.getPower());
        telemetry.addData("grey left", robot.blockerWheelLeft.getPower());
        //telemetry.addData("launch adjuster", robot.launchAdjuster.getPosition());
        telemetry.addData("shoot adjuster", robot.shootAdjuster.getPower());
        telemetry.addData("current shoot speed", currentShootVelocity);
        telemetry.addData("currentAdjuster", currentAdjust);
       // telemetry.addData("blocker swatter velocity",robot.swatter.getVelocity());
        telemetry.addData("Shooter state", shootPollen.getState());
        telemetry.addData("Shooter target", shootPollen.getTargetVelocity());
        telemetry.addData("Shooter actual", robot.bangBang.getVelocity());
        telemetry.addData("Shooter ready", shootPollen.isShooterAtSpeed());
        telemetry.addData("Shoot requested", gamepad2.dpad_up);
        telemetry.addData("Backspin target", gamepad2.dpad_up
                ? currentShootVelocity * backSpinMoter : 0);
        telemetry.addData("Backspin actual ticks/s", robot.pickup.getVelocity());
        telemetry.addData("Blocker commanded power", robot.blockerWheelLeft.getPower());
        telemetry.addData("Feed state", shootPollen.getState());
        telemetry.addData("Backspin ratio", backSpinMoter);
        telemetry.update();
    }
}


