package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
@Disabled

public class offState {

    private RobotHardware robot;

    public offState(RobotHardware robot){
        this.robot = robot;
    }

    public void execute() {
        robot.pickup.setPower(0);
        robot.spinner.setPower(0);
        robot.outsideInTakeRight.setPower(0);
        robot.outsideInTakeLeft.setPower(0);
        robot.blockerWheelLeft.setPower(0);
        robot.blockerWheelRight.setPower(0);
        robot.launchAdjuster.setPosition(1);
    }
}
