package org.firstinspires.ftc.testCode.simpleIntake;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.testCode.nectar.IntakeConstants;

/**
 * Simplified intake: an intake motor and a blade servo that you start and stop by hand.
 * There are no limit switches and no counting. The driver decides when to stop.
 *
 * <p>Uses the names and power values from {@link IntakeConstants}.</p>
 */
public class SimpleIntake {

    private final DcMotor intakeMotor;
    private final CRServo bladeServo;

    DigitalChannel pollenLimitSwitch;

    private boolean intakeRunning = false;
    private boolean bladeRunning = false;

    /**
     * Gets the hardware and makes sure everything starts stopped.
     *
     * @param hardwareMap the hardwareMap from your OpMode
     */
    public SimpleIntake(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotor.class, IntakeConstants.INTAKE_MOTOR_NAME);
        bladeServo = hardwareMap.get(CRServo.class, IntakeConstants.BLADE_SERVO_NAME);

        // In init: look up the switch and set it as an input
        pollenLimitSwitch = hardwareMap.get(DigitalChannel.class, "pollenLimitSwitch");
        pollenLimitSwitch.setMode(DigitalChannel.Mode.INPUT);

        intakeMotor.setDirection(IntakeConstants.INTAKE_DIRECTION);
        // No encoder needed: we just want "spin".
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        // BRAKE makes the motor stop quickly when power is set to 0.
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        bladeServo.setDirection(IntakeConstants.BLADE_DIRECTION);

        stopAll();
    }

    /** Starts the intake motor pulling nectar in. */
    public void startIntake() {
        intakeMotor.setPower(IntakeConstants.INTAKE_POWER);
        intakeRunning = true;
    }

    /** Stops the intake motor. */
    public void stopIntake() {
        intakeMotor.setPower(0);
        intakeRunning = false;
    }

    /** Spins the blade at full speed. */
    public void startBlade() {
        bladeServo.setPower(IntakeConstants.BLADE_POWER);
        bladeRunning = true;
    }

    /** Stops the blade. */
    public void stopBlade() {
        bladeServo.setPower(0);
        bladeRunning = false;
    }

    public boolean getPollenLimitSwitchState(){
        return pollenLimitSwitch.getState();
    }

    /** Stops the intake motor and the blade. */
    public void stopAll() {
        stopIntake();
        stopBlade();
    }

    /** @return true if the intake motor is running. */
    public boolean isIntakeRunning() {
        return intakeRunning;
    }

    /** @return true if the blade is spinning. */
    public boolean isBladeRunning() {
        return bladeRunning;
    }
}
