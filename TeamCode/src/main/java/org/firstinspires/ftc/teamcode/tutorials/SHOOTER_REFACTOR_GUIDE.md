# BioBuzz Shooter Refactor: Student Practice Guide

**Goal:** Shoot quickly and consistently by feeding only when the shooter wheel is at speed. Keep the existing `shootPollen.java`; GitHub already preserves history.

**Files:** `mechanisms/shootPollen.java`, `BiobuzzTele/BiobuzzTeleMain.java`, then `BiobuzzAuto/BiobuzzAutoMain.java`. Review `RobotHardware.java` but do not change PIDF yet.

## Before coding
- [ ] Commit the current working code (or confirm the last practice commit is pushed).
- [ ] Make a branch such as `shooter-velocity-gating` if the team uses branches.
- [ ] Confirm the robot is on a stand, shooting area is clear, and a mentor supervises tests.
- [ ] Record current target velocity, actual velocity, and how many balls feed per blocker activation.

## 1. Understand the current bug
In `shootPollen.execute()` and `executeAuto()`, `blockerWheelLeft.setPower(-0.6)` is called **before** the velocity `if`. That allows feeding before the wheel is ready. The comparison `getVelocity() >= abs(sv - 30)` is also wrong for a negative target such as `-950`.

**Discuss:** What should happen when actual velocity is `-800` and target is `-950`?

- [ ] Find both lines in the existing class.
- [ ] Do not simply change the `if`: the blocker needs a timed feed-and-recovery sequence.

## 2. Add imports, states, and settings in `shootPollen.java`
Add this import:

```java
import com.qualcomm.robotcore.util.ElapsedTime;
```

Inside the class add:

```java
public enum ShootState { IDLE, SPINUP, READY, FEEDING, RECOVERING }
private ShootState shootState = ShootState.IDLE;
private final ElapsedTime stateTimer = new ElapsedTime();
private final ElapsedTime stableTimer = new ElapsedTime();
private double targetVelocity = -950;
private static final double VELOCITY_TOLERANCE = 30; // ticks/sec, tune
private static final double STABLE_TIME = 0.10;       // seconds, tune
private static final double FEED_TIME = 0.15;         // seconds, tune
private static final double MIN_RECOVERY_TIME = 0.10; // seconds, tune
private static final double BLOCKER_POWER = -0.6;
```

- [ ] Explain what each state means.
- [ ] Explain why `FEED_TIME` does not guarantee exactly one ball with a continuous-rotation servo.

## 3. Add helper methods
Keep the existing constructor. Add these methods to `shootPollen`:

```java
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

public void stopShooting(boolean stopMotor) {
    shootState = ShootState.IDLE;
    robot.blockerWheelLeft.setPower(0);
    robot.pickup.setPower(0);
    robot.spinner.setPower(0);
    robot.swatter.setVelocity(0);
    if (stopMotor) robot.bangBang.setVelocity(0);
}
```

**Discuss:** Why compare `Math.abs(actual - target)` rather than comparing a negative actual velocity to a positive number?

## 4. Add the nonblocking state machine
Add this method to the existing `shootPollen` class:

```java
public void update() {
    boolean atSpeed = isShooterAtSpeed();
    switch (shootState) {
        case IDLE:
            robot.blockerWheelLeft.setPower(0);
            break;
        case SPINUP:
            robot.blockerWheelLeft.setPower(0);
            if (atSpeed) {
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
            robot.blockerWheelLeft.setPower(BLOCKER_POWER);
            if (stateTimer.seconds() >= FEED_TIME) {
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
```

- [ ] Walk through each transition as a team.
- [ ] Confirm `update()` is called **every loop**, not once.
- [ ] Confirm release of the shoot button immediately stops the blocker.

**Important:** This is a starting state machine, not a complete replacement for the current feeder and angle logic. Keep `pickup`, `spinner`, `swatter`, `launchAdjuster`, and `shootAdjuster` behavior deliberately accounted for. For the first test, make a `prepareFeeder()` helper with the correct existing TeleOp powers if those mechanisms are required to move balls to the blocker. Do **not** copy the old `shootAdjuster.setPower(la + 200)` line: `shootAdjuster` is a `CRServo` and power must be between -1 and 1. `launchAdjuster` is a positional `Servo`.

