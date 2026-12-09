package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "testTeleop", group = "StarterBot")
public class testTeleop extends OpMode {

    private DcMotor leftFrontDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightBackDrive = null;

    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    CRServo bladeRotator;

    public void init(){
        leftFrontDrive = hardwareMap.get(DcMotor.class, "FrontLeft");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "RightFront");
        leftBackDrive = hardwareMap.get(DcMotor.class, "LeftBack");
        rightBackDrive = hardwareMap.get(DcMotor.class, "RightBack");

        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);

        leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        bladeRotator = hardwareMap.get(CRServo.class, "bladeRotator");
        bladeRotator.setDirection(DcMotorSimple.Direction.FORWARD);
    }

    public void loop(){
        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        double power = 0.0;
        if (gamepad1.x){
            power = 1.0;
        }else if (gamepad1.y){
            power = -1.0;
        }

        bladeRotator.setPower(power);

        telemetry.addData("Servo Power", power);
    }

    void mecanumDrive(double forward, double strafe, double rotate){
        /*
        blah blah explaination
         */
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(rotate), 1);

        leftFrontPower = (forward + strafe + rotate) / denominator;
        rightFrontPower = (forward - strafe - rotate) / denominator;
        leftBackPower = (forward - strafe + rotate) / denominator;
        rightBackPower = (forward + strafe - rotate) / denominator;

        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftBackDrive.setPower(leftBackPower);
        rightBackDrive.setPower(rightBackPower);

        telemetry.addData("Forward (-gamepad.leftStickY)", forward);
        telemetry.addData("Strafe (gamepad.leftStickX", strafe);
        telemetry.addData("Rotate (gamepad.rightStickX", rotate);
    }

    @Override
    public void stop() {
        super.stop();
        bladeRotator.setPower(0.0);
    }
}
