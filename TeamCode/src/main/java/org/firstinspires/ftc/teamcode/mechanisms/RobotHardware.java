package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class RobotHardware {
    public CRServo outsideInTakeLeft;
    public CRServo outsideInTakeRight;
    public DcMotorEx spinner;
    public DcMotorEx pickup;
    public RobotHardware(HardwareMap hw){
        try {
            spinner = hw.get(DcMotorEx.class, "spinner");

        } catch (Exception e) {
            telemetry.addLine("Spinner No Work");
        }
        try {
            pickup = hw.get(DcMotorEx.class, "pickup");


        } catch (Exception e) {
            telemetry.addLine("Pickup No Work");

        }
        try {
            outsideInTakeLeft = hw.get(CRServo.class, "leftMiniIntake");
            outsideInTakeRight = hw.get(CRServo.class, "rightMiniIntake");

        } catch (
                Exception e) {
            telemetry.addLine("Outside intakes no work");
        }
    }
}
