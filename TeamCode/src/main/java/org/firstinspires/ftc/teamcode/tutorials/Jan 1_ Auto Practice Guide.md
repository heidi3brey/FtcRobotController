# BioBuzz FTC: One-Hour Auto Practice (Simplified)

## Today's mission

**First make Yellow shoot and follow its already-working paths. Then have fun building another route.** No new parking timers, no large refactor, no path coordinate changes for Yellow.

### Success checklist
- [ ] Yellow starts the shooter at **-700 ticks/second**.
- [ ] Pickup/backspin runs at **40% of shooter target magnitude**, matching TeleOp's command.
- [ ] Existing `caseIntake.execute()` starts the spinner and both intake motors.
- [ ] `shootPollen.update()` runs for **five seconds** to control the blocker based on actual shooter speed.
- [ ] `shootPollen.stopShooting(true)` stops the main shooter; `offState.execute()` stops the intake/feeding mechanisms; then Yellow follows **existing path1 and path2**.
- [ ] Full run finishes within the **30-second autonomous period** and reaches the planned end position.
- [ ] If Yellow works, try a **Second Tip** route designed in Pedro Pathing Visualizer.

## Practice game plan

| Minutes | Challenge |
|---|---|
| 0-5 | Commit existing code; assign driver/tester, coder, observer |
| 5-20 | Add -700 shooter, 0.40 backspin, five-second shooting |
| 20-35 | Run Yellow and fix only what the test reveals |
| 35-45 | Repeat Yellow; record shots and total elapsed time |
| 45-60 | Bonus: design and test Second Tip route |

**Rule:** Yellow first. If it isn't working, use bonus time to improve it rather than adding another route.

## Step 1: Make three small changes in `BiobuzzAutoMain.java`

### A. Update Auto settings

Find:

```java
public double defaultShootVelocity = -900;
public double currentShootVelocity = defaultShootVelocity;
```

Replace with:

```java
public double defaultShootVelocity = -700;
public double currentShootVelocity = defaultShootVelocity;
public double backspinRatio = 0.40;
```

Auto keeps its own settings. No TeleOp changes today.

### B. Add `offState` and one shared shooting method

First, add this import near the other mechanism imports:

```java
import org.firstinspires.ftc.teamcode.mechanisms.offState;
```

Add a field alongside `caseIntake` and `shootPollen`:

```java
private offState offState;
```

In `runOpMode()`, immediately after creating `robot = new RobotHardware(hardwareMap);`, initialize it:

```java
offState = new offState(robot);
```

Now, inside `BiobuzzAutoMain`, but **outside** `runOpMode()`, add:

```java
private void shootForFiveSeconds() {
    armFlipper.stop();
    caseIntake.execute(); // Already runs spinner and both intakes

    // Same pickup/backspin command used in TeleOp.
    // With -700 and 0.40, target is +280 ticks/sec.
    robot.pickup.setVelocity(-(currentShootVelocity * backspinRatio));
    shootPollen.startShooting(currentShootVelocity);

    ElapsedTime shootTimer = new ElapsedTime();
    while (opModeIsActive() && shootTimer.seconds() < 5.0) {
        shootPollen.update();
        follower.update();
        telemetry.addData("Step", "Shooting");
        telemetry.addData("Shooter state", shootPollen.getState());
        telemetry.addData("Actual speed", robot.bangBang.getVelocity());
        telemetry.update();
        idle();
    }

    // Stop the main shooter, then turn off feeding/intake mechanisms.
    shootPollen.stopShooting(true);
    offState.execute();
}
```

**Why this method?** Both Yellow and a future Second Tip route can call `shootForFiveSeconds()` without copying all the shooter code. `offState.execute()` replaces the individual zero-power commands for the pickup, spinner, intakes and blocker. **Keep `shootPollen.stopShooting(true)`** because `offState` does not stop the main `bangBang` shooter motor.

**Important:** `caseIntake.execute()` starts `spinner` at power `1`, `intakeRight` at `1`, `intakeLeft` at `-1`, and sets `launchAdjuster` to `0.7`. It does **not** start `pickup`, so the pickup command above is still necessary. The current `shootPollen` state machine has a two-second minimum spin-up requirement; the five-second window may not feed all four pollen. Test first, then decide whether to tune it.

### C. Replace only the Yellow route's shooting/driving section

In `runOpMode()`, keep the existing INIT alliance and Y-button route selection. Find the entire branch starting:

```java
if (robotPath.equals("yellow")) {
```

Replace **only that Yellow branch** with:

```java
if (robotPath.equals("yellow")) {
    runYellow();
```

Leave the existing `} else if (robotPath.equals("green")) {` and the other branches in place. The closing brace of the Yellow branch is already immediately before that `else if`, so **do not add an extra closing brace**.

Now add this method **outside** `runOpMode()`:

```java
private void runYellow() {
    follower.setPose(start);

    shootForFiveSeconds();
    if (!opModeIsActive()) return;

    follower.follow(path1());
    while (opModeIsActive() && follower.isBusy()) {
        follower.update();
        telemetryDebug();
        idle();
    }
    if (!opModeIsActive()) return;

    follower.follow(path2());
    while (opModeIsActive() && follower.isBusy()) {
        follower.update();
        telemetryDebug();
        idle();
    }

    // Save the actual ending pose when Yellow finishes.
    AutoState.lastPose = follower.pose();
    AutoState.alliance = alliance;
}
```

