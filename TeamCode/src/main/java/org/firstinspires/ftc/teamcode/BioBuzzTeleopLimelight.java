package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import static java.lang.Thread.sleep;

import com.qualcomm.hardware.limelightvision.LLResult;              // ADDED: holds one reading from the Limelight camera
import com.qualcomm.hardware.limelightvision.LLResultTypes;         // ADDED: gives access to each AprilTag in a reading
import com.qualcomm.hardware.limelightvision.Limelight3A;           // ADDED: the Limelight 3A camera itself
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "BioBuzzTeleopLimelight", group = "StarterBot")
//@Disabled
public class BioBuzzTeleopLimelight extends OpMode {
    private DcMotorEx intakeMotor = null;
    private DcMotorEx transferMotor = null;
    private DcMotorEx leftFrontDrive = null;
    private DcMotorEx rightFrontDrive = null;
    private DcMotorEx leftBackDrive = null;
    private DcMotorEx rightBackDrive = null;
    //    private boolean intake = false;
    public final int INTAKE_VELOCITY = 2000;
    public final int BACKOUT_VELOCITY = -800;
    public final int TRANSFER_INIT_VELOCITY = 200;
    public final int TRANSFER_FINAl_VELOCITY = 2000;
    public final int FLYWHEEL_VELOCITY = 1100;
    public final int STOP_VELOCITY = 0;

    private DcMotorEx launchMotor = null;

    Servo gateServo = null;
    final double CLOSED_POSITION = 0.01;
    final double OPENED_POSITION = 0.20;
    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    private Limelight3A limelight = null;                  // ADDED: variable that will hold the Limelight camera

    // ADDED: ===== AUTO-ALIGN SETTINGS (mentor: change these numbers) =====
    final double ALIGN_TOLERANCE_DEG = 1.0;   // ADDED: how close to centered (in degrees) counts as aligned. Smaller = more precise but slower
    final double AIM_OFFSET_DEG = 0.0;        // ADDED: shifts the aim point. Positive aims the robot further right of the tag center
    final double TURN_KP = 0.015;             // ADDED: turn power per degree of error. Bigger = turns harder/faster
    final double MAX_TURN_POWER = 0.35;       // ADDED: fastest the robot is allowed to turn (0 to 1)
    final double MIN_TURN_POWER = 0.08;       // ADDED: slowest turn power that still moves the robot (so it doesn't stall near the target)
    final long SETTLE_MS = 150;               // ADDED: robot must stay inside the tolerance this many milliseconds before shooting
    final long ALIGN_TIMEOUT_MS = 2500;       // ADDED: gives up aligning after this long so shooting is never blocked forever
    final long NO_TAG_GIVE_UP_MS = 300;       // ADDED: if no tag is seen for this long, skip aligning and shoot as before
    final boolean REVERSE_TURN = false;       // ADDED: set to true if the robot turns AWAY from the tag

