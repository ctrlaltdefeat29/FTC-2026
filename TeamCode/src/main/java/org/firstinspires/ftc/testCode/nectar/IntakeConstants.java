package org.firstinspires.ftc.testCode.nectar;

import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * All tunable values and hardware names for the nectar intake in one place.
 * Change numbers here instead of hunting through the logic code.
 */
public final class IntakeConstants {

    private IntakeConstants() {
        // Constants holder: never instantiated.
    }

    // ---- Hardware names (must match the names in your Robot Configuration) ----
    public static final String INTAKE_MOTOR_NAME = "intakeMotor";
    public static final String NECTAR_SWITCH_NAME = "nectarSwitch";
    public static final String BLADE_SERVO_NAME = "bladeServo";
    public static final String BLADE_SWITCH_NAME = "bladeSwitch";

    // ---- Intake motor ----
    /** Start low and increase. The 5203-2402-0001 is a 1:1 motor (very fast), so check your gearing. */
    public static final double INTAKE_POWER = 0.6;
    /** Flip to REVERSE if the intake spits nectar out instead of pulling it in. */
    public static final DcMotorSimple.Direction INTAKE_DIRECTION = DcMotorSimple.Direction.FORWARD;

    // ---- Nectar limit switch (counts nectar) ----
    /**
     * Which digital level means "pressed". Many REV wiring setups read false when pressed.
     * If your count never goes up (or goes up when nothing touches the switch), flip this.
     */
    public static final boolean SWITCH_PRESSED_WHEN_HIGH = false;
    /** Ignore new presses this soon after a counted one, so a bouncing nectar isn't counted twice. */
    public static final double DEBOUNCE_MS = 100;

    // ---- Capacity ----
    /** Stop intaking at this many nectar (also keeps us within the G407 limit of 4 controlled elements). */
    public static final int NECTAR_CAPACITY = 4;

    // ---- Eject (intake runs backwards to spit out wrong nectar) ----
    /** Eject speed. This is a positive number; the code applies it in the reverse direction. */
    public static final double EJECT_POWER = 0.6;
    /** How long the intake runs backwards. Tune until it reliably clears the nectar. */
    public static final double EJECT_DURATION_MS = 800;

    // ---- Blade rotator (continuous-rotation "speed" servo) ----
    public static final double BLADE_POWER = 1.0;
    public static final DcMotorSimple.Direction BLADE_DIRECTION = DcMotorSimple.Direction.FORWARD;
    /** How many full turns the blade makes per shoot command. */
    public static final int BLADE_REVOLUTIONS_PER_SHOOT = 4;

    // ---- Blade limit switch (counts blade turns) ----
    /** Same idea as SWITCH_PRESSED_WHEN_HIGH, but for the blade switch. Flip it if counts look wrong. */
    public static final boolean BLADE_SWITCH_PRESSED_WHEN_HIGH = false;
    /**
     * Ignore presses this soon after a counted one. Keep this well BELOW the time of one
     * blade turn, or real turns will be ignored.
     */
    public static final double BLADE_DEBOUNCE_MS = 50;
    /**
     * Safety net: if the blade switch never reports enough turns (unplugged, misaligned),
     * stop the blade after this long anyway.
     */
    public static final double SHOOT_TIMEOUT_MS = 3000;
}
