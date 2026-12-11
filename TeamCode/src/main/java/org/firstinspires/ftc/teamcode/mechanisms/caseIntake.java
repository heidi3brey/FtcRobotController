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

    private RobotHardware robot;


    public caseIntake(RobotHardware robot){
        this.robot = robot;
    }

    public void execute() {
        robot.pickup.setPower(1);
        robot.spinner.setPower(-1);
        robot.outsideInTakeRight.setPower(1);
        robot.outsideInTakeLeft.setPower(1);
        if (robot.blockerWheelRight != null){
            robot.blockerWheelRight.setPower(1);
        }
        if (robot.blockerWheelLeft != null) {
            robot.blockerWheelLeft.setPower(1);
        }


        //telemetry.update();

    }
}


