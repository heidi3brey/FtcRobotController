package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class RobotHardware {
    public CRServo outsideInTakeLeft;
    public CRServo outsideInTakeRight;
    public DcMotorEx spinner;
    public DcMotorEx pickup;
    public DcMotorEx bangBang;
    public CRServo flipperUpper;
    public CRServo blockerWheelLeft;
    public CRServo blockerWheelRight;
    public Servo launchAdjuster;
    //public Servo topShootMover;
    public RobotHardware(HardwareMap hw) {
        spinner = hw.get(DcMotorEx.class, "spinner");
        pickup = hw.get(DcMotorEx.class, "pickup");
        //outsideInTakeLeft = hw.get(CRServo.class, "leftMiniIntake");
        outsideInTakeRight = hw.get(CRServo.class, "rightMiniIntake");
        outsideInTakeLeft = hw.get(CRServo.class, "outsideLeft");
        //outsideInTakeRight = hw.get(CRServo.class, "outsideRight");

        bangBang = hw.get(DcMotorEx.class,"shootBang");

        flipperUpper = hw.get(CRServo.class,"flipperUpper");
        blockerWheelLeft = hw.get(CRServo.class,"blockLeft");
        blockerWheelRight = hw.get(CRServo.class,"blockRight");
        launchAdjuster = hw.get(Servo.class,"launcherAdjuster");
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
