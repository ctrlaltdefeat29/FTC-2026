package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;
import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.FLOAT;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name = "BioBuzzTeleopNEW", group = "StarterBot")
//@Disabled
public class BioBuzzTeleopNEW extends OpMode {
    private DcMotorEx intakeMotor = null;
    private DcMotorEx transferMotor = null;
    private DcMotor leftFrontDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightBackDrive = null;
    //    private boolean intake = false;
    private static final double INTAKE_VELOCITY = 2200;
    private static final double LAUNCH_TIME_INTAKE_VELOCITY = 700;
    private static final double BACKOUT_VELOCITY = -800;

    private static final double FLYWHEEL_VELOCITY = 1560;
    private static final double MAX_FLYWHEEL_VELOCITY = 2496;
    private static final double STOP_VELOCITY = 0;

    private DcMotorEx launchMotor = null;

    Servo gateServo = null;
    Servo flowerServo = null;
    final double CLOSED_POSITION = 0.17;
    final double OPENED_POSITION = 0.01;
    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    VoltageSensor battery;
    double batteryVoltage = 12.0;
    ElapsedTime voltageTimer = new ElapsedTime();

    enum LaunchState { IDLE, SPIN_UP, LAUNCHING }
    LaunchState launchState = LaunchState.IDLE;
    ElapsedTime launchTimer = new ElapsedTime();
    static final double LAUNCH_TIME = 2.0;

    @Override
    public void init() {
        battery = hardwareMap.voltageSensor.iterator().next();

        intakeMotor = hardwareMap.get(DcMotorEx.class, "Intake");
        transferMotor = hardwareMap.get(DcMotorEx.class, "Transfer");
        launchMotor = hardwareMap.get(DcMotorEx.class, "Launcher");
        gateServo = hardwareMap.get(Servo.class,"Gate");
        flowerServo = hardwareMap.get(Servo.class,"pollenServo");

        leftFrontDrive = hardwareMap.get(DcMotor.class, "FrontLeft");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "RightFront");
        leftBackDrive = hardwareMap.get(DcMotor.class, "LeftBack");
        rightBackDrive = hardwareMap.get(DcMotor.class, "RightBack");

        leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.REVERSE);

        leftFrontDrive.setZeroPowerBehavior(BRAKE);
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);

        intakeMotor.setDirection(DcMotor.Direction.REVERSE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        transferMotor.setDirection(DcMotor.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        launchMotor.setDirection(DcMotor.Direction.FORWARD);
        launchMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        launchMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(65, 0, 0, 12.6);
//        launchMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

        intakeMotor.setZeroPowerBehavior(BRAKE);

        gateServo.setPosition(CLOSED_POSITION);
        flowerServo.setPosition(0);

        batteryVoltage = battery.getVoltage();
    }

    @Override
    public void loop() {
        double v = launchMotor.getVelocity();
        boolean tooSlow = v < FLYWHEEL_VELOCITY - 40;
        boolean tooFast = v > FLYWHEEL_VELOCITY + 40;

        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

//        if (gamepad1.a) {   // hold A to measure max
//            launchMotor.setPower(1.0);
//            telemetry.addData("MAX at 12V", v * 12.0 / batteryVoltage);
//        }

        // X stops everything, even during a launch
        if (gamepad1.x) {
            ResetToIdle();
        }

        switch (launchState) {
            case IDLE:
                if (gamepad1.y) {
                    gateServo.setPosition(CLOSED_POSITION);
                    intakeMotor.setVelocity(INTAKE_VELOCITY);
                    transferMotor.setPower(0.5);
                }
                if (gamepad1.b) {
                    intakeMotor.setVelocity(BACKOUT_VELOCITY);
                }
                if (gamepad1.right_bumper && !gamepad1.x) {
                    intakeMotor.setVelocity(LAUNCH_TIME_INTAKE_VELOCITY);
                    launchState = LaunchState.SPIN_UP;
                    batteryVoltage = battery.getVoltage(); //additional to get latest velocity
                }
                break;

            case SPIN_UP:
                if (!tooSlow && !tooFast) {
                    gateServo.setPosition(OPENED_POSITION);
                    transferMotor.setPower(0.8);
                    launchTimer.reset();
                    launchState = LaunchState.LAUNCHING;
                }
                break;

            case LAUNCHING:
                if (launchTimer.seconds() > LAUNCH_TIME) {
                    ResetToIdle();
                }
                break;
        }

        boolean boost = false;
        if (launchState == LaunchState.LAUNCHING) {
            boost = v < FLYWHEEL_VELOCITY - 40;
        }
        if (launchState == LaunchState.IDLE && voltageTimer.seconds() > 0.5) {
            batteryVoltage = battery.getVoltage();
            voltageTimer.reset();
        }
        double holdPower = Math.min(
                (double) FLYWHEEL_VELOCITY / MAX_FLYWHEEL_VELOCITY * (12.0 / batteryVoltage), 1.0);
        if (tooFast) {
            launchMotor.setPower(holdPower*0.8);          // coast down
        } else if (boost) {
            launchMotor.setPower(1.0);        // speed up
//        } else if (launchState == LaunchState.IDLE) {
//            launchMotor.setPower(holdPower);   // save battery while idle
        } else {
            launchMotor.setPower(holdPower);  // hold
        }

        telemetry.addData("State", launchState);
        telemetry.addData("Velocity", v);
        telemetry.addData("Target", FLYWHEEL_VELOCITY);
//        telemetry.addData("Current", launchMotor.getCurrent(CurrentUnit.AMPS));
        telemetry.update();
    }

    private void ResetToIdle() {
        launchState = LaunchState.IDLE;
        gateServo.setPosition(CLOSED_POSITION);
        intakeMotor.setVelocity(STOP_VELOCITY);
        transferMotor.setPower(0);
    }

    void mecanumDrive(double forward, double strafe, double rotate){

        /* the denominator is the largest motor power (absolute value) or 1
         * This ensures all the powers maintain the same ratio,
         * but only if at least one is out of the range [-1, 1]
         */

        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(rotate), 1);
        leftFrontPower = (forward + strafe + rotate) / denominator;
        rightFrontPower = (forward - strafe - rotate) / denominator;
        leftBackPower = (forward - strafe + rotate) / denominator;
        rightBackPower = (forward + strafe - rotate) / denominator;
// Apply powers
        leftFrontDrive.setPower(leftFrontPower*.75);
        rightFrontDrive.setPower(rightFrontPower*.75);
        leftBackDrive.setPower(leftBackPower*.75);
        rightBackDrive.setPower(rightBackPower*.75);

// Telemetry
        telemetry.addData("Forward", forward);
        telemetry.addData("Strafe", strafe);
        telemetry.addData("Rotate", rotate);
    }
}
