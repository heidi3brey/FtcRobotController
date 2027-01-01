package org.firstinspires.ftc.teamcode.BiobuzzTele;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.mechanisms.RobotHardware;

/**
 * Single-device hardware diagnostic. Keep mechanisms clear before testing.
 * D-pad up/down: select device; left/right: change test power by 0.05.
 * Hold A/B: run DC motor or CR servo in opposite directions.
 * Tap A/B: move positional servo by 0.02; X: stop powered devices.
 * No device runs just because it is selected.
 */
@Disabled
@TeleOp(name = "HardwareTest", group = "Diagnostics")
public class HardwareTest extends OpMode {
    private static final double FALLBACK_POWER = 0.20;
    private static final double POWER_STEP = 0.05;
    private static final double POSITION_STEP = 0.02;
    private static final double SHOOTER_DEFAULT_POWER = -0.85; // TeleOp reference
    private static final double SHOOTER_DEFAULT_VELOCITY = -900; // ticks/sec
    private static final double SHOOT_ADJUSTER_DEFAULT_POWER = -1.0;
    // Adjust these if your mechanism has a narrower safe range.
    private static final double POSITION_MIN = 0.0;
    private static final double POSITION_MAX = 1.0;

    private final String[] names = {
        "spinner", "pickup", "shootBang","blockLeft",
        "intakeLeft", "intakeRight" , "shootAdjuster",
        "flower", "launcherAdjuster"
    };
    private RobotHardware robot;
    private DcMotorEx[] motors;
    private CRServo[] crServos;
    private Servo[] positionServos;
    private int selected = 0;
    private double[] testPower = new double[9];
    private boolean lastUp, lastDown, lastLeft, lastRight, lastA, lastB, lastX;
    private boolean emergencyStop = false;
    private boolean requireRelease = true;

    @Override public void init() {
        robot = new RobotHardware(hardwareMap);
        motors = new DcMotorEx[] {robot.spinner, robot.pickup,robot.bangBang, robot.blockerWheelLeft};
        crServos = new CRServo[] {robot.intakeLeft, robot.intakeRight,
                                  robot.shootAdjuster};
        positionServos = new Servo[] {robot.flower, robot.launchAdjuster};
        for (int i = 0; i < testPower.length; i++) testPower[i] = FALLBACK_POWER;
        testPower[2] = Math.abs(SHOOTER_DEFAULT_POWER);
        testPower[7] = Math.abs(SHOOT_ADJUSTER_DEFAULT_POWER);
        // Set only the launcher to its known TeleOp default; do not move flower on init.
        stopAllPowered();
        telemetry.addLine("HardwareTest ready. Clear all moving mechanisms.");
        telemetry.addLine("START enables testing; A/B must be held to run motors.");
        telemetry.update();
    }

