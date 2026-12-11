package org.firstinspires.ftc.teamcode.mechanisms;

public class shootPollen {
    private RobotHardware robot;
    public shootPollen(RobotHardware robot){
        this.robot = robot;
    }
    public void execute() {





        robot.blockerWheelLeft.setPower(0.2);
        robot.blockerWheelRight.setPower(0.2);

        //telemetry.update();

    }

}
