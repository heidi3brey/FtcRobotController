package org.firstinspires.ftc.teamcode.mechanisms;

import static java.lang.Math.abs;

import com.qualcomm.robotcore.util.ElapsedTime;

//shootPollen
//
//Controls target velocity.
//Monitors actual velocity.
//Controls blockerWheelLeft.
//Handles feeding and recovery.
//Tracks completed feed cycles.
public class shootPollen {
    private RobotHardware robot;
    public enum ShootState { IDLE, SPINUP, READY, FEEDING, RECOVERING }
    private ShootState shootState = ShootState.IDLE;
    private final ElapsedTime stateTimer = new ElapsedTime();
    private final ElapsedTime stableTimer = new ElapsedTime();
    private  boolean gatlingMode = false;
    private boolean gatlingReady = false;
    private double targetVelocity = -950;
    private static final double VELOCITY_TOLERANCE = 30; // ticks/sec, tune
    private static final double STABLE_TIME = 0.10;       // seconds, tune
    private static final double FEED_TIME = 0.15;         // seconds, tune
    private static final double MIN_RECOVERY_TIME = 0.10; // seconds, tune
    private static final double BLOCKER_POWER = -1;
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
        robot.shootAdjuster.setPower(la);
        robot.blockerWheelLeft.setPower(-0.6);
        //if (Math.abs(robot.bangBang.getVelocity()) >= Math.abs(sv) - 30){
        if(robot.bangBang.getVelocity()>=abs((sv - 30))){
            robot.blockerWheelLeft.setPower(-0.6);
            //robot.blockerWheelRight.setPower(1);
         //  robot.launchAdjuster.setPosition(la);
        }

    }
    public void executeAuto(double la, double sv) {
        //TODO add in variables for acutal bangBang.getVelocity() and shooterReady sv with tollerance
            // double actualVelocity = robot.bangBang.getVelocity();
            // boolean shooterReady = Math.abs(actualVelocity - sv) <= 30;
        //do we want a check to have velocity of shoot motor before shooting?
        robot.bangBang.setVelocity(sv);
        robot.pickup.setPower(0.5);
        robot.spinner.setPower(0.5);
        //robot.pusheruper.setPosition(1);
        robot.swatter.setVelocity(-900);
        robot.shootAdjuster.setPower(la+200);
        //TODO do we want to turn off blockerwheel here and only have below if at speed?
      //  robot.blockerWheelLeft.setPower(-0.6);
        //if (Math.abs(robot.bangBang.getVelocity()) >= Math.abs(sv) - 30){
        if( Math.abs(robot.bangBang.getVelocity())>=(Math.abs((sv) - 30))){
            robot.blockerWheelLeft.setPower(-0.6);
            //robot.blockerWheelRight.setPower(1);
            //  robot.launchAdjuster.setPosition(la);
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

         //robot.blockerWheelRight.setPower(0);
         robot.blockerWheelLeft.setPower(0);

         if (semiStop){

         } else {
             robot.bangBang.setVelocity(0);
         }
    }
    public ShootState getState() { return shootState; }
    public double getTargetVelocity() { return targetVelocity; }
    public boolean isShooterAtSpeed() {
        return Math.abs(robot.bangBang.getVelocity() - targetVelocity)
                <= VELOCITY_TOLERANCE;
    }

    public void startShooting(double velocity) {
        targetVelocity = velocity;
        robot.bangBang.setVelocity(targetVelocity);
        robot.blockerWheelLeft.setPower(0);
        shootState = ShootState.SPINUP;
        stateTimer.reset();
        stableTimer.reset();
    }
    public void startGatlingMode(double velocity) {
        startShooting(velocity);
        gatlingMode = true;
        gatlingReady = false;
    }

    public void stopShooting(boolean stopMotor) {
        shootState = ShootState.IDLE;
        gatlingMode = false;
        gatlingReady = false;
        robot.blockerWheelLeft.setPower(0);

        if (stopMotor) robot.bangBang.setVelocity(0);
    }

    public void update() {
        if (gatlingMode) {
            if (!gatlingReady && isShooterAtSpeed()) {
                gatlingReady = true;
            }

            if (gatlingReady) {
                shootState = ShootState.FEEDING;
                robot.blockerWheelLeft.setPower(
                        BLOCKER_POWER
                );
            } else {
                shootState = ShootState.SPINUP;
                robot.blockerWheelLeft.setPower(0);
                return;
            }
        }
        boolean atSpeed = isShooterAtSpeed();
        switch (shootState) {
            case IDLE:
                robot.blockerWheelLeft.setPower(0);
                break;
            case SPINUP:
                robot.blockerWheelLeft.setPower(0);
                if (atSpeed && stateTimer.seconds() >=2.0) {
                    stableTimer.reset();
                    shootState = ShootState.READY;
                }
                break;
            case READY:
                robot.blockerWheelLeft.setPower(0);
                if (!atSpeed) {
                    shootState = ShootState.SPINUP;
                } else if (stableTimer.seconds() >= STABLE_TIME) {
                    stateTimer.reset();
                    shootState = ShootState.FEEDING;
                }
                break;
            case FEEDING:
                if (stateTimer.seconds() < FEED_TIME) {
                    robot.blockerWheelLeft.setPower(BLOCKER_POWER);
                } else {
                    robot.blockerWheelLeft.setPower(0);
                    stateTimer.reset();
                    shootState = ShootState.RECOVERING;
                }

                break;
            case RECOVERING:
                robot.blockerWheelLeft.setPower(0);
                if (stateTimer.seconds() >= MIN_RECOVERY_TIME && atSpeed) {
                    stableTimer.reset();
                    shootState = ShootState.READY;
                }
                break;
        }
    }
}