    @Override
    public void init() {
        intakeMotor = hardwareMap.get(DcMotorEx.class, "Intake");
        transferMotor = hardwareMap.get(DcMotorEx.class, "Transfer");
        launchMotor = hardwareMap.get(DcMotorEx.class, "Launcher");
        gateServo = hardwareMap.get(Servo.class,"Gate");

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

        intakeMotor.setDirection(DcMotor.Direction.FORWARD);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        transferMotor.setDirection(DcMotor.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        launchMotor.setDirection(DcMotor.Direction.FORWARD);

        intakeMotor.setZeroPowerBehavior(BRAKE);

        gateServo.setPosition(CLOSED_POSITION);

        limelight = hardwareMap.get(Limelight3A.class, "limelight"); // ADDED: finds the camera; "limelight" must match the Robot Configuration name
        limelight.pipelineSwitch(0);                                  // ADDED: selects pipeline 0 (the AprilTag pipeline in the Limelight web page)
        limelight.start();                                            // ADDED: starts the camera so it begins reading tags
    }

    @Override

    public void loop() {

        launchMotor.setVelocity(FLYWHEEL_VELOCITY);
        telemetry.addData("LaunchMotor",launchMotor.getVelocity());

        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        if(gamepad1.y){
            gateServo.setPosition(CLOSED_POSITION);
            intakeMotor.setVelocity(INTAKE_VELOCITY);
            transferMotor.setPower(0.4);
        }
        if(gamepad1.x){
            intakeMotor.setVelocity(STOP_VELOCITY);
            transferMotor.setPower(STOP_VELOCITY);
        }
        if(gamepad1.b){
            intakeMotor.setVelocity(BACKOUT_VELOCITY);
        }
        if(gamepad1.a) {
            gateServo.setPosition(CLOSED_POSITION);
            try {
                sleep(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            gateServo.setPosition(OPENED_POSITION);
        }
        if(gamepad1.right_bumper) {
            intakeMotor.setVelocity(STOP_VELOCITY);
            autoAlign();                                       // ADDED: turns the robot to face the AprilTag BEFORE the launcher fires
            while(launchMotor.getVelocity() < FLYWHEEL_VELOCITY-50);
            transferMotor.setPower(1);
            gateServo.setPosition(OPENED_POSITION);
        }
    }

    // ADDED: whole method. Turns the robot left/right until the AprilTag is centered in the camera, then returns so shooting continues.
    void autoAlign() {
        long startTime = System.currentTimeMillis();           // ADDED: remembers when aligning began (for the timeout)
        long lastTagTime = startTime;                          // ADDED: last time a tag was visible (for the no-tag give-up)
        long alignedSince = -1;                                // ADDED: time we first got inside the tolerance (-1 = not aligned yet)

        while (gamepad1.right_bumper                                              // ADDED: keep aligning only while the shoot button is held
                && System.currentTimeMillis() - startTime < ALIGN_TIMEOUT_MS) {   // ADDED: stop when the timeout is reached
            LLResultTypes.FiducialResult tag = null;                              // ADDED: the tag we will aim at (none yet)
            LLResult result = limelight.getLatestResult();                        // ADDED: gets the newest reading from the camera
            if (result != null && result.isValid() && result.getStaleness() < 100) { // ADDED: only trust a reading that is valid and under 100 ms old
                for (LLResultTypes.FiducialResult f : result.getFiducialResults()) {  // ADDED: goes through every AprilTag the camera sees (any tag ID)
                    if (tag == null || f.getTargetArea() > tag.getTargetArea()) {     // ADDED: keeps the biggest (closest) tag
                        tag = f;
                    }
                }
            }

            long now = System.currentTimeMillis();             // ADDED: current time in milliseconds
            if (tag == null) {                                 // ADDED: no tag visible right now
                mecanumDrive(0, 0, 0);                         // ADDED: stop turning while we can't see anything
                if (now - lastTagTime > NO_TAG_GIVE_UP_MS) break; // ADDED: no tag for too long, so skip aligning and let shooting continue
                continue;                                      // ADDED: otherwise try again with the next camera reading
            }
            lastTagTime = now;                                 // ADDED: remember that we just saw a tag

            double error = tag.getTargetXDegrees() - AIM_OFFSET_DEG; // ADDED: how many degrees the tag is off center (positive = tag is to the right)

            if (Math.abs(error) <= ALIGN_TOLERANCE_DEG) {      // ADDED: we are close enough to centered
                mecanumDrive(0, 0, 0);                         // ADDED: stop turning
                if (alignedSince < 0) alignedSince = now;      // ADDED: start the settle timer the first time we get aligned
                if (now - alignedSince >= SETTLE_MS) break;    // ADDED: stayed aligned long enough, so exit and let it shoot
            } else {                                           // ADDED: not centered yet, keep turning
                alignedSince = -1;                             // ADDED: reset the settle timer because we drifted out
                double power = Math.min(MAX_TURN_POWER,
                        Math.max(MIN_TURN_POWER, Math.abs(error) * TURN_KP)); // ADDED: turn power grows with the error but stays between the min and max
                mecanumDrive(0, 0,
                        Math.signum(error) * power * (REVERSE_TURN ? -1 : 1)); // ADDED: turns right if the tag is right, left if the tag is left (no driving forward/sideways)
            }
        }
        mecanumDrive(0, 0, 0);                                 // ADDED: make sure the wheels are stopped when aligning ends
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
        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftBackDrive.setPower(leftBackPower);
        rightBackDrive.setPower(rightBackPower);

// Telemetry
        telemetry.addData("Forward", forward);
        telemetry.addData("Strafe", strafe);
        telemetry.addData("Rotate", rotate);
        telemetry.addData("LF velocity", leftFrontDrive.getVelocity());
        telemetry.addData("RF velocity", rightFrontDrive.getVelocity());
        telemetry.addData("LB velocity", leftBackDrive.getVelocity());
        telemetry.addData("RB velocity", rightBackDrive.getVelocity());
    }
}