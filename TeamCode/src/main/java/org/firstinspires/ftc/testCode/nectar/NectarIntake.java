package org.firstinspires.ftc.testCode.nectar;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Subsystem that pulls nectar in, counts it with a limit switch, stops at capacity,
 * ejects wrong nectar, and spins a blade rotator to launch nectar into the hive.
 * A second limit switch counts blade turns so the blade stops after the right number.
 *
 * <p>It runs as a small state machine. Call {@link #update()} once every loop; it never
 * blocks (no sleep() or waiting loops), so your driving code keeps running.</p>
 */
public class NectarIntake {

    /** What the intake is doing right now. */
    public enum State {
        /** Everything stopped, ready to intake. */
        IDLE,
        /** Intake motor running, counting nectar. */
        INTAKING,
        /** Reached capacity, intake stopped, waiting for a shoot command. */
        FULL,
        /** Blade rotator spinning, counting turns with the blade switch. */
        SHOOTING,
        /** Intake motor running backwards to spit nectar out. */
        EJECTING
    }

    /**
     * Turns a raw "is the switch pressed" reading into a one-time "a new press just happened" event.
     * Used for both switches so the counting logic is written only once.
     */
    private static final class PressDetector {
        private final double debounceMs;
        private final ElapsedTime debounceTimer = new ElapsedTime();
        private boolean wasPressed = false;

        PressDetector(double debounceMs) {
            this.debounceMs = debounceMs;
        }

        /**
         * Call every loop with the current switch reading.
         *
         * @return true only on the loop where the switch goes from released to pressed
         *         (and the debounce time has passed)
         */
        boolean update(boolean pressed) {
            boolean newPress = pressed && !wasPressed
                    && debounceTimer.milliseconds() >= debounceMs;
            if (newPress) {
                debounceTimer.reset();
            }
            wasPressed = pressed;
            return newPress;
        }
    }

    private final DcMotor intakeMotor;
    //private final DigitalChannel nectarSwitch;
    private final CRServo bladeServo;
    //private final DigitalChannel bladeSwitch;

    private final PressDetector nectarDetector = new PressDetector(IntakeConstants.DEBOUNCE_MS);
    private final PressDetector bladeDetector = new PressDetector(IntakeConstants.BLADE_DEBOUNCE_MS);
    private final ElapsedTime stateTimer = new ElapsedTime();

    private State state = State.IDLE;
    private int nectarCount = 0;
    private int bladeRevolutions = 0;
    private boolean lastShotTimedOut = false;

    /**
     * Gets the hardware from the hardwareMap and puts everything in a safe stopped state.
     *
     * @param hardwareMap the hardwareMap from your OpMode
     */
    public NectarIntake(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotor.class, IntakeConstants.INTAKE_MOTOR_NAME);
        //nectarSwitch = hardwareMap.get(DigitalChannel.class, IntakeConstants.NECTAR_SWITCH_NAME);
        bladeServo = hardwareMap.get(CRServo.class, IntakeConstants.BLADE_SERVO_NAME);
        //bladeSwitch = hardwareMap.get(DigitalChannel.class, IntakeConstants.BLADE_SWITCH_NAME);

        intakeMotor.setDirection(IntakeConstants.INTAKE_DIRECTION);
        // No encoder needed: we just want "spin", not "spin to a position".
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        // BRAKE makes the motor stop quickly when power is set to 0.
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        //nectarSwitch.setMode(DigitalChannel.Mode.INPUT);
        //bladeSwitch.setMode(DigitalChannel.Mode.INPUT);

        bladeServo.setDirection(IntakeConstants.BLADE_DIRECTION);

        stopAll();
    }

    /** Starts intaking if we are idle and not already full. Safe to call every loop. */
    public void startIntake() {
        if (state == State.IDLE && nectarCount < IntakeConstants.NECTAR_CAPACITY) {
            intakeMotor.setPower(IntakeConstants.INTAKE_POWER);
            state = State.INTAKING;
        }
    }

    /**
     * Runs the intake backwards for a fixed time to spit out nectar, then clears the count.
     * Works from IDLE, INTAKING or FULL. Ignored while shooting or already ejecting.
     */
    public void startEject() {
        if (state == State.IDLE || state == State.INTAKING || state == State.FULL) {
            intakeMotor.setPower(-IntakeConstants.EJECT_POWER);
            stateTimer.reset();
            state = State.EJECTING;
        }
    }

    /** Starts the blade rotator, but only once the intake is full. Safe to call every loop. */
    public void startShooting() {
        if (state == State.FULL) {
            bladeRevolutions = 0;
            lastShotTimedOut = false;
            bladeServo.setPower(IntakeConstants.BLADE_POWER);
            stateTimer.reset();
            state = State.SHOOTING;
        }
    }

    /** Stops everything immediately. The nectar count is kept. */
    public void stopAll() {
        intakeMotor.setPower(0);
        bladeServo.setPower(0);
        state = State.IDLE;
    }

    /** Manually sets the count back to 0 (for example, if you cleared a jam by hand). */
    public void resetCount() {
        nectarCount = 0;
    }

    /** Call this once per loop. Counts nectar and blade turns and moves between states. */
    public void update() {
        // Run BOTH detectors every loop, in every state, so they always know the last
        // switch reading. Then each state only uses the event it cares about.
        boolean nectarPressed = nectarDetector.update(isSwitchPressed());
        boolean bladeTurnDetected = bladeDetector.update(isBladeSwitchPressed());

        switch (state) {
            case INTAKING:
                if (nectarPressed) {
                    nectarCount++;
                }
                if (nectarCount >= IntakeConstants.NECTAR_CAPACITY) {
                    intakeMotor.setPower(0);
                    state = State.FULL;
                }

                state = State.FULL; //Remove it

                break;

            case SHOOTING:
                //if (bladeTurnDetected) { //remove it
                    bladeRevolutions++;
                //}
                if (bladeRevolutions >= IntakeConstants.BLADE_REVOLUTIONS_PER_SHOOT) {
                    finishShooting(false);
                } else if (stateTimer.milliseconds() >= IntakeConstants.SHOOT_TIMEOUT_MS) {
                    // The switch never reported enough turns: stop anyway so we don't spin forever.
                    finishShooting(true);
                }
                break;

            case EJECTING:
                // Nectar passing back over the switch is NOT counted: we only count in INTAKING.
                if (stateTimer.milliseconds() >= IntakeConstants.EJECT_DURATION_MS) {
                    intakeMotor.setPower(0);
                    nectarCount = 0;
                    state = State.IDLE;
                }
                break;

            case IDLE:
            case FULL:
            default:
                break;
        }
    }

    /** Stops the blade, clears the nectar count, and returns to IDLE. */
    private void finishShooting(boolean timedOut) {
        bladeServo.setPower(0);
        nectarCount = 0;
        lastShotTimedOut = timedOut;
        state = State.IDLE;
    }

    /** @return true if the nectar limit switch is currently pressed. */
    public boolean isSwitchPressed() {
        return true;
        //return nectarSwitch.getState() == IntakeConstants.SWITCH_PRESSED_WHEN_HIGH;
    }

    /** @return true if the blade limit switch is currently pressed. */
    public boolean isBladeSwitchPressed() {
        return true;
        //return bladeSwitch.getState() == IntakeConstants.BLADE_SWITCH_PRESSED_WHEN_HIGH;
    }

    /** @return how many nectar have been counted so far. */
    public int getNectarCount() {
        return nectarCount;
    }

    /** @return how many blade turns have been counted in the current (or last) shot. */
    public int getBladeRevolutions() {
        return bladeRevolutions;
    }

    /** @return true if the last shot ended because of the safety timeout, not the turn count. */
    public boolean didLastShotTimeOut() {
        return lastShotTimedOut;
    }

    /** @return the current state of the intake. */
    public State getState() {
        return state;
    }
}
