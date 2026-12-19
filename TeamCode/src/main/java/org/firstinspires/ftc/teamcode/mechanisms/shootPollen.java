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
        robot.pickup.setPower(1);
        robot.spinner.setPower(1);
        //robot.pusheruper.setPosition(1);
        robot.swatter.setVelocity(-900);
        //if (Math.abs(robot.bangBang.getVelocity()) >= Math.abs(sv) - 30){
        if(robot.bangBang.getVelocity()>=(sv - 30)){
            robot.blockerWheelLeft.setPower(-1);
            robot.blockerWheelRight.setPower(1);
            robot.launchAdjuster.setPosition(la);
        }

    }
    // Spin up shooter and set angle
    public void start(double la, double sv) {
        robot.launchAdjuster.setPosition(la);
        robot.bangBang.setVelocity(sv);
    }
    public void stop(boolean semiStop) {
         robot.pickup.setPower(0);
         robot.spinner.setPower(0);

         robot.blockerWheelRight.setPower(0);
         robot.blockerWheelLeft.setPower(0);

         if (semiStop){

         } else {
             robot.bangBang.setVelocity(0);
         }
    }

}
