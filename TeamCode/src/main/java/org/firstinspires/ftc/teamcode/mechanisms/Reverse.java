package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

public class Reverse {
    private RobotHardware robot;
    public Reverse(RobotHardware robot){
        this.robot = robot;
    }

    public void execute() {
        //two motors and servos reverse
        //robot.pickup.setPower(-0.5);
        robot.spinner.setPower(-0.5);
        robot.intakeRight.setPower(-1);
        robot.intakeLeft.setPower(1);
      //  robot.blockerWheelLeft.setPower(-0.50);
    }
}
