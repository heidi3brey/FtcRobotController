# BioBuzz Shooter PIDF Tuning: Student Practice Guide

**Purpose:** After completing `SHOOTER_REFACTOR_GUIDE.md`, determine whether the existing `bangBang` velocity controller needs tuning. Aim for quick spin-up, small velocity error, and consistent recovery between shots.

**Keep the existing files.** Commit changes to GitHub rather than making another `shootPollen.java`.

## What PIDF means
- **P (proportional):** corrects current velocity error.
- **I (integral):** corrects persistent accumulated error, but can cause overshoot.
- **D (derivative):** reacts to changing error and may amplify noisy measurements.
- **F (feedforward):** supplies an estimated baseline command for the requested velocity.

Your `RobotHardware` maps `bangBang` as a `DcMotorEx` named `shootBang`; `shootPollen` and TeleOp already use `setVelocity()` with negative target values. The FTC SDK provides `getVelocity()` (ticks/second), `getPIDFCoefficients(RUN_USING_ENCODER)`, and `setVelocityPIDFCoefficients(p,i,d,f)`.

## Stage 0: Safety and baseline
- [ ] Commit/push current working code; optionally create branch `shooter-pidf-tuning`.
- [ ] Place robot securely on a stand, clear the launch path, use eye protection, and keep hands away from spinning mechanisms.
- [ ] Test **without balls first**. Have a mentor ready to stop the OpMode.
- [ ] Confirm the motor's encoder is connected, velocity readings are nonzero and correctly signed, and the motor type/encoder ticks are configured correctly in the robot configuration.
- [ ] Record the battery voltage and target speed (for example, the existing `-950` ticks/s). Do not assume `-950` is achievable with every battery.
- [ ] Keep blocker OFF during initial tuning to isolate the shooter motor.

### Baseline observations
- [ ] Time from motor start until it enters your shooting tolerance.
- [ ] Actual speed after stabilizing (is it consistently above/below target?).
- [ ] How much speed falls during one shot and how long it takes to recover.
- [ ] Whether speed oscillates around target.

**Discuss:** If the shooter cannot reach its target even at full available output, would changing PIDF alone fix a weak battery, mechanical drag, or an unrealistic target?

## Stage 1: Read the existing PIDF values (do NOT overwrite them yet)
In `BiobuzzTeleMain.java`, add imports:

```java
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
```

In `init()`, after `robot = new RobotHardware(hardwareMap);`, add:

```java
PIDFCoefficients original = robot.bangBang.getPIDFCoefficients(
        DcMotor.RunMode.RUN_USING_ENCODER);
telemetry.addData("Shooter PIDF original", "P %.3f I %.3f D %.3f F %.3f",
        original.p, original.i, original.d, original.f);
telemetry.addData("Shooter mode", robot.bangBang.getMode());
```

- [ ] Write down all four original values and the motor mode.
- [ ] Check whether the motor uses `RUN_USING_ENCODER`. If not, review the team's initialization and encoder configuration before changing the mode. For a dedicated shooter setup, an intentional configuration is:

```java
robot.bangBang.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
```

**Do not reset the encoder or change direction blindly.** Keep the negative velocity convention consistent with the existing code.

## Stage 2: Add useful telemetry
Inside TeleOp `loop()`, before `telemetry.update()`:

```java
double actual = robot.bangBang.getVelocity();
double target = currentShootVelocity;
telemetry.addData("Shooter target ticks/s", target);
telemetry.addData("Shooter actual ticks/s", actual);
telemetry.addData("Shooter error ticks/s", target - actual);
telemetry.addData("Shooter absolute error", Math.abs(target - actual));
```

- [ ] Confirm target and actual use the **same units and sign**.
- [ ] If your new `shootPollen` owns the target, read it from `shootPollen.getTargetVelocity()` instead of a stale TeleOp variable.
- [ ] Make sure no other class changes shooter power, mode, or velocity during this test.

## Stage 3: Decide whether tuning is needed
If the motor reaches speed promptly, holds it within your chosen tolerance, and recovers before the next feed, **keep the existing PIDF**. The feeder state machine may be the main improvement.

If not, identify the symptom:

