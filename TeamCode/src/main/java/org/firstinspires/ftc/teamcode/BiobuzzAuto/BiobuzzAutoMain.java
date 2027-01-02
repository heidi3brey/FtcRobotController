package org.firstinspires.ftc.teamcode.BiobuzzAuto;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.RobotHardware;
import org.firstinspires.ftc.teamcode.mechanisms.armFlipper;
import org.firstinspires.ftc.teamcode.mechanisms.caseIntake;
import org.firstinspires.ftc.teamcode.mechanisms.offState;
import org.firstinspires.ftc.teamcode.mechanisms.shootPollen;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "BiobuzzAutoMain", preselectTeleOp = "BiobuzzTeleMain")
public class BiobuzzAutoMain extends LinearOpMode {

    // set alliance value based on position and can override with B
    public String alliance = "red";


    public String robotPath = "none";
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private RobotHardware robot;
    private shootPollen shootPollen;
    private caseIntake caseIntake;
    private armFlipper armFlipper;
    private offState offState;

    public double defaultShootVelocity = -900;
    public double currentShootVelocity = defaultShootVelocity;
    public  double backspinRatio = 0.4;
    public double defaultShootAdjuster=-1;

    private static final Pose start =
            new Pose(60, 8, Math.toRadians(90));
    private final Pose point1 = poseFactory.of(60,120 , 90);
    private final Pose point2 = poseFactory.of(16, 120, 90);
    private final Pose point3 = poseFactory.of(16.1,120.1, 0);
    private final Pose greenStart = poseFactory.of(8.49, 133.44, 0);
    private final Pose greenEnd = poseFactory.of(8.5, 123.5, 0);
    private  final  Pose offwallstart = poseFactory.of(0,0,90);

    private  final  Pose offwallend = poseFactory.of(5,5,90);


    private static final Pose BLUE_START_POSE =
            new Pose(132, 60, Math.toRadians(90));

    private Follower follower;