## 5. Wire up TeleOp without duplicate commands
In `BiobuzzTeleMain`, add a field:

```java
private boolean wasShooting = false;
```

In `loop()`, handle the button **once**:

```java
boolean shooting = gamepad2.dpad_up;
if (shooting && !wasShooting) {
    shootPollen.startShooting(currentShootVelocity);
    // Call prepareFeeder() here if needed by the mechanism.
}
if (shooting) {
    shootPollen.update();
} else if (wasShooting) {
    shootPollen.stopShooting(false);
}
wasShooting = shooting;
```

**Integration checklist (do this before running):**
- [ ] Remove the old `shootPollen.execute(...)` call for D-pad UP.
- [ ] Remove or rewrite the old `case shootPollen` branch so it cannot conflict with `update()`.
- [ ] Check `caseIntake.execute()`, `offState.execute()`, and `armFlipper` for commands to the same feeder devices; choose **one owner** for each motor/servo per loop.
- [ ] Preserve the existing driver speed-adjustment controls, but decide how a changed `currentShootVelocity` is applied during active shooting (for example add a `setTargetVelocity()` method).
- [ ] Do not accidentally stop the shooter when D-pad UP is released if your team wants it spinning for the next shot.
- [ ] Add telemetry:

```java
telemetry.addData("Shooter state", shootPollen.getState());
telemetry.addData("Shooter target", shootPollen.getTargetVelocity());
telemetry.addData("Shooter actual", robot.bangBang.getVelocity());
telemetry.addData("Shooter ready", shootPollen.isShooterAtSpeed());
```

## 6. Test before Autonomous
**No balls first:**
- [ ] Shooter spins up; blocker stays OFF until ready.
- [ ] State cycles through SPINUP, READY, FEEDING, RECOVERING.
- [ ] Releasing D-pad UP stops blocker immediately.
- [ ] Verify intake, reverse, flipper, and stop controls still work.

**Then test with balls under supervision:**
- [ ] One feed window advances **at most one** ball. If not, adjust mechanism/feed time before increasing rate.
- [ ] Observe minimum velocity after each ball and time to recover.
- [ ] Check for double feeds, jams, and consistency of shot distance.
- [ ] Test with a well-charged battery; record battery voltage if available.

| Trial | Target ticks/s | Lowest actual ticks/s | Feed time (s) | Recovery (s) | One ball per feed? | Notes |
|---|---:|---:|---:|---:|---|---|
| 1 | | | | | | |
| 2 | | | | | | |
| 3 | | | | | | |

## 7. Only after TeleOp works: update Autonomous
Current yellow-path code uses `sleep(3000)`, a **single** `executeAuto(...)` call, then `sleep(5000)`. Replace this with a repeatedly updated, **bounded** shooting routine.

- [ ] Add `startAutoShooting(int requestedFeedCycles, double velocity)` and a feed-cycle counter to `shootPollen`.
- [ ] Increment the counter only when a FEEDING window finishes. Call it a **feed cycle**, not a confirmed ball, unless a sensor verifies passage.
- [ ] Add `isFinished()` and stop feeding when the requested cycles complete.
- [ ] Use an overall timeout and `opModeIsActive()` in the Auto loop; always call `follower.update()`.
- [ ] Preserve the launch angle and feeder preparation for Auto; choose proper power values rather than the old `la + 200` expression.
- [ ] After shooting, stop feeding, then follow the yellow path.
- [ ] Verify the final stop behavior and safe shutdown.

## 8. PIDF: measure first
`bangBang` is a `DcMotorEx`, and the existing code calls `setVelocity()`. Before changing PIDF, verify the motor/encoder setup and `RUN_USING_ENCODER` mode, then measure spin-up, steady-state error, and post-shot recovery. If velocity cannot reach target, also check battery, mechanical load, and motor/encoder configuration. Tune PIDF only after collecting evidence.

## Finish practice
- [ ] Compile and inspect warnings/errors.
- [ ] Test with no balls, then controlled live shots.
- [ ] Record the settings and results above.
- [ ] Commit working code to GitHub with a descriptive message, e.g. `Add shooter velocity-gated feed state machine`.
- [ ] Note remaining tasks in the commit or an issue.

**Team discussion:** What limits our maximum shooting rate: motor recovery, blocker mechanics, ball spacing, or aiming? How could we measure each separately?
