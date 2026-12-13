package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

/**
 * Autonomous: robot starts already facing its hive with pollen loaded.
 * The Limelight looks at the hive's AprilTags. A tag that looks right-side up means that
 * cell is up and scorable ("not tipped") -> align and shoot.
 * Tags that look upside down (or no tag seen) means the cell is tipped down -> wait.
 * <p>
 * During INIT: press B for RED alliance, X for BLUE alliance. The telemetry shows what the
 * Limelight sees, so you can test by hand-tipping the hive before pressing START.
 */
@Autonomous(name = "BioBuzz Auto - Hive Check", group = "StarterBot")
public class Auto_Hive_Sense_Limelight extends LinearOpMode {

    // ---- Hardware (same names as BioBuzzTeleop) ----
    private DcMotorEx transferMotor, launchMotor;
    private DcMotorEx leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive;
    private Servo gateServo;
    private Limelight3A limelight;

    // ---- Launcher settings (same as BioBuzzTeleop) ----
    final int FLYWHEEL_VELOCITY = 1100;
    final double CLOSED_POSITION = 0.01;
    final double OPENED_POSITION = 0.20;

    // ==================== MENTOR SETTINGS ====================
    // --- Tipped / not tipped detection ---
    final double SCORABLE_MAX_ABS_ROLL = 90;  // tag roll inside +/- this many degrees = right-side up = not tipped
    final double ROLL_OFFSET_DEG = 0;         // add/subtract if the camera is mounted rotated, or the roll reads wrong
    final int SCORABLE_FRAMES_REQUIRED = 5;   // consecutive "not tipped" readings needed before shooting (filters flicker)
    final long MAX_RESULT_AGE_MS = 100;       // ignore camera readings older than this

    // --- Shooting ---
    final long AUTO_DURATION_MS = 29000;      // stop after this long (auto is 30 s)
    final long SHOOT_BURST_MS = 400;          // how long the transfer feeds pollen per shot
    final long PAUSE_BETWEEN_SHOTS_MS = 300;  // pause after each shot so the flywheel recovers

    // --- Auto-align before each shot ---
    final boolean ALIGN_BEFORE_SHOOT = true;  // false = shoot without turning
    final double ALIGN_TOLERANCE_DEG = 1.0;   // how close to centered counts as aligned
    final double AIM_OFFSET_DEG = 0.0;        // shifts the aim point left/right
    final double TURN_KP = 0.015;             // turn power per degree of error
    final double MAX_TURN_POWER = 0.35;       // fastest turn
    final double MIN_TURN_POWER = 0.08;       // slowest turn that still moves the robot
    final long ALIGN_SETTLE_MS = 150;         // must stay aligned this long before the shot
    final long ALIGN_TIMEOUT_MS = 2000;       // give up aligning after this long
    final boolean REVERSE_TURN = false;       // true if the robot turns AWAY from the tag
    // =========================================================

    // Hive AprilTags: red 30-37, blue 38-45
    final int RED_MIN = 30, RED_MAX = 37, BLUE_MIN = 38, BLUE_MAX = 45;
    boolean redAlliance = true;

    // Filled in by checkHive()
    int uprightTags = 0;
    int upsideDownTags = 0;
    LLResultTypes.FiducialResult aimTag = null;   // biggest right-side-up tag, used for aligning

    @Override
    public void runOpMode() {
        initHardware();

        // ---- INIT: pick alliance and watch what the Limelight sees ----
        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.b) redAlliance = true;
            if (gamepad1.x) redAlliance = false;

