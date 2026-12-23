package org.firstinspires.ftc.teamcode.mechanisms;

public class shootNector {

    private RobotHardware robot;
    public shootNector(RobotHardware robot){

        this.robot = robot;
    }

    //la is the launch angle
    // sv is the shoot velocity which is set in telemain
    public void execute(double la, double sv) {
        //do we want a check to have velocity of shoot motor before shooting?
        robot.bangBang.setVelocity(sv);
        robot.pickup.setPower(1);
        robot.spinner.setPower(-1);
        //robot.pusheruper.setPosition(1);
        //if (Math.abs(robot.bangBang.getVelocity()) >= Math.abs(sv) - 30){
        if(robot.bangBang.getVelocity()>=(sv - 30)){
            robot.blockerWheelLeft.setPower(-1);
            //robot.blockerWheelRight.setPower(1);
            robot.launchAdjuster.setPosition(la);
        }

    }
}
