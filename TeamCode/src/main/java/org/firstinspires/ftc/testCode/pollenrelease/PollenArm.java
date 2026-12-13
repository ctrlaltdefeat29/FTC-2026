package org.firstinspires.ftc.testCode.pollenrelease;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

/**
 * Pollen arm driven by a positional (torque) servo. It has two positions: the start position,
 * and a target position a fixed number of degrees away.
 *
 * <p>A positional servo takes a position from 0.0 to 1.0 and moves there on its own, so the
 * methods here return immediately and never block your loop.</p>
 */
public class PollenArm {

    private final Servo servo;
    private final double targetPosition;
    private final boolean targetWasClipped;

    /**
     * Gets the servo and works out the target position from the constants.
     * The arm moves to the start position as soon as this runs, so keep it clear on INIT.
     *
     * @param hardwareMap the hardwareMap from your OpMode
     */
    public PollenArm(HardwareMap hardwareMap) {
        servo = hardwareMap.get(Servo.class, PollenArmConstants.SERVO_NAME);
        servo.setDirection(PollenArmConstants.SERVO_DIRECTION);

        // Convert degrees into the 0.0-1.0 position scale the servo understands.
        double positionChange =
                PollenArmConstants.ROTATION_DEGREES / PollenArmConstants.SERVO_RANGE_DEGREES;
        double rawTarget = PollenArmConstants.START_POSITION + positionChange;

        // A servo can't go past 1.0, so clip and remember if that cut the move short.
        targetPosition = Range.clip(rawTarget, 0.0, 1.0);
        targetWasClipped = rawTarget > 1.0;

        returnToStart();
    }

    /** Rotates the arm to the target position (about 120 degrees from the start). */
    public void moveToTarget() {
        servo.setPosition(targetPosition);
    }

    /** Rotates the arm back to the start position. */
    public void returnToStart() {
        servo.setPosition(PollenArmConstants.START_POSITION);
    }

    /** @return the last position we told the servo to go to (servos don't report where they really are). */
    public double getCommandedPosition() {
        return servo.getPosition();
    }

    /** @return the calculated target position from 0.0 to 1.0. */
    public double getTargetPosition() {
        return targetPosition;
    }

    /** @return true if 120 degrees did not fit in the servo's range, so the move is shorter than asked. */
    public boolean wasTargetClipped() {
        return targetWasClipped;
    }
}
