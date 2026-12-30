# Red Team Practice: Blocker Wheel + Pickup Backspin (TeleOp)

## What changed mechanically

**`pickup` is no longer an intake motor. It is now the shooter's backspin motor.** Treat `pickup` and `bangBang` as a shooter pair. `blockerWheelLeft` must remain **OFF except for intentional feed pulses**.

This guide is based on the supplied `BiobuzzTeleMain 4.java`, `shootPollen 3.java`, `caseIntake 1.java`, `offState 1.java`, `armFlipper 1.java`, and `RobotHardware 3.java`.

**Before starting:** Commit current code to GitHub. Secure the robot, remove game pieces for initial testing, and keep clear of all moving parts. The numbers below reflect your existing code, not independently verified safe speeds or directions.

## Step 1. Confirm the hardware names and directions

**File:** `RobotHardware.java`

Find:

```java
pickup = hw.get(DcMotorEx.class, "pickup");
pickup.setDirection(DcMotor.Direction.REVERSE);
blockerWheelLeft = hw.get(CRServo.class, "blockLeft");
```

**Keep these lines for now.** The `pickup` direction is reversed in software; confirm the physical backspin direction in `HardwareTest` before changing it. Record whether a **negative velocity command** produces the intended backspin. Do not assume encoder sign alone proves physical direction.

- [ ] `pickup` runs in intended backspin direction.
- [ ] `blockLeft` moves at low power in the intended feed direction.
- [ ] Both stop when commanded to zero.

## Step 2. Remove pickup and blocker from normal intake

**File:** `caseIntake.java`, inside `execute()`.

**Find:**

```java
robot.pickup.setPower(1);
robot.spinner.setPower(1);
robot.intakeRight.setPower(1);
robot.intakeLeft.setPower(-1);
robot.blockerWheelLeft.setPower(0.2);
```

**Replace with:**

```java
// pickup is now SHOOTER BACKSPIN: never run it from intake.
robot.spinner.setPower(1);
robot.intakeRight.setPower(1);
robot.intakeLeft.setPower(-1);
// blockerWheelLeft must stay OFF except during intentional feed pulses.
```

**Why:** Normal intake previously commanded `pickup` to full power and the blocker wheel to `+0.2`, even without a shooting request. Removing these commands prevents unintended backspin and feeding. Keep the other intake controls unchanged.

## Step 3. Keep OFF-state stops

**File:** `offState.java`.

**Keep** these existing lines:

```java
robot.pickup.setPower(0);
robot.blockerWheelLeft.setPower(0);
```

**Why:** An OFF request should stop the backspin and blocker. We will also explicitly stop them at the end of the TeleOp loop when shooting is not requested, so earlier state commands cannot leave either device running.

## Step 4. Make TeleOp explicitly own pickup backspin during shooting

**File:** `BiobuzzTeleMain.java`.

Near the class fields, you already have:

```java
public double defaultShootVelocity = -900;
public double backSpinMoter = defaultShootVelocity / 2;
```

**Recommended cleanup:** Rename the second field and use the current shooter target rather than a fixed startup value:

```java
public double defaultShootVelocity = -900;
public double currentShootVelocity = defaultShootVelocity;
// Backspin target is half of the current shooter target; tune after testing.
public double backSpinVelocityRatio = 0.50;
```

**Important:** Your file already declares `currentShootVelocity` later. Keep **only one** declaration. Remove the old `backSpinMoter` declaration. Search the project for other uses of `backSpinMoter` before deleting it.

Near the end of `loop()`, **find this entire shooting block**:

```java
boolean shooting = gamepad2.dpad_up;
if (shooting && !wasShooting) {
    shootPollen.startShooting(currentShootVelocity);
}
if (shooting) {
    robot.pickup.setVelocity(backSpinMoter);
    shootPollen.update();
} else if (wasShooting) {
    shootPollen.stopShooting(false);
}
wasShooting = shooting;
```

**Replace with:**

