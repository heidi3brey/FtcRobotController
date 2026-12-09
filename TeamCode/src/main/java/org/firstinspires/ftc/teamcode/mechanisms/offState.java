package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
@Disabled

public class offState {
    private caseIntake caseIntake;
    /*public offState (caseIntake caseIntake){
        this.caseIntake = caseIntake;
    }*/
    public void execute() {

        caseIntake.pickup.setPower(0.5);
        caseIntake.spinner.setPower(-1);
        caseIntake.outsideInTakeRight.setPower(1);
        caseIntake. outsideInTakeLeft.setPower(1);
        telemetry.addData("Pick up motor power: ", caseIntake.pickup.getPower());
        telemetry.addData("Spinner motor power: ", -caseIntake.spinner.getPower());
        telemetry.addData("Left Intake", caseIntake.outsideInTakeLeft.getPower());
        telemetry.addData("Right Intake", caseIntake.outsideInTakeRight.getPower());
        telemetry.update();
    }
}
