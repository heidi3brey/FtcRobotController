package org.firstinspires.ftc.teamcode.mechanisms;

public class shootPollen {
    private RobotHardware robot;
    public shootPollen(RobotHardware robot){

        this.robot = robot;
    }

    //la is the launch angle
    // sv is the shoot velocity which is set in telemain
    public void execute(double la, double sv) {
        //do we want a check to have velocity of shoot motor before shooting?
        robot.bangBang.setVelocity(sv);
        if (Math.abs(robot.bangBang.getVelocity()) >= Math.abs(sv) - 30){
        //if(robot.bangBang.getVelocity()>=(sv - 30)){
            robot.blockerWheelLeft.setPower(-0.2);
            robot.blockerWheelRight.setPower(-0.2);
            robot.launchAdjuster.setPosition(la);
        }

    }

}
