package org.firstinspires.ftc.teamcode.mechanisms;

public class armFlipper {

    private RobotHardware robot;
    private static final double DOWN_POS = 0.458;
    private static final double UP_POS = 0.8;
    public armFlipper(RobotHardware robot){

        this.robot = robot;
    }

    //la is the launch angle
    // sv is the shoot velocity which is set in telemain
    public void execute() {
        robot.flower.setPosition(DOWN_POS);
    }
    public void stop() {
        robot.flower.setPosition(UP_POS);

    }
}
