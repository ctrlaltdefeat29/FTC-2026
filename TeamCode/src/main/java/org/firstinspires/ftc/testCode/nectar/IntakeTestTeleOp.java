package org.firstinspires.ftc.testCode.nectar;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * Test OpMode for the nectar intake.
 *
 * <p>Gamepad 1: A = start intake, B = shoot (only when full), X = stop all, Y = reset count,
 * right bumper = eject (intake runs backwards).</p>
 */
@TeleOp(name = "Nectar Intake Test", group = "Test")
@Disabled
public class IntakeTestTeleOp extends LinearOpMode {

    @Override
    public void runOpMode() {
        NectarIntake intake = new NectarIntake(hardwareMap);

        telemetry.addLine("Ready. A=intake  B=shoot  X=stop  Y=reset count  RB=eject");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                intake.startIntake();
            }
            if (gamepad1.b) {
                intake.startShooting();
            }
            if (gamepad1.x) {
                intake.stopAll();
            }
            if (gamepad1.y) {
                intake.resetCount();
            }
            if (gamepad1.right_bumper) {
                intake.startEject();
            }

            // Must run every loop: this is what counts nectar and changes state.
            intake.update();

            telemetry.addData("State", intake.getState());
            telemetry.addData("Nectar count", intake.getNectarCount());
            telemetry.addData("Nectar switch pressed", intake.isSwitchPressed());
            telemetry.addData("Blade turns", intake.getBladeRevolutions());
            telemetry.addData("Blade switch pressed", intake.isBladeSwitchPressed());
            telemetry.addData("Last shot timed out", intake.didLastShotTimeOut());
            telemetry.update();
        }

        intake.stopAll();
    }
}