    @Override public void start() {
        stopAllPowered();
        // Shooter velocity command requires encoder-based run mode.
        robot.bangBang.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    @Override public void loop() {
        boolean up = gamepad1.dpad_up, down = gamepad1.dpad_down;
        boolean left = gamepad1.dpad_left, right = gamepad1.dpad_right;
        boolean a = gamepad1.a, b = gamepad1.b, x = gamepad1.x;

        if (x && !lastX) {
            stopAllPowered();
            emergencyStop = true;
        }
        if ((up && !lastUp) || (down && !lastDown)) {
            stopAllPowered();
            selected = (selected + (up && !lastUp ? 1 : -1) + names.length) % names.length;
            emergencyStop = false;
            requireRelease = true;
        }
        if (right && !lastRight) testPower[selected] = clamp(testPower[selected] + POWER_STEP, 0, 1);
        if (left && !lastLeft) testPower[selected] = clamp(testPower[selected] - POWER_STEP, 0, 1);
        testPower[selected] = Math.round(testPower[selected] * 100.0) / 100.0;

        // Releasing X and then pressing A or B re-arms the selected device.
        if (emergencyStop && !x && !a && !b) emergencyStop = false;
        if (!a && !b) requireRelease = false;
        boolean allowRun = !emergencyStop && !x && !requireRelease;
        int command = (a == b || !allowRun) ? 0 : (a ? 1 : -1);
        telemetry.addLine("=== HARDWARE TEST: ONE DEVICE ===");
        telemetry.addData("Selected", "%d/%d: %s", selected + 1, names.length, names[selected]);
        telemetry.addData("Test power magnitude", "%.2f", testPower[selected]);
        telemetry.addData("Command", command > 0 ? "A" : command < 0 ? "B" : "STOP");

        if (selected < 4) {
            DcMotorEx motor = motors[selected];
            // For shooter, A uses the signed TeleOp velocity default (-900).
            // The +/-0.05 power adjustment scales that default's magnitude.
            if (selected == 2) {
                double requested = command * SHOOTER_DEFAULT_VELOCITY
                        * (testPower[selected] / Math.abs(SHOOTER_DEFAULT_POWER));
                motor.setVelocity(requested);
                telemetry.addData("Default power (reference)", "%.2f", SHOOTER_DEFAULT_POWER);
                telemetry.addData("Default velocity (ticks/s)", "%.0f", SHOOTER_DEFAULT_VELOCITY);
                telemetry.addData("Control mode", "VELOCITY (power adjusts target scale)");
                telemetry.addData("Commanded velocity (ticks/s)", "%.1f", requested);
            } else {
                motor.setPower(command * testPower[selected]);
                telemetry.addData("Default power", "%.2f (fallback)", FALLBACK_POWER);
                telemetry.addData("Control mode", "POWER");
            }
            telemetry.addData("Configured motor direction", motor.getDirection());
            telemetry.addData("Commanded power / reported power", "%.2f", motor.getPower());
            telemetry.addData("Encoder position (ticks)", motor.getCurrentPosition());
            double velocity = motor.getVelocity();
            telemetry.addData("Actual velocity (ticks/s)", "%.1f", velocity);
            telemetry.addData("Encoder sign", velocity > 1 ? "POSITIVE" : velocity < -1 ? "NEGATIVE" : "STILL/NEAR ZERO");
            telemetry.addLine("Encoder sign is NOT proof of physical direction.");
        } else if (selected < 7) {
            CRServo servo = crServos[selected - 4];
            // A follows the configured negative default for shootAdjuster.
            double sign = selected == 7 ? -1 : 1;
            servo.setPower(command * sign * testPower[selected]);
            telemetry.addData("Default power", selected == 7 ? "-1.00 (TeleOp)" : "0.20 (fallback)");
            telemetry.addData("Configured servo direction", servo.getDirection());
            telemetry.addData("Commanded/reported power", "%.2f", servo.getPower());
            telemetry.addLine("CR servos do not report encoder velocity/position.");
        } else {
            Servo servo = positionServos[selected -7];
            // Edge-triggered steps: no continuous movement while holding button.
            if (allowRun && a && !lastA && !b)
                servo.setPosition(clamp(servo.getPosition() + POSITION_STEP, POSITION_MIN, POSITION_MAX));
            if (allowRun && b && !lastB && !a)
                servo.setPosition(clamp(servo.getPosition() - POSITION_STEP, POSITION_MIN, POSITION_MAX));
            telemetry.addData("Default position", selected == 9 ? "0.38 (TeleOp)" : "not defined");
            telemetry.addData("Commanded position", "%.3f", servo.getPosition());
            telemetry.addData("Position step", "%.2f", POSITION_STEP);
            telemetry.addData("Position limits", "%.2f to %.2f", POSITION_MIN, POSITION_MAX);
            telemetry.addLine("Servo position is commanded, not measured.");
        }
        telemetry.addLine("UP/DOWN select | LEFT/RIGHT power +/-0.05");
        telemetry.addLine("Hold A/B for motor or CR servo; tap A/B for position servo");
        telemetry.addLine("X emergency stop powered devices");
        if (emergencyStop || requireRelease) telemetry.addLine("STOP ACTIVE: release A/B to re-arm");
        telemetry.update();

        lastUp = up; lastDown = down; lastLeft = left; lastRight = right;
        lastA = a; lastB = b; lastX = x;
    }

    private void stopAllPowered() {
        if (motors != null) for (DcMotorEx motor : motors) if (motor != null) motor.setPower(0);
        if (crServos != null) for (CRServo servo : crServos) if (servo != null) servo.setPower(0);
    }
    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
    @Override public void stop() { stopAllPowered(); }
}