    //BiobuzzAutoMain
    //
    //Requests three shots.
    //Calls shootPollen.update() continuously.
    //Continues driving when the shooting sequence finishes.
    public void runOpMode(){
        robot = new RobotHardware(hardwareMap);
        caseIntake = new caseIntake(robot);
        armFlipper = new armFlipper(robot);
        offState = new offState(robot);
        shootPollen = new shootPollen(robot);
        follower = new com.pedropathing.follower.Follower(
                new PinpointLocalizer(hardwareMap, Constants.localizerConfig),
                new Mecanum(hardwareMap, Constants.drivetrainConfig),
                new com.pedropathing.algorithm.Foresight(Constants.foresightConfig)
        );
        telemetry.addData("Status","Initializing...");
        telemetry.update();
        // follower = Constants.create(hardwareMap);
        // follower = Tuning.tests().getFollower(hardwareMap);
        follower.setPose(start);
        follower.update();

        while (!isStarted() && !isStopRequested()) {
            //TODO add in alliance based on limelight apriltags

            //TODO add in IF statement to help with alliance toggle
            if (gamepad1.x) {
                alliance = "blue";
            }

            if (gamepad1.b) {
                alliance = "red";
            }
            if (gamepad1.yWasReleased()){
                switch (robotPath) {
                    case "yellow":
                        robotPath = "green";
                        break;

                    case "green":
                        robotPath = "FlowerPath";
                        break;

                    case "FlowerPath":
                        robotPath = "superauto";
                        break;

                    case "superauto":
                        robotPath = "yellow";
                        break;

                    default:
                        robotPath = "yellow";
                        break;
                }
            }

            AutoState.alliance = alliance;

            telemetry.addData("Alliance", alliance);
            telemetry.addData( "Robot Path", robotPath);
            //telemetry.addData("X",pose.x());
            //telemetry.addData("Y",pose.y());
            telemetry.update();
        }

        waitForStart();

        if(isStopRequested()) return;
        // TO DO shoot starting pollen, turn on intake

        // Execute the first path and wait for it to finish
        if (robotPath.equals("yellow")) {
            runYellow();
        } else if (robotPath.equals("green")) {
            follower.setPose(greenStart);
           /* telemetry.addData(
                    "Before heading",
                    Math.toDegrees(follower.pose().heading()));
            telemetry.update();
            sleep(3000);
            follower.update();
            telemetry.addData(
                    "After heading",
                    Math.toDegrees(follower.pose().heading()));
            telemetry.update();
            sleep(3000);*/
            follower.follow(greenPath());
            while (opModeIsActive() /*&& follower.isBusy()*/ ) {
                follower.update();
                telemetryDebug(); // adds real-time debugging updates here
            }
            while (opModeIsActive()) {
                follower.update();
                telemetryDebug(); // adds real-time debugging updates here

            }
        } else {
            follower.setPose(offwallstart);

            follower.follow(offwallpath());
            while (opModeIsActive() && follower.isBusy()) {
                follower.update();
                telemetryDebug(); // adds real-time debugging updates here
            }
            while (opModeIsActive()) {
                follower.update();
                telemetryDebug(); // adds real-time debugging updates here

            }
        }



        follower.update();
        //todo not working
        AutoState.lastPose = follower.pose();


        while(opModeIsActive()) {

            follower.update();

            Pose pose = follower.pose();

            telemetry.addData("X", pose.x());
            telemetry.addData("Y", pose.y());
            telemetry.addData("Heading", pose.heading());
            if (follower.currentPath() !=null ){
                telemetry.addData("Current path distance remaining",
                        follower.distanceToEndpoint());
                telemetry.addData("Path number",
                        follower.pathIndex());
            }
            telemetry.addData(
                    "headingDeg",
                    Math.toDegrees(follower.pose().heading()));

            // TODO stuff we want to do in Auto

            AutoState.lastPose = follower.pose();

            telemetry.update();
        }

        //at very end of runOpMode
        //save alliance selection to use in teleop
        AutoState.alliance = alliance;
        AutoState.lastPose = follower.pose();
        //AutoState.pos[0] = follower.pose().x();
        //AutoState.pos[1] = follower.pose().y();

        telemetry.addData(
                "Stored X",
                AutoState.lastPose.x());

        telemetry.addData(
                "Stored Y",
                AutoState.lastPose.y());

        telemetry.addData(
                "Stored Heading",
                Math.toDegrees(
                        AutoState.lastPose.heading()));

        telemetry.addLine("Pose saved for TeleOp");
        telemetry.update();
    }
    private void shootForFiveSeconds() {
        armFlipper.stop();
        caseIntake.execute(); // Already runs spinner and both intakes

        // Same pickup/backspin command used in TeleOp.
        // With -700 and 0.40, target is +280 ticks/sec.
        robot.pickup.setVelocity(-(currentShootVelocity * backspinRatio));
      //  shootPollen.startShooting(currentShootVelocity);
        shootPollen.startGatlingMode(currentShootVelocity);

        ElapsedTime shootTimer = new ElapsedTime();
        while (opModeIsActive() && shootTimer.seconds() < 10.000001) {
            shootPollen.update();
            follower.update();
            telemetry.addData("Step", "Shooting");
            telemetry.addData("Shooter state", shootPollen.getState());
            telemetry.addData("Actual speed", robot.bangBang.getVelocity());
            telemetry.update();
            idle();
        }

        // Stop the main shooter, then turn off feeding/intake mechanisms.
        shootPollen.stopShooting(true);
        offState.execute();
    }
    private void runYellow() {
        follower.setPose(start);

        shootForFiveSeconds();
        if (!opModeIsActive()) return;

        follower.follow(path1());
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();
            telemetryDebug();
            idle();
        }
        if (!opModeIsActive()) return;

        follower.follow(path2());
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();
            telemetryDebug();
            idle();
        }
        follower.follow(path3());
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();
            telemetryDebug();
            idle();
        }

        // Save the actual ending pose when Yellow finishes.
        AutoState.lastPose = follower.pose();
        AutoState.alliance = alliance;
    }
    public Path path1() {
        return line(start, point1).constant(point1);//.facingPoint(point1);
    }
    public Path path2() {
        return line(point1, point2).constant(point2);
    }
    public Path path3() {
        return line(point1, point2).constant(point3);
    }
    public Path greenPath() {
        return line(greenStart, greenEnd).constant(greenEnd);
    }
    public Path offwallpath() {
        return line(offwallstart, offwallend).constant(offwallend);
    }
    public void telemetryDebug(){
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