```java
boolean shooting = gamepad2.dpad_up;
if (shooting && !wasShooting) {
    shootPollen.startShooting(currentShootVelocity);
}
if (shooting) {
    // pickup is the SHOOTER BACKSPIN motor, not an intake motor.
    robot.pickup.setVelocity(currentShootVelocity * backSpinVelocityRatio);
    shootPollen.update();
} else {
    if (wasShooting) {
        shootPollen.stopShooting(false);
    }
    // Enforce both mechanisms OFF every non-shooting loop.
    robot.pickup.setPower(0);
    robot.blockerWheelLeft.setPower(0);
}
wasShooting = shooting;
```

**Why:** The shooter owns backspin only while the shoot button is held. It also guarantees the blocker is off when not shooting. The existing `-900` shooter target gives a `-450` backspin target at ratio `0.50`, matching the original `defaultShootVelocity / 2` intent. Verify that `-450` is physically correct before firing game pieces.

**Review:** Earlier in `loop()`, `caseIntake`, `offState`, or `Reverse` may still run. With this shooting block near the end, its command takes priority in that loop. Search `Reverse.java` and all mechanism classes for `pickup.setPower`, `pickup.setVelocity`, and `blockerWheelLeft.setPower`. If another OpMode writes them, document that separately. Avoid adding any new pickup/blocker commands after this block.

## Step 5. Keep feeding exclusive to `shootPollen.update()`

**File:** `shootPollen.java`.

**Keep**:

```java
private static final double BLOCKER_POWER = -0.6;
```

**Find the `FEEDING` case in `update()` and replace with:**

```java
case FEEDING:
    if (stateTimer.seconds() < FEED_TIME) {
        robot.blockerWheelLeft.setPower(BLOCKER_POWER);
    } else {
        robot.blockerWheelLeft.setPower(0);
        stateTimer.reset();
        shootState = ShootState.RECOVERING;
    }
    break;
```

**Keep** all zero-power blocker commands in `IDLE`, `SPINUP`, `READY`, `RECOVERING`, `startShooting()`, and `stopShooting()`.

**Important:** `shootPollen.execute()` and `executeAuto()` are older alternative entry points with separate commands for `pickup`, `spinner`, and blocker. The supplied TeleOp uses `startShooting()` and `update()`, not `execute()`. Search all call sites before changing or deleting the older methods. Do not call them during this test.

## Step 6. Add telemetry that separates requests from results

**File:** `BiobuzzTeleMain.java`, near existing shooter telemetry, add:

```java
telemetry.addData("Shoot requested", gamepad2.dpad_up);
telemetry.addData("Backspin target", gamepad2.dpad_up
        ? currentShootVelocity * backSpinVelocityRatio : 0);
telemetry.addData("Backspin actual ticks/s", robot.pickup.getVelocity());
telemetry.addData("Blocker commanded power", robot.blockerWheelLeft.getPower());
telemetry.addData("Feed state", shootPollen.getState());
```

**Why:** `getVelocity()` is measured encoder speed for a motor; `blockerWheelLeft.getPower()` is only the CR servo's **commanded** power. A `FEEDING` state does not prove physical wheel movement.

## Step 7. Practice checklist

| Test | Expected pickup backspin | Expected blocker |
|---|---|---|
| Intake only | STOPPED | `0.00` |
| OFF state | STOPPED | `0.00` |
| Hold D-pad UP, spin-up | Target `-450` initially | `0.00` |
| Feeding phase | Target `-450` initially | `-0.60` briefly |
| Recovery | Target `-450` initially | `0.00` |
| Release D-pad UP | STOPPED | `0.00` |

- [ ] Check physical directions with no game pieces first.
- [ ] Check both motors under load only after safe unloaded tests.
- [ ] If feed pulse is too short to observe, temporarily increase `FEED_TIME` from `0.15` to `0.50` seconds, then restore and tune it.
- [ ] Confirm no backspin during intake.
- [ ] Confirm blocker never moves except during a feed pulse.
- [ ] Commit the TeleOp/mechanism changes once tests pass.

**Suggested commit:** `Move pickup to shooter backspin and restrict blocker to feed pulses`