| Symptom | Investigate first |
|---|---|
| Never reaches target | Battery voltage, motor/encoder config, friction, achievable maximum velocity |
| Consistent error below target | Feedforward and proportional response |
| Large overshoot or oscillation | Excessive feedback gains, measurement noise |
| Slow recovery after a ball | Controller response, available torque/current, ball load and flywheel inertia |

## Stage 4: Optional controlled PIDF experiment
**Only do this after saving the original values.** Change one coefficient at a time, test without balls, and revert immediately if behavior worsens.

In a dedicated tuning OpMode or in initialization (not every `loop()`), the SDK supports:

```java
robot.bangBang.setVelocityPIDFCoefficients(p, i, d, f);
```

Here `p`, `i`, `d`, `f` must be **measured or deliberately chosen numeric values**. Do not paste this line with undefined variables. Prefer a dedicated tuning OpMode so competition TeleOp is not accidentally altered.

Suggested student procedure:
1. Record the original P, I, D, F and baseline performance.
2. Keep I and D at their original values initially; do not zero them without a reason.
3. Evaluate whether feedforward is appropriate using the FTC/REV guide and a measured maximum velocity, not an invented constant.
4. Test a small, controlled change in **one** coefficient at a time; compare the same target, battery condition, and test duration.
5. If P is increased, watch for overshoot/oscillation. If a change makes behavior worse, restore the original value.
6. Re-test with single balls, then multiple balls, after no-ball behavior is stable.

**Important:** REV's FTC/related guidance discusses estimating an initial F from maximum measured velocity (`F = 32767 / maxV`) in the controller's units. This is a starting estimate, **not a guaranteed correct value**. Verify applicability to your FTC hub, firmware, motor configuration, and control mode before using it. Measure `maxV` with the actual loaded mechanism and a healthy battery using an appropriately supervised test. Do not mix RPM and encoder ticks/second.

### Example of reading back a proposed change
```java
// In a tuning-only setup, after selecting real numeric values:
// robot.bangBang.setVelocityPIDFCoefficients(chosenP, chosenI, chosenD, chosenF);
PIDFCoefficients after = robot.bangBang.getPIDFCoefficients(
        DcMotor.RunMode.RUN_USING_ENCODER);
telemetry.addData("PIDF after", "P %.3f I %.3f D %.3f F %.3f",
        after.p, after.i, after.d, after.f);
```

FTC notes that PIDF changes are mode/port specific and do not survive a hub power cycle unless your code applies them again. Once a tested set is chosen, apply it **once during shooter initialization** and document the values in GitHub.

## Stage 5: Compare results

| Test | Battery V | Target ticks/s | P | I | D | F | Spin-up s | Steady error ticks/s | Recovery s | Notes |
|---|---|---|---|---|---|---|---|---|---|---|
| Original | | | | | | | | | | |
| Trial 1 | | | | | | | | | | |
| Trial 2 | | | | | | | | | | |

- [ ] Compare accuracy **and** recovery time, not only maximum speed.
- [ ] Use the same velocity tolerance and feeder timing across comparisons.
- [ ] Test at different reasonable battery levels before concluding the change helps.
- [ ] Keep the original values if no change is consistently better.

## Stage 6: Integration and GitHub
- [ ] Keep `shootPollen` responsible for when to feed; keep PIDF setup in a single initialization location (for example a dedicated `configureShooter()` method in `RobotHardware`).
- [ ] Avoid repeatedly setting PIDF inside `update()`.
- [ ] Verify Auto and TeleOp both use the same shooter configuration and target conventions.
- [ ] Test stop behavior, feeder gate, single-shot and repeated-shot recovery.
- [ ] Commit only verified settings; include original values and test evidence in the commit or issue.

**Team discussion:** Is a faster recovery worth it if the velocity overshoots and shots become less consistent? What measurement proves the new settings are better?

## Sources
- FIRST Tech Challenge, [Changing PIDF Coefficients](https://ftc-docs.firstinspires.org/programming_resources/shared/pidf_coefficients/pidf-coefficients.html).
- FTC SDK `DcMotorEx` [API reference](https://javadoc.io/static/org.firstinspires.ftc/RobotCore/11.0.0/com/qualcomm/robotcore/hardware/DcMotorEx.html).
- REV Robotics, [PIDF Tuning Guide](https://docs.revrobotics.com/first-global/fgc-pid) (check controller/season applicability before using its numerical formula).
