package org.firstinspires.ftc.testCode.pollenrelease;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * Test OpMode for the pollen arm.
 *
 * <p>Gamepad 1: A = rotate to the target (about 120 degrees), B = return to the start position.</p>
 */
@TeleOp(name = "Pollen Arm", group = "Test")
public class PollenArmTeleOp extends LinearOpMode {

    @Override
    public void runOpMode() {
        PollenArm arm = new PollenArm(hardwareMap);

        telemetry.addLine("Ready. A = rotate out  B = return to start");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                arm.moveToTarget();
            }
            if (gamepad1.b) {
                arm.returnToStart();
            }

            telemetry.addData("Commanded position", "%.3f", arm.getCommandedPosition());
            telemetry.addData("Target position", "%.3f", arm.getTargetPosition());
            if (arm.wasTargetClipped()) {
                telemetry.addLine("WARNING: 120 degrees is more than the servo range from START_POSITION");
            }
            telemetry.update();
        }
    }
}
