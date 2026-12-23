package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;


public class offState {

    private RobotHardware robot;

    public offState(RobotHardware robot){
        this.robot = robot;
    }

    public void execute() {
        //motors
        robot.pickup.setPower(0);
        robot.spinner.setPower(0);

        //servos
        robot.intakeRight.setPower(0);
        robot.intakeLeft.setPower(0);
        robot.blockerWheelLeft.setPower(0);
        //robot.blockerWheelRight.setPower(0);
        robot.launchAdjuster.setPosition(0.7);
    }
}