            boolean notTipped = checkHive();
            telemetry.addData("Alliance (B = red, X = blue)", redAlliance ? "RED" : "BLUE");
            telemetry.addData("Hive", notTipped ? "NOT TIPPED (scorable)" : "TIPPED / no tag (wait)");
            telemetry.addData("Right-side-up tags", uprightTags);
            telemetry.addData("Upside-down tags", upsideDownTags);
            telemetry.update();
        }
        if (isStopRequested()) return;

        // ---- RUN ----
        launchMotor.setVelocity(FLYWHEEL_VELOCITY);   // spin up and keep spinning the whole time
        long startTime = System.currentTimeMillis();
        int goodReadings = 0;
        int shots = 0;

        while (opModeIsActive() && System.currentTimeMillis() - startTime < AUTO_DURATION_MS) {
            boolean notTipped = checkHive();
            goodReadings = notTipped ? goodReadings + 1 : 0;   // any bad reading resets the count

            boolean hiveReady = goodReadings >= SCORABLE_FRAMES_REQUIRED;
            boolean flywheelReady = launchMotor.getVelocity() >= FLYWHEEL_VELOCITY - 50;

            if (hiveReady && flywheelReady) {
                if (ALIGN_BEFORE_SHOOT) alignToTag();

                // re-check right before firing in case the hive tipped while we turned
                if (checkHive()) {
                    shootOnce();
                    shots++;
                    sleep(PAUSE_BETWEEN_SHOTS_MS);
                }
                goodReadings = 0;   // must see the hive ready again before the next shot
            }

            telemetry.addData("Status", hiveReady ? "NOT TIPPED - shooting" : "TIPPED / no tag - WAITING");
            telemetry.addData("Shots fired", shots);
            telemetry.addData("Right-side-up tags", uprightTags);
            telemetry.addData("Upside-down tags", upsideDownTags);
            telemetry.addData("Flywheel ready", flywheelReady);
            telemetry.update();
            sleep(20);
        }

        // ---- END ----
        stopDrive();
        transferMotor.setPower(0);
        gateServo.setPosition(CLOSED_POSITION);
        launchMotor.setVelocity(0);
        limelight.stop();
    }

    // Returns true if our hive has a scorable (right-side-up) cell in view = NOT tipped.
    // Returns false if we only see upside-down tags, or see nothing = tipped / unknown, so wait.
    private boolean checkHive() {
        uprightTags = 0;
        upsideDownTags = 0;
        aimTag = null;

        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid() || result.getStaleness() > MAX_RESULT_AGE_MS) {
            return false;
        }

        int min = redAlliance ? RED_MIN : BLUE_MIN;
        int max = redAlliance ? RED_MAX : BLUE_MAX;

        for (LLResultTypes.FiducialResult f : result.getFiducialResults()) {
            int id = f.getFiducialId();
            if (id < min || id > max) continue;           // ignore the other alliance's tags

            Pose3D pose = f.getTargetPoseCameraSpace();   // needs 3D enabled in the Limelight pipeline
            if (pose == null) continue;

            double roll = AngleUnit.normalizeDegrees(
                    pose.getOrientation().getRoll(AngleUnit.DEGREES) - ROLL_OFFSET_DEG);

            if (Math.abs(roll) < SCORABLE_MAX_ABS_ROLL) {
                uprightTags++;
                if (aimTag == null || f.getTargetArea() > aimTag.getTargetArea()) {
                    aimTag = f;                           // aim at the biggest right-side-up tag
                }
            } else {
                upsideDownTags++;
            }
        }
        return uprightTags > 0;
    }

    // Turns the robot until the right-side-up tag is centered. Stops early if the hive tips.
    private void alignToTag() {
        long start = System.currentTimeMillis();
        long alignedSince = -1;

        while (opModeIsActive() && System.currentTimeMillis() - start < ALIGN_TIMEOUT_MS) {
            if (!checkHive()) break;                      // lost the tag or the hive tipped

            double error = aimTag.getTargetXDegrees() - AIM_OFFSET_DEG;   // + = tag is to the right
            long now = System.currentTimeMillis();

            if (Math.abs(error) <= ALIGN_TOLERANCE_DEG) {
                stopDrive();
                if (alignedSince < 0) alignedSince = now;
                if (now - alignedSince >= ALIGN_SETTLE_MS) break;
            } else {
                alignedSince = -1;
                double power = Math.min(MAX_TURN_POWER,
                        Math.max(MIN_TURN_POWER, Math.abs(error) * TURN_KP));
                turn(Math.signum(error) * power * (REVERSE_TURN ? -1 : 1));
            }
            sleep(10);
        }
        stopDrive();
    }

    // Feeds one pollen (same feed as the right bumper in BioBuzzTeleop)
    private void shootOnce() {
        gateServo.setPosition(OPENED_POSITION);
        transferMotor.setPower(1);
        sleep(SHOOT_BURST_MS);
        transferMotor.setPower(0);
        gateServo.setPosition(CLOSED_POSITION);
    }

    // Positive = turn right, negative = turn left
    private void turn(double rotate) {
        leftFrontDrive.setPower(rotate);
        leftBackDrive.setPower(rotate);
        rightFrontDrive.setPower(-rotate);
        rightBackDrive.setPower(-rotate);
    }

    private void stopDrive() {
        turn(0);
    }

    private void initHardware() {
        transferMotor = hardwareMap.get(DcMotorEx.class, "Transfer");
        launchMotor = hardwareMap.get(DcMotorEx.class, "Launcher");
        gateServo = hardwareMap.get(Servo.class, "Gate");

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

        transferMotor.setDirection(DcMotor.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        launchMotor.setDirection(DcMotor.Direction.FORWARD);

        gateServo.setPosition(CLOSED_POSITION);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);   // AprilTag pipeline
        limelight.start();
    }
}