package org.firstinspires.ftc.testCode.pollenrelease;

import com.qualcomm.robotcore.hardware.Servo;

/**
 * Hardware name and tunable values for the pollen arm (positional torque servo).
 */
public final class PollenArmConstants {

    private PollenArmConstants() {
        // Constants holder: never instantiated.
    }

    /** Must match the servo name in your Robot Configuration (a normal Servo, not Continuous). */
    public static final String SERVO_NAME = "pollenServo";

    /** Flip to REVERSE if the arm rotates the wrong way. */
    public static final Servo.Direction SERVO_DIRECTION = Servo.Direction.FORWARD;

    /**
     * The full travel of the servo in degrees when moved from position 0.0 to 1.0.
     * Check your servo's datasheet (many are 270-300 degrees, some are 180).
     * This number decides how far "120 degrees" really is, so measure and adjust it.
     */
    public static final double SERVO_RANGE_DEGREES = 300.0;

    /** Servo position (0.0 to 1.0) where the arm rests. Change it if the arm hits something at 0. */
    public static final double START_POSITION = 0.0;

    /** How far the arm rotates away from the start position. */
    public static final double ROTATION_DEGREES = 120.0;
}
