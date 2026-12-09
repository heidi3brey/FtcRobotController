package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@Disabled
public class caseIntake {
    private HardwareMap hardwareMap;
    private Telemetry telemetry;
    public CRServo outsideInTakeLeft;
    public CRServo outsideInTakeRight;
    public DcMotorEx spinner;
    public DcMotorEx pickup;

    public caseIntake(HardwareMap hardwareMap, Telemetry telemetry){
        this.hardwareMap = hardwareMap;
        this.telemetry = telemetry;
    }

    public void execute() {


        try {
            spinner = hardwareMap.get(DcMotorEx.class, "spinner");

        } catch (Exception e) {
            telemetry.addLine("Spinner No Work");
        }
        try {
            pickup = hardwareMap.get(DcMotorEx.class, "pickup");


        } catch (Exception e) {
            telemetry.addLine("Pickup No Work");

        }
        try {
            outsideInTakeLeft = hardwareMap.get(CRServo.class, "leftMiniIntake");
            outsideInTakeRight = hardwareMap.get(CRServo.class, "rightMiniIntake");

        } catch (
                Exception e) {
            telemetry.addLine("Outside intakes no work");
        }

        pickup.setPower(0.5);
        spinner.setPower(-1);
        outsideInTakeRight.setPower(1);
        outsideInTakeLeft.setPower(1);
        telemetry.addData("Pick up motor power: ", pickup.getPower());
        telemetry.addData("Spinner motor power: ", -spinner.getPower());
        telemetry.addData("Left Intake", outsideInTakeLeft.getPower());
        telemetry.addData("Right Intake", outsideInTakeRight.getPower());
        telemetry.update();

    }
}


