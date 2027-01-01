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
 * Multi-device diagnostic. A/B toggle the selected motor/CR servo on in either
 * direction. It keeps running when you select another device. Y stops the
 * selected powered device; X stops ALL powered devices.
 * Position servos move in 0.02 steps on A/B taps.
 * CAUTION: simultaneous mechanisms can collide. Test with robot secured.
 */
@Disabled

@TeleOp(name = "HardwareGroupTest", group = "Diagnostics")
public class HardwareGroupTest extends OpMode {
    private static final double DEFAULT_POWER = 0.20;
    private static final double POWER_STEP = 0.05;
    private static final double SERVO_STEP = 0.02;
    private static final double SHOOTER_POWER_REFERENCE = -0.85;
    private static final double SHOOTER_VELOCITY_DEFAULT = -900.0;
    private static final double SHOOT_ADJUSTER_DEFAULT = -1.0;
    // These are general servo limits, NOT mechanism-specific safe limits.
    private static final double SERVO_MIN = 0.0;
    private static final double SERVO_MAX = 1.0;

    private final String[] names = {
        "spinner", "pickup", "shootBang", "swatter", "intakeLeft",
        "intakeRight", "blockLeft", "shootAdjuster", "flower", "launcherAdjuster"
    };
    private RobotHardware robot;
    private DcMotorEx[] motors;
    private CRServo[] crServos;
    private Servo[] servos;
    private final double[] levels = new double[10];
    // 0 stopped, +1 A direction, -1 B direction; positional servos do not latch.
    private final int[] running = new int[8];
    private int selected = 0;
    private boolean oldUp, oldDown, oldLeft, oldRight, oldA, oldB, oldX, oldY;
    private boolean locked = true;

    @Override public void init() {
        robot = new RobotHardware(hardwareMap);
        motors = new DcMotorEx[] {robot.spinner, robot.pickup,robot.blockerWheelLeft, robot.bangBang, robot.swatter};
        crServos = new CRServo[] {robot.intakeLeft, robot.intakeRight,
                 robot.shootAdjuster};
        servos = new Servo[] {robot.flower, robot.launchAdjuster};
        for (int i = 0; i < levels.length; i++) levels[i] = DEFAULT_POWER;
        levels[2] = Math.abs(SHOOTER_POWER_REFERENCE);
        levels[7] = Math.abs(SHOOT_ADJUSTER_DEFAULT);
        stopAll();
        telemetry.addLine("GROUP TEST: multiple mechanisms can run together.");
        telemetry.addLine("Secure robot, clear mechanisms, press START.");
        telemetry.update();
    }

    @Override public void start() {
        stopAll();
        robot.bangBang.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    @Override public void loop() {
        boolean up = gamepad1.dpad_up, down = gamepad1.dpad_down;
        boolean left = gamepad1.dpad_left, right = gamepad1.dpad_right;
        boolean a = gamepad1.a, b = gamepad1.b, x = gamepad1.x, y = gamepad1.y;
        boolean upTap = up && !oldUp, downTap = down && !oldDown;
        boolean aTap = a && !oldA, bTap = b && !oldB;

        // X is a latched all-stop. Re-arm with all A/B/X/Y released.
        if (x && !oldX) {
            stopAll();
            locked = true;
        }
        if (locked && !x && !a && !b && !y) locked = false;
        if (upTap || downTap) {
            selected = (selected + (upTap ? 1 : -1) + names.length) % names.length;
        }
        if (right && !oldRight) levels[selected] = clamp(levels[selected] + POWER_STEP, 0, 1);
        if (left && !oldLeft) levels[selected] = clamp(levels[selected] - POWER_STEP, 0, 1);
        levels[selected] = Math.round(levels[selected] * 100.0) / 100.0;

        if (!locked) {
            if (y && !oldY && selected < 8) running[selected] = 0;
            if (selected < 8) {
                // Press same direction again to toggle off; opposite to reverse.
                if (aTap && !b) running[selected] = running[selected] == 1 ? 0 : 1;
                if (bTap && !a) running[selected] = running[selected] == -1 ? 0 : -1;
            } else {
                Servo servo = servos[selected - 8];
                if (aTap && !b) servo.setPosition(clamp(servo.getPosition() + SERVO_STEP, SERVO_MIN, SERVO_MAX));
                if (bTap && !a) servo.setPosition(clamp(servo.getPosition() - SERVO_STEP, SERVO_MIN, SERVO_MAX));
            }
        }

        // Apply ALL latched commands each loop. No other TeleOp mechanism code runs.
        for (int i = 0; i < 4; i++) {
            if (i == 2) {
                double velocity = running[i] * SHOOTER_VELOCITY_DEFAULT
                        * (levels[i] / Math.abs(SHOOTER_POWER_REFERENCE));
                motors[i].setVelocity(velocity);
            } else {
                motors[i].setPower(running[i] * levels[i]);
            }
        }
        for (int i = 0; i < 4; i++) {
            int index = i + 4;
            double defaultSign = index == 7 ? -1 : 1;
            crServos[i].setPower(running[index] * defaultSign * levels[index]);
        }

        telemetry.addLine("=== MULTI-DEVICE HARDWARE TEST ===");
        telemetry.addData("Selected", "%d/10 %s", selected + 1, names[selected]);
        telemetry.addData("Selected level", "%.2f", levels[selected]);
        telemetry.addLine("UP/DOWN select; LEFT/RIGHT adjust 0.05");
        telemetry.addLine("A toggle default direction; B toggle opposite");
        telemetry.addLine("Y stop selected; X STOP ALL (release to re-arm)");
        telemetry.addLine("Position servos: A/B step +/-0.02, no latch");
        telemetry.addData("Emergency lock", locked ? "ACTIVE" : "clear");
        telemetry.addLine("--- ALL DEVICE STATUS ---");
        for (int i = 0; i < 4; i++) {
            DcMotorEx m = motors[i];
            telemetry.addData((selected == i ? "> " : "  ") + names[i],
                    "%s lvl %.2f pwr %.2f pos %d vel %.0f",
                    state(running[i]), levels[i], m.getPower(), m.getCurrentPosition(), m.getVelocity());
        }
        for (int i = 0; i < 4; i++) {
            int index = i + 4;
            telemetry.addData((selected == index ? "> " : "  ") + names[index],
                    "%s default %s power %.2f", state(running[index]),
                    index == 7 ? "-1.00" : "0.20", crServos[i].getPower());
        }
        for (int i = 0; i < 2; i++) {
            int index = i + 8;
            telemetry.addData((selected == index ? "> " : "  ") + names[index],
                    "position %.3f default %s", servos[i].getPosition(),
                    index == 9 ? "0.38" : "not set");
        }
        telemetry.addLine("Shooter default: -900 ticks/s; power reference -0.85");
        telemetry.addLine("Shooter level adjusts velocity target proportionally.");
        telemetry.addLine("Encoder signs are not physical direction verification.");
        telemetry.update();

        oldUp = up; oldDown = down; oldLeft = left; oldRight = right;
        oldA = a; oldB = b; oldX = x; oldY = y;
    }

    private static String state(int command) {
        return command > 0 ? "A/ON" : command < 0 ? "B/ON" : "OFF";
    }
    private static double clamp(double value, double lo, double hi) {
        return Math.max(lo, Math.min(hi, value));
    }
    private void stopAll() {
        for (int i = 0; i < running.length; i++) running[i] = 0;
        if (motors != null) for (DcMotorEx m : motors) if (m != null) m.setPower(0);
        if (crServos != null) for (CRServo s : crServos) if (s != null) s.setPower(0);
    }
    @Override public void stop() { stopAll(); }
}