**Keep the existing `path1()` and `path2()` methods unchanged.** They already define the Yellow route.

### IMPORTANT: Remove the old `shootPollen.stop(false)` call

In the **original Yellow path2 driving loop**, find and **delete** this line:

```java
shootPollen.stop(false);
```

Do **not** move it into `runYellow()` or either path loop. The new `shootForFiveSeconds()` already calls `shootPollen.stopShooting(true)` and then `offState.execute()` **before driving begins**. Leaving the old call in place is redundant and confusing. Note that `stop(false)` is a different, older method from `stopShooting(true)`.

**Another cleanup:** The original Yellow branch contains a final endless `while (opModeIsActive())` loop. Do **not** copy that loop into `runYellow()`.

**Existing code after the route branches:** The original `runOpMode()` also has a separate endless `while (opModeIsActive())` telemetry loop after all route branches. For today's Yellow test, **remove that final endless loop** so the routine can finish normally. Keep any useful final pose/telemetry statements, and do not duplicate the old infinite loop.

**Why no parking timer?** Today we are measuring the actual runtime and following the known route. A blocked/stalled path can still hang in an `isBusy()` loop, so monitor the robot and stop the OpMode if necessary. We can add a timeout later if tests show a need.

## Step 2: Build, test, and celebrate the first success

### Test A: Shooter only
- [ ] Test safely with the robot secured and people clear of moving parts.
- [ ] Select Yellow during INIT, then START.
- [ ] Shooter target is `-700`.
- [ ] Pickup runs in the correct direction at the intended backspin velocity (commanded `+280` ticks/sec with current signs).
- [ ] Blocker starts feeding only when the shooter state machine permits it.
- [ ] Shooting stops after five seconds.
- [ ] Count pollen launched: **____ out of 4**.

### Test B: Full Yellow route
- [ ] Shoot, then follow existing path1.
- [ ] Follow existing path2.
- [ ] Reach the team's existing planned ending/parking location.
- [ ] Measure full runtime: **____ seconds** (must finish within 30 seconds).
- [ ] Repeat and compare: **____ seconds**, **____ pollen**.

### If something goes wrong

| What you see | Check first |
|---|---|
| Shooter spins but no pollen feeds | Shooter state, actual velocity vs -700, blocker power |
| Pickup runs wrong direction | Pickup direction in `RobotHardware`; compare TeleOp behavior |
| Only some pollen launch | Two-second minimum spin-up, five-second window, speed recovery |
| Robot doesn't drive after shooting | Is the shooting loop exiting? Is `runYellow()` called? |
| Robot doesn't finish route | `follower.isBusy()`, path setup, and actual driving behavior |

**Git checkpoint:** `Yellow Auto shooting -700, backspin 0.40, shared shooting and offState cleanup`.

## Step 3: Bonus challenge: Second Tip

**Idea:** Start on the back wall. Your alliance partner tips the hive first. BioBuzz shoots its four starting pollen at the exposed hive, then drives to its planned parking location. Collecting from the nearby flower is a stretch goal for a later practice.

1. In Pedro Pathing Visualizer, design a **back-wall start**, **shooting pose**, and **ending/parking pose**.
2. Record the coordinates. Don't guess them.
3. Add `secondTip` to the existing Y-button route-selection cycle in INIT.
4. Add `secondTipStart`, `secondTipShoot`, and `secondTipEnd` poses and the matching path methods.
5. Add a new `else if (robotPath.equals("secondTip")) { runSecondTip(); }` branch before the final fallback `else`.
6. Make a `runSecondTip()` method that follows the new shooting-position path (if needed), calls `shootForFiveSeconds()`, and follows the ending path.
7. **First test without pollen.** Then test the full routine and record whether it finishes within 30 seconds.

| Pose | X | Y | Heading (degrees) |
|---|---|---|---|
| Back-wall start | | | |
| Shooting position | | | |
| Ending/park position | | | |

### If there's still time: students choose the next challenge

- **Yellow Double Shoot:** Coordinate with an alliance partner, shoot at the same hive, then follow a park route.
- **Second Tip + flower:** Collect nearby pollen, shoot again, then finish the route.
- **Best consistency:** Try two Yellow runs and compare shot counts and finish times.

## What we're intentionally NOT changing today

- No new parking timer or park-deadline state machine.
- No major rewrite of `shootPollen`.
- No separate Java file for every route.
- No PIDF tuning until the basic shooting sequence is tested.
- No changes to the existing Yellow path coordinates.
- No extra TeleOp changes.

## Two small suggestions for the kids

1. **Use one shared shooting method, but keep separate route methods.** That makes it easy to experiment with Second Tip without changing proven Yellow shooting logic.
2. **Make one Git commit after Yellow passes twice.** Then the kids can experiment with new paths without risking the working routine.

## Finish line

**The team wins today if Yellow reliably shoots and completes its existing route within 30 seconds.** Any new route is a bonus.

---

**Based on the team's supplied files:** `BiobuzzAutoMain 4.java`, `BiobuzzTeleMain 7.java`, `shootPollen 4.java`, and `caseIntake 2.java`. This guide uses the existing `follower.follow(...)`, `follower.update()`, and `follower.isBusy()` pattern. The team should compile and test against its installed Pedro Pathing version.
