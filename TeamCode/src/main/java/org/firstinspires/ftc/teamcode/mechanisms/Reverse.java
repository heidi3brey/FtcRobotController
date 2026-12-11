package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

public class Reverse {
    private RobotHardware robot;
    public Reverse(RobotHardware robot){
        this.robot = robot;
    }

    public void execute() {
        robot.pickup.setPower(-0.5);
        robot.spinner.setPower(1);
        robot.outsideInTakeRight.setPower(0);
        robot.outsideInTakeLeft.setPower(0);
    }
}
