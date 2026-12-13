# Nectar Intake (BIOBUZZ)

Code for the robot's nectar intake. It pulls nectar in, counts it with a limit switch,
stops at 4, can eject wrong nectar, and spins a blade rotator to launch the nectar into the hive.
The blade stops after 4 turns, counted by a second limit switch.

## Files

| File | Purpose |
|---|---|
| `NectarIntake.java` | The subsystem. All intake logic lives here (state machine, counting, shooting, ejecting). |
| `IntakeConstants.java` | Hardware names and every tunable number (powers, timings, directions, debounce). |
| `IntakeTestTeleOp.java` | Simple test OpMode to try everything from gamepad 1. |

Copy all three into `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`.

## Hardware

| Part | Part number | Quantity | Notes |
|---|---|---|---|
| goBILDA Yellow Jacket motor | 5203-2402-0001 | 1 | Intake. Check the gear ratio on the label: this version is very fast, so start with low power. |
| goBILDA micro limit switch | 3103-0001-0001 | 2 | One counts nectar, one counts blade turns. |
| Continuous rotation ("speed") servo | - | 1 | Blade rotator. Must be in continuous rotation mode. |

### Robot Configuration names

These must match the names in `IntakeConstants.java` exactly (they are case sensitive).

| Device type | Name |
|---|---|
| Motor | `intakeMotor` |
| Digital Device | `nectarSwitch` |
| Continuous Rotation Servo | `bladeServo` |
| Digital Device | `bladeSwitch` |

## How it works

`NectarIntake` is a state machine. Call `update()` once every loop and it never blocks.

```
IDLE --startIntake()--> INTAKING --4 nectar counted--> FULL --startShooting()--> SHOOTING --4 blade turns--> IDLE
 ^                          |                            |
 |                          +------ startEject() --------+--> EJECTING --timer done--> IDLE
```

| State | What happens |
|---|---|
| `IDLE` | Everything stopped. |
| `INTAKING` | Intake motor runs. Each new press of the nectar switch adds 1 to the count. |
| `FULL` | Count reached `NECTAR_CAPACITY` (4). Motor stops. Waits for a shoot command. |
| `SHOOTING` | Blade servo runs. Each new press of the blade switch adds 1 turn. Stops at `BLADE_REVOLUTIONS_PER_SHOOT` (4). |
| `EJECTING` | Intake runs backwards for `EJECT_DURATION_MS`, then the count resets to 0. |

Key ideas:

- **Edge counting:** a switch is counted only when it changes from released to pressed, so a nectar sitting on the switch is counted once, not every loop.
- **Debounce:** presses right after a counted press are ignored, so a bouncing ball is not counted twice.
- **Safety timeout:** if the blade switch never reports enough turns (unplugged, misaligned), the blade stops after `SHOOT_TIMEOUT_MS` anyway.
- **Eject is not counted:** nectar passing back over the switch while ejecting is ignored.

## Test controls (gamepad 1)

| Button | Action |
|---|---|
| A | Start intake |
| B | Shoot (only works when full) |
| X | Stop everything (count is kept) |
| Y | Reset nectar count to 0 |
| Right bumper | Eject (intake runs backwards) |

Telemetry shows the state, nectar count, blade turns, both raw switch readings,
and whether the last shot ended by timeout.

## Using it in your own OpMode

```java
NectarIntake intake = new NectarIntake(hardwareMap);   // in init

// every loop:
if (gamepad1.a) intake.startIntake();
if (gamepad1.b) intake.startShooting();
intake.update();                                        // required every loop
```

## Tuning (all in `IntakeConstants.java`)

| Constant | What it does |
|---|---|
| `INTAKE_POWER` | Intake speed. Start low and increase. |
| `INTAKE_DIRECTION` | Flip if the intake pushes nectar out instead of in. |
| `SWITCH_PRESSED_WHEN_HIGH` / `BLADE_SWITCH_PRESSED_WHEN_HIGH` | Flip if a switch reads backwards. |
| `DEBOUNCE_MS` / `BLADE_DEBOUNCE_MS` | Ignore repeat presses this soon after a counted one. Keep the blade value well below the time of one turn. |
| `NECTAR_CAPACITY` | Nectar to collect before stopping (4). |
| `EJECT_POWER` / `EJECT_DURATION_MS` | Eject speed and length. |
| `BLADE_POWER` / `BLADE_DIRECTION` | Blade speed and direction. |
| `BLADE_REVOLUTIONS_PER_SHOOT` | Blade turns per shot (4). |
| `SHOOT_TIMEOUT_MS` | Safety stop for the blade. |

## First-time test checklist

1. Test with the blade disconnected. Press each switch by hand and watch its telemetry line. If a reading is backwards, flip the matching `..._PRESSED_WHEN_HIGH` constant.
2. Press A, then press the nectar switch 4 times by hand. The motor should stop and the state should show `FULL`.
3. Press right bumper to confirm eject runs the motor backwards and then returns to `IDLE`.
4. Reconnect the blade. Park it on the blade switch (home position), fill to 4, and press B. Blade turns should reach 4 and the blade should stop.
5. Unplug the blade switch and press B. The blade should stop after `SHOOT_TIMEOUT_MS` and telemetry should show `Last shot timed out = true`.

## Mounting notes

- Park the blade on its switch before shooting so 4 presses equals 4 full turns.
- Make the blade press the switch firmly for a moment. A glancing tap can be missed between loop cycles.
- Stopping at 4 nectar also keeps the robot within the game rule that limits control to 4 scoring elements (G407).
- The motor and servo counts stay well within the robot limit of 8 motors and 8 servos (R503).

## Known limitations and next steps

- The 4th nectar may still be moving when the intake stops. If it jams or slips past, add a short delay before stopping.
- Eject clears the whole count. Change it to subtract 1 if you only want to remove a single nectar.
- Planned: a feeder that gives the blade rotator one nectar at a time.
