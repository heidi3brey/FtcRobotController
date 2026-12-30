package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;


public class caseIntake {

    private RobotHardware robot;


    public caseIntake(RobotHardware robot){
        this.robot = robot;
    }

    public void execute() {
     //   robot.pickup.setPower(1);
        robot.spinner.setPower(1);
        robot.intakeRight.setPower(1);
        robot.intakeLeft.setPower(-1);
        //robot.blockerWheelLeft.setPower(0.2);
        //robot.blockerWheelRight.setPower(-0.2);//TODO program as continous
        //robot.pusheruper.setPosition(1);
        //robot.swatter.setVelocity(0);

        robot.launchAdjuster.setPosition(0.7);
    }
}


