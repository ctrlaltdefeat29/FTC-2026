package org.firstinspires.ftc.Autonomous.EncoderAuto;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
//@Disabled
@Autonomous
public class BAuto_ShootParkE extends LinearOpMode {
    private DcMotorEx leftFrontDrive = null;
    private DcMotorEx rightFrontDrive = null;
    private DcMotorEx leftBackDrive = null;
    private DcMotorEx rightBackDrive = null;

    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;
    final double STOP_SPEED = 0;
    double maxStep = 0.02;
    private DcMotorEx intakeMotor = null;
    private DcMotorEx transferMotor = null;
    //    private boolean intake = false;
    public final int INTAKE_VELOCITY = 700;
    public final int BACKOUT_VELOCITY = -800;
    public final int TRANSFER_INIT_VELOCITY = 200;
    public final int TRANSFER_FINAl_VELOCITY = 2000;
    public final int FLYWHEEL_VELOCITY = 1575;
    public final int MIN_FLYWHEEL_VELOCITY = 1530;
    private DcMotorEx launchMotor = null;

    Servo gateServo = null;
//    final double CLOSED_POSITION = 0.01;
    final double OPENED_POSITION = 0.01;
    final double ticksPerInch = 27.87;
    final int TRACK_WIDTH = (int) (Math.PI * Math.sqrt(44)+10);

    public void runOpMode() throws InterruptedException {
        leftFrontDrive = hardwareMap.get(DcMotorEx.class, "FrontLeft");
        rightFrontDrive = hardwareMap.get(DcMotorEx.class, "RightFront");
        leftBackDrive = hardwareMap.get(DcMotorEx.class, "LeftBack");
        rightBackDrive = hardwareMap.get(DcMotorEx.class, "RightBack");

        leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.REVERSE);

        leftFrontDrive.setZeroPowerBehavior(BRAKE);
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);

        intakeMotor = hardwareMap.get(DcMotorEx.class, "Intake");
        transferMotor = hardwareMap.get(DcMotorEx.class, "Transfer");
        launchMotor = hardwareMap.get(DcMotorEx.class, "Launcher");
        gateServo = hardwareMap.get(Servo.class,"Gate");

        intakeMotor.setDirection(DcMotor.Direction.REVERSE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        transferMotor.setDirection(DcMotor.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        launchMotor.setDirection(DcMotor.Direction.FORWARD);
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(65, 0, 0, 12.9);
        launchMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

        intakeMotor.setZeroPowerBehavior(BRAKE);

        telemetry.addLine("F### it, we ball");
        waitForStart();
        gateServo.setPosition(OPENED_POSITION);
        shootAll();
        sleep(250);
        moveForward(6);
        sleep(250);
        rotateRight(-75);
        sleep(250);
        moveForward(Math.sqrt(Math.pow(72, 2)+Math.pow(72, 2)) - 12);

    }
    public void moveForward(double inches) {

        int moveInches = (int) Math.round(ticksPerInch * inches);
        leftFrontDrive.setTargetPosition(leftFrontDrive.getCurrentPosition() + moveInches);
        leftBackDrive.setTargetPosition(leftBackDrive.getCurrentPosition() + moveInches);
        rightFrontDrive.setTargetPosition(rightFrontDrive.getCurrentPosition()+ moveInches);
        rightBackDrive.setTargetPosition(rightBackDrive.getCurrentPosition()+moveInches);

        leftFrontDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        leftBackDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightBackDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        leftFrontDrive.setPower(0.3);
        leftBackDrive.setPower(0.3);
        rightFrontDrive.setPower(0.3);
        rightBackDrive.setPower(0.3);

        while (opModeIsActive() &&
                (leftFrontDrive.isBusy() || rightFrontDrive.isBusy()) || leftBackDrive.isBusy() ||rightBackDrive.isBusy()) {

            telemetry.addLine("MOVING...");
        }

        leftFrontDrive.setPower(0);
        leftBackDrive.setPower(0);
        rightBackDrive.setPower(0);
        rightFrontDrive.setPower(0);

        leftFrontDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftBackDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightBackDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    public void rotateRight(int moveDegrees) {
        double turningDistance = (TRACK_WIDTH * moveDegrees) / 360.0;
        int degreesTurned = (int) Math.round(ticksPerInch * turningDistance);

        leftFrontDrive.setTargetPosition(leftFrontDrive.getCurrentPosition() + degreesTurned);
        leftBackDrive.setTargetPosition(leftBackDrive.getCurrentPosition() + degreesTurned);
        rightFrontDrive.setTargetPosition(rightFrontDrive.getCurrentPosition() - degreesTurned);
        rightBackDrive.setTargetPosition(rightBackDrive.getCurrentPosition() - degreesTurned);

        leftFrontDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        leftBackDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightBackDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        leftFrontDrive.setPower(0.7);
        leftBackDrive.setPower(0.7);
        rightFrontDrive.setPower(0.7);
        rightBackDrive.setPower(0.7);

        while (opModeIsActive() &&
                (leftFrontDrive.isBusy() || rightFrontDrive.isBusy()) || leftBackDrive.isBusy() ||rightBackDrive.isBusy()) {
        }

        leftFrontDrive.setPower(0);
        leftBackDrive.setPower(0);
        rightBackDrive.setPower(0);
        rightFrontDrive.setPower(0);

        leftFrontDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftBackDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightBackDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    public void shootAll() {
        launchMotor.setVelocity(FLYWHEEL_VELOCITY);
        while(launchMotor.getVelocity() < MIN_FLYWHEEL_VELOCITY){
            telemetry.addData("Launcher Velocity:", launchMotor.getVelocity());
        }
//        gateServo.setPosition(OPENED_POSITION);
        intakeMotor.setVelocity(700);
        transferMotor.setPower(.9);
        sleep(2000);
//        gateServo.setPosition(CLOSED_POSITION);
        intakeMotor.setVelocity(0);
        transferMotor.setPower(STOP_SPEED);
    }
}
