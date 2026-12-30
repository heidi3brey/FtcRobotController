package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

//RobotHardware
//
//Initializes motors and servos.
//Configures shooter motor run mode.
//Eventually holds tuned PIDF settings.
public class RobotHardware {
    //public CRServo outsideInTakeLeft;
    public CRServo intakeRight;
    public CRServo intakeLeft;
    public Servo pusheruper;
    public Servo flower;
    public DcMotorEx spinner;
    public DcMotorEx pickup;
    public DcMotorEx bangBang;
    //public CRServo flipperUpper;
    public DcMotorEx swatter;
    public DcMotorEx blockerWheelLeft;
    //public CRServo blockerWheelRight;
    public Servo launchAdjuster;
    public CRServo shootAdjuster;
    //public Servo topShootMover;
    public RobotHardware(HardwareMap hw) {
        spinner = hw.get(DcMotorEx.class, "spinner");
        pickup = hw.get(DcMotorEx.class, "pickup");
        pickup.setDirection(DcMotor.Direction.REVERSE);
        bangBang = hw.get(DcMotorEx.class,"shootBang");
        blockerWheelLeft = hw.get(DcMotorEx.class,"blockLeft");
        //outsideInTakeLeft = hw.get(CRServo.class, "leftMiniIntake");
        //outsideInTakeRight = hw.get(CRServo.class, "rightMiniIntake");
        intakeLeft = hw.get(CRServo.class, "intakeLeft");//ch 5
        intakeRight = hw.get(CRServo.class, "intakeRight"); //eh 3

        //flower
        flower = hw.get(Servo.class, "flower"); //eh 4
       // pusheruper = hw.get(Servo.class, "blockRight");

        //flipperUpper = hw.get(CRServo.class,"flipperUpper");
     //   blockerWheelLeft = hw.get(CRServo.class,"blockLeft"); //eh 2
        //blockerWheelRight = hw.get(CRServo.class,"blockRight"); //eh 0

        launchAdjuster = hw.get(Servo.class,"launcherAdjuster"); //eh 1
        shootAdjuster = hw.get(CRServo.class, "shootAdjuster");
        //topShootMover = hw.get(Servo.class,"topShootMover");
    }
    /*public RobotHardware(HardwareMap hw){
        try {
            spinner = hw.get(DcMotorEx.class, "spinner");

        } catch (Exception e) {
            //telemetry.addLine("Spinner No Work");
        }
        try {
            pickup = hw.get(DcMotorEx.class, "pickup");


        } catch (Exception e) {
            //telemetry.addLine("Pickup No Work");

        }
        try {
            outsideInTakeLeft = hw.get(CRServo.class, "leftMiniIntake");
            outsideInTakeRight = hw.get(CRServo.class, "rightMiniIntake");

        } catch (
                Exception e) {
            //telemetry.addLine("Outside intakes no work");
        }
        try {
            bangBang = hardwareMap.get(DcMotorEx.class,"shootBang");

        } catch (Exception e){
            //telemetry.addLine ("ShootBang No Work");
        }


        try {
            flipperUpper = hardwareMap.get(CRServo.class, "flipperUpper");

        } catch (Exception e){
            //telemetry.addLine("FlipperUpper No Work");
        }
        try {
            blockerWheelLeft = hardwareMap.get(CRServo.class,"blockLeft");
            blockerWheelRight = hardwareMap.get(CRServo.class,"blockRight");
        } catch (Exception e){
            //telemetry.addLine("both blocker wheels not work");
        }
        try {

            launchAdjuster = hardwareMap.get(Servo.class,"launcherAdjuster");
        } catch (Exception e){
            //telemetry.addLine("launchAdjuster no work");
        }
        try {
            topShootMover = hardwareMap.get(Servo.class,"topShootMover");
        } catch (Exception e){
            //telemetry.addLine("topShootMover no Work");
        }
        try {
            bangBang.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        } catch (Exception e){
            //telemetry.addLine("BangBang No Work");
        }
    }*/
}
