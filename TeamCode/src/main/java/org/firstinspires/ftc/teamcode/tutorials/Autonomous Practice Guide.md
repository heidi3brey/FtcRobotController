# Red Team Practice: Autonomous Shooting with Pickup Backspin

**Goal:** Update the yellow Autonomous shooting sequence so `pickup` provides shooter backspin, `blockerWheelLeft` runs only during the `FEEDING` pulse, and all powered mechanisms are stopped deliberately afterward.

**Based on:** supplied `BiobuzzAutoMain 3.java`, `shootPollen 3.java`, `caseIntake 1.java`, and `RobotHardware 3.java`.

**Do this AFTER the TeleOp blocker/backspin guide is tested and committed.** Shared mechanism-file edits affect both OpModes. Secure the robot, remove game pieces for initial tests, and use a timeout on every automated mechanism sequence.

## Step 1. Start from the shared mechanism changes

- [ ] `caseIntake.execute()` no longer controls `pickup` or `blockerWheelLeft`.
- [ ] `shootPollen.update()` is the sole active manual/autonomous feed-pulse command for the blocker.
- [ ] `shootPollen.stopShooting(true)` stops shooter and blocker, **but does not stop `pickup` or `spinner`**. Autonomous must stop those explicitly.
- [ ] Check whether any other autonomous path calls the older `shootPollen.executeAuto()`; do not assume it uses the same state machine.

## Step 2. Add a backspin target in `BiobuzzAutoMain.java`

**Find:**

```java
public double defaultShootVelocity = -900;
public double currentShootVelocity = defaultShootVelocity;
```

**Add directly below:**

```java
// Pickup has been repurposed as the shooter backspin motor.
public double backSpinVelocityRatio = 0.50;
```

**Why:** At `-900` ticks/s shooter target, this initially commands `pickup` to `-450` ticks/s. This matches the original TeleOp ratio but must be checked for correct physical direction and tuned for actual shooting performance.

## Step 3. Replace the yellow-path shooting block

**File:** `BiobuzzAutoMain.java`, inside:

```java
if (robotPath.equals("yellow")) {
```

**Find this section**, from `armFlipper.stop();` through `shootPollen.stopShooting(true);`:

```java
armFlipper.stop();
caseIntake.execute();
shootPollen.startShooting(currentShootVelocity);
ElapsedTime shootTimer = new ElapsedTime();
//shootPollen.executeAuto(defaultShootAdjuster,currentShootVelocity);
//sleep(5000);
//shootPollen.stop(true);
while (opModeIsActive()
    && shootTimer.seconds() < 5.0){
    shootPollen.update();
    //telemetry.addDate("Shooter State", shootPollen.getState());
    idle();
}
shootPollen.stopShooting(true);
```

**Replace with:**

```java
armFlipper.stop();
caseIntake.execute(); // Now starts intake devices, NOT pickup or blocker.
robot.blockerWheelLeft.setPower(0);
robot.pickup.setVelocity(currentShootVelocity * backSpinVelocityRatio);
shootPollen.startShooting(currentShootVelocity);

ElapsedTime shootTimer = new ElapsedTime();
while (opModeIsActive() && shootTimer.seconds() < 5.0) {
    // Maintain backspin while the shooter state machine feeds.
    robot.pickup.setVelocity(currentShootVelocity * backSpinVelocityRatio);
    shootPollen.update();
    telemetry.addData("Shoot state", shootPollen.getState());
    telemetry.addData("Shooter target", shootPollen.getTargetVelocity());
    telemetry.addData("Shooter actual", robot.bangBang.getVelocity());
    telemetry.addData("Backspin target", currentShootVelocity * backSpinVelocityRatio);
    telemetry.addData("Backspin actual", robot.pickup.getVelocity());
    telemetry.addData("Blocker command", robot.blockerWheelLeft.getPower());
    telemetry.addData("Shoot time", shootTimer.seconds());
    telemetry.update();
    idle();
}
// End every automated shooting attempt in a known safe state.
shootPollen.stopShooting(true);
robot.pickup.setPower(0);
robot.blockerWheelLeft.setPower(0);
robot.spinner.setPower(0);
```

**Why:** Previously `caseIntake.execute()` commanded `pickup` to power `1`, which is no longer appropriate for a backspin motor. The new sequence commands its velocity explicitly, preserves the blocker feed-state machine, and stops the shooter, backspin, blocker, and spinner when the shooting window ends.

**Important:** The five-second window is only a **timeout**. It does **not** guarantee three balls were fired. Your supplied `shootPollen.java` does not yet expose a completed-feed counter. Keep the time-based version for the first safe test rather than adding another behavior change at the same time.

## Step 4. Check all autonomous paths

The supplied Auto has yellow, green, and fallback paths. Only yellow currently calls the `shootPollen.startShooting()` / `update()` sequence. The other paths do not use that sequence in the provided file.

- [ ] Verify which path is selected before START: `robotPath` initially equals `"none"`, so starting without cycling selects the fallback branch, not yellow.
- [ ] If yellow is intended as the default, change `public String robotPath = "none";` to `public String robotPath = "yellow";` **only after the drive team agrees**.
- [ ] Do not add shooting to green or fallback paths until yellow is reliable.
- [ ] The existing unbounded `while (opModeIsActive())` loops may prevent later pose-saving code from being reached. Track that as a separate drive/Auto issue; do not mix it into the blocker/backspin test.

## Step 5. Review old `shootPollen` methods before reusing them

The supplied `shootPollen.java` also contains `execute()` and `executeAuto()` methods. These directly command `pickup`, `spinner`, and the blocker and do **not** follow the same `startShooting()`/`update()` flow.

**For this yellow-path update:** do **not** uncomment the old `executeAuto()` call. Keep the state-machine path.

**Later cleanup task:** search the project for calls to `executeAuto()` and decide whether to remove or refactor these old methods. In particular, `executeAuto()` currently uses `robot.shootAdjuster.setPower(la+200)`, which should be reviewed before ever re-enabling it.

## Step 6. Test in a safe sequence

| Test | Expected result |
|---|---|
| Init / path selection | No blocker or backspin movement |
| Yellow path starts | Backspin targets `-450` ticks/s initially |
| Shooter spin-up | Blocker stays `0.00` |
| FEEDING | Blocker briefly commands `-0.60` |
| Recovery | Blocker returns to `0.00` |
| Shooting timeout / end | Shooter, backspin, blocker, spinner all stop |
| Drive paths after shooting | No unwanted blocker/backspin restart |

- [ ] First test with no game pieces and the robot safely supported.
- [ ] Verify correct physical backspin direction before shooting a game piece.
- [ ] Compare shooter actual velocity, backspin actual velocity, and blocker command.
- [ ] If the blocker never feeds, inspect `shootPollen.getState()` and shooter velocity tolerance.
- [ ] If the wheel is commanded but does not move, check hardware and mechanical loading.
- [ ] Only after this works, consider replacing the timeout with a feed-cycle counter plus a hard timeout. A feed cycle count does **not** prove a ball actually left the robot without a sensor.

## Step 7. Commit separately

**Suggested commit:** `Add pickup backspin to autonomous shooting and stop mechanisms safely`

**Record during practice:** path chosen, shooter target/actual, backspin target/actual, blocker commanded power, last shoot state, and whether game pieces actually fed.
