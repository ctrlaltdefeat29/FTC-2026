package org.firstinspires.ftc.testCode.simpleIntake;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * Manual test for the simplified intake.
 *
 * <p>Gamepad 1: A = start intake, B = stop intake, X = start blade (full speed), Y = stop blade.</p>
 */
@TeleOp(name = "Simple Intake", group = "Test")
public class SimpleIntakeTeleOp extends LinearOpMode {

    @Override
    public void runOpMode() {
        SimpleIntake intake = new SimpleIntake(hardwareMap);

        telemetry.addLine("Ready. A=intake on  B=intake off  X=blade on  Y=blade off");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                intake.startIntake();
            }
            if (gamepad1.b) {
                intake.stopIntake();
            }
            if (gamepad1.x) {
                intake.startBlade();
            }
            if (gamepad1.y) {
                intake.stopBlade();
            }

            telemetry.addData("Intake running", intake.isIntakeRunning());
            telemetry.addData("Blade running", intake.isBladeRunning());

            // With our wiring, true means the switch is pressed
            telemetry.addData("Pollen limit switch pressed", intake.getPollenLimitSwitchState());

            telemetry.update();
        }

        // Always leave the robot stopped when the OpMode ends.
        intake.stopAll();
    }
}
