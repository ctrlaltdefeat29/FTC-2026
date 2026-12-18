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
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

import java.util.List;

/**
 * WHAT THIS AUTO DOES
 *  1. INIT: shows on the Driver Station whether the Limelight can read the hive tags,
 *           and whether the hive looks TIPPED or NOT TIPPED. Press B = red, X = blue.
 *  2. START: keeps reading the hive. When the hive is in the "shoot" state (default:
 *           NOT TIPPED) it aligns to the tag and fires. If the hive is in the other state
 *           (or the tags can't be read) it WAITS and keeps reading.
 *  3. After SHOTS_TO_FIRE shots (or when time runs short) it PARKS and stops.
 *
 * The robot must start facing its hive with pollen loaded.
 *
 * FIRST-TIME SETUP (2 minutes): see the CALIBRATION notes in the settings block.
 */
@Autonomous(name = "BioBuzz Auto - Hive Check", group = "StarterBot")
public class Auto_Hive_Sense_Limelight extends LinearOpMode {

    // ======================= HARDWARE (names match BioBuzzTeleop) =======================
    private DcMotorEx transferMotor, launchMotor;                                   // feeds pollen / spins the flywheel
    private DcMotorEx leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive; // mecanum drive motors
    private Servo gateServo;                                                         // gate that holds pollen back
    private Limelight3A limelight;                                                   // the Limelight 3A camera

    // ======================= LAUNCHER SETTINGS (same as BioBuzzTeleop) =======================
    final int FLYWHEEL_VELOCITY = 1100;      // flywheel speed target
    final double CLOSED_POSITION = 0.01;     // gate servo position when closed (holds pollen)
    final double OPENED_POSITION = 0.20;     // gate servo position when open (lets pollen through)

    // ======================= MENTOR SETTINGS =======================

    // ---- 1. WHEN TO SHOOT ----
    // false = shoot when the hive is NOT TIPPED, wait while it is tipped (default).
    // true  = the opposite: wait until the hive HAS been tipped, then shoot.
    final boolean SHOOT_WHEN_TIPPED = false;

    // ---- 2. HOW "TIPPED" IS DETECTED (CALIBRATE THIS ONCE) ----
    // The Limelight sees each hive tag turn when the hive tips. We read ONE angle of the tag
    // and check whether it is close to the "not tipped" value.
    // CALIBRATION:
    //   a) Press INIT (not START). Look at the tag lines on the Driver Station
    //      (they show ROLL, PITCH, YAW and IMG angles for every hive tag).
    //   b) Put the hive in the NOT TIPPED state. Note which angle is steady, e.g. roll = 5.
    //   c) Tip the hive by hand. Note which angle jumps a lot, e.g. roll = 170.
    //   d) Set TIP_SIGNAL to that angle, NOT_TIPPED_CENTER_DEG to its NOT-tipped value,
    //      and NOT_TIPPED_HALF_WIDTH_DEG to about half the jump (so it can't be confused).
    //   e) Check that the screen now says NOT TIPPED / TIPPED correctly in both states.
    enum Signal { ROLL, PITCH, YAW, IMAGE_ANGLE }
    final Signal TIP_SIGNAL = Signal.ROLL;           // which angle tells us tipped vs not tipped
    final double NOT_TIPPED_CENTER_DEG = 0;          // the angle value when the hive is NOT tipped
    final double NOT_TIPPED_HALF_WIDTH_DEG = 90;     // within +/- this of the center = NOT tipped

    // ---- 3. READING FILTERS ----
    final int STABLE_READINGS_REQUIRED = 5;   // same answer this many readings in a row before acting (stops flicker)
    final long MAX_RESULT_AGE_MS = 100;       // ignore Limelight readings older than this (milliseconds)

    // ---- 4. SHOOTING ----
    final int SHOTS_TO_FIRE = 3;              // how many pollen to shoot before parking
    final long SHOOT_BURST_MS = 400;          // how long the transfer feeds ONE pollen (milliseconds)
    final long PAUSE_BETWEEN_SHOTS_MS = 300;  // pause after each shot so the flywheel recovers
    final long LATEST_PARK_START_MS = 22000;  // if still not done this many ms after START, give up and park

    // ---- 5. AUTO-ALIGN (turn to face the tag before each shot) ----
    final boolean ALIGN_BEFORE_SHOOT = true;  // false = shoot without turning
    final double ALIGN_TOLERANCE_DEG = 1.0;   // how close to centered counts as aligned (degrees)
    final double AIM_OFFSET_DEG = 0.0;        // shifts the aim point left/right (degrees)
    final double TURN_KP = 0.015;             // turn power per degree of error (bigger = turns harder)
    final double MAX_TURN_POWER = 0.35;       // fastest the robot may turn (0 to 1)
    final double MIN_TURN_POWER = 0.08;       // slowest turn that still moves the robot
    final long ALIGN_SETTLE_MS = 150;         // must stay aligned this long before the shot
    final long ALIGN_TIMEOUT_MS = 2000;       // give up aligning after this long
    final boolean REVERSE_TURN = false;       // set true if the robot turns AWAY from the tag

    // ---- 6. PARKING (set these for YOUR field position and robot size) ----
    // Distances are measured from where the robot is when it finishes shooting.
    final double PARK_FORWARD_INCHES = 0;     // + = forward, - = backward   (0 = no movement)
    final double PARK_STRAFE_INCHES = 0;      // + = right,   - = left       (0 = no movement)
    // To find TICKS_PER_INCH: drive the robot a measured distance (e.g. 24 in) in TeleOp,
    // read the drive motor encoder ticks, then divide ticks by inches.
    // Default below is an example only (goBILDA 312 rpm motors + 96 mm wheels).
    final double TICKS_PER_INCH = 45.3;           // encoder ticks per inch driving forward/back
    final double STRAFE_TICKS_PER_INCH = 50.0;    // encoder ticks per inch strafing (usually a bit higher)
    final double PARK_POWER = 0.5;                // driving speed while parking (0 to 1)
    final long PARK_TIMEOUT_MS = 5000;            // stop parking after this long even if not there yet

    // ======================= HIVE TAG IDs =======================
    final int RED_MIN = 30, RED_MAX = 37;     // red hive tag IDs
    final int BLUE_MIN = 38, BLUE_MAX = 45;   // blue hive tag IDs
    boolean redAlliance = true;               // changed with B / X during INIT

    // ======================= READING RESULTS (filled by readHive()) =======================
    enum HiveState { NOT_TIPPED, TIPPED, CANNOT_READ }
    HiveState lastState = HiveState.CANNOT_READ;  // newest hive reading
    long lastResultAgeMs = -1;                    // how old the newest Limelight data is
    int tagsSeenTotal = 0;                        // all tags the camera sees (any ID)
    int allianceTagsSeen = 0;                     // tags that belong to OUR hive
    StringBuilder idsSeen = new StringBuilder();  // list of every tag ID seen
    List<String> tagLines = new java.util.ArrayList<>();   // one Driver Station line per hive tag
    LLResultTypes.FiducialResult aimTag = null;   // the tag we turn toward before shooting

    @Override
    public void runOpMode() {
        initHardware();

        // ---------------- INIT: pick alliance, check the Limelight, check calibration ----------------
        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.b) redAlliance = true;      // B = red alliance
            if (gamepad1.x) redAlliance = false;     // X = blue alliance

            lastState = readHive();                  // ask the Limelight what it sees right now
            telemetry.addData("Alliance (B = red, X = blue)", redAlliance ? "RED" : "BLUE");
            showLimelightStatus();
            if (PARK_FORWARD_INCHES == 0 && PARK_STRAFE_INCHES == 0) {
                telemetry.addLine("WARNING: park distance not set (robot will not move to park)");
            }
            telemetry.update();
        }
        if (isStopRequested()) return;

        // ---------------- RUN: keep reading, shoot when allowed, then park ----------------
        HiveState shootState = SHOOT_WHEN_TIPPED ? HiveState.TIPPED : HiveState.NOT_TIPPED; // the hive state we want before shooting
        launchMotor.setVelocity(FLYWHEEL_VELOCITY);   // spin the flywheel up and keep it spinning
        long startTime = System.currentTimeMillis();  // used for the "latest park start" deadline
        int shots = 0;                                // pollen shot so far
        int stable = 0;                               // how many readings in a row matched shootState

        while (opModeIsActive()
                && shots < SHOTS_TO_FIRE                                            // stop after enough shots
                && System.currentTimeMillis() - startTime < LATEST_PARK_START_MS) { // or when time is running out

            lastState = readHive();                                   // read the Limelight again
            stable = (lastState == shootState) ? stable + 1 : 0;      // any other reading resets the count
            boolean hiveOk = stable >= STABLE_READINGS_REQUIRED;      // hive has been in the shoot state long enough
            boolean flywheelReady = launchMotor.getVelocity() >= FLYWHEEL_VELOCITY - 50;

            if (hiveOk && flywheelReady) {
                if (ALIGN_BEFORE_SHOOT) alignToTag();                 // turn to face the tag first

                if (readHive() == shootState) {                       // check again right before firing
                    shootOnce();                                      // feed one pollen
                    shots++;
                    sleep(PAUSE_BETWEEN_SHOTS_MS);
                }
                stable = 0;                                           // must read the hive again before the next shot
            }

            // ---- Driver Station: what the robot is doing and why ----
            String status;
            if (lastState == HiveState.CANNOT_READ)  status = "WAITING - cannot read hive tags";
            else if (lastState != shootState)        status = SHOOT_WHEN_TIPPED ? "WAITING - hive not tipped yet" : "WAITING - hive is TIPPED";
            else if (!hiveOk)                        status = "confirming reading...";
            else if (!flywheelReady)                 status = "spinning up flywheel...";
            else                                     status = "SHOOTING";
            telemetry.addData("STATUS", status);
            telemetry.addData("Shots fired", shots + " / " + SHOTS_TO_FIRE);
            telemetry.addData("Flywheel ready", flywheelReady);
            showLimelightStatus();
            telemetry.update();
            sleep(20);   // small pause so we don't overload the Limelight
        }

        // ---------------- PARK ----------------
        launchMotor.setVelocity(0);                  // flywheel off
        transferMotor.setPower(0);                   // transfer off
        gateServo.setPosition(CLOSED_POSITION);      // gate closed
        stopDrive();
        telemetry.addData("STATUS", "PARKING");
        telemetry.update();
        driveInches(PARK_FORWARD_INCHES, PARK_STRAFE_INCHES);   // drive to the parking spot

        limelight.stop();
        while (opModeIsActive()) {                   // stay here so the final message can be read
            telemetry.addData("STATUS", "DONE - shots fired: " + shots);
            telemetry.update();
            sleep(100);
        }
    }

    // ======================= LIMELIGHT READING =======================

    // Asks the Limelight what it sees and decides if OUR hive is tipped or not.
    //   NOT_TIPPED  = at least one of our hive tags has the "not tipped" angle
    //   TIPPED      = we see our hive tags, but none has the "not tipped" angle
    //   CANNOT_READ = camera not working, old data, or no usable hive tag in view
    private HiveState readHive() {
        // clear the results from the last reading
        tagsSeenTotal = 0;
        allianceTagsSeen = 0;
        idsSeen.setLength(0);
        tagLines.clear();
        aimTag = null;

        LLResult result = limelight.getLatestResult();            // newest data from the Limelight
        if (result == null) {
            lastResultAgeMs = -1;                                  // no data at all
            return HiveState.CANNOT_READ;
        }
        lastResultAgeMs = result.getStaleness();                   // how old this data is (ms)
        if (!result.isValid() || lastResultAgeMs > MAX_RESULT_AGE_MS) {
            return HiveState.CANNOT_READ;                          // data is invalid or too old to trust
        }

        int min = redAlliance ? RED_MIN : BLUE_MIN;                // our alliance's tag ID range
        int max = redAlliance ? RED_MAX : BLUE_MAX;

        List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
        tagsSeenTotal = tags.size();

        int notTippedTags = 0;                                     // our tags showing the "not tipped" angle
        int tippedTags = 0;                                        // our tags NOT showing it
        LLResultTypes.FiducialResult bestNotTipped = null;         // biggest (closest) tag of each kind
        LLResultTypes.FiducialResult bestTipped = null;

        for (LLResultTypes.FiducialResult f : tags) {
            int id = f.getFiducialId();
            idsSeen.append(id).append(' ');
            if (id < min || id > max) continue;                    // ignore the other alliance's tags
            allianceTagsSeen++;

            // one line per tag so you can calibrate on the Driver Station
            tagLines.add(String.format("ID %d | roll %.0f pitch %.0f yaw %.0f img %.0f",
                    id,
                    signalValue(f, Signal.ROLL), signalValue(f, Signal.PITCH),
                    signalValue(f, Signal.YAW), signalValue(f, Signal.IMAGE_ANGLE)));

            double angle = signalValue(f, TIP_SIGNAL);             // the angle we use to decide
            if (Double.isNaN(angle)) continue;                     // this tag has no angle data, skip it

            // is the angle close to the "not tipped" value? (wraps around at +/-180)
            boolean looksNotTipped = Math.abs(
                    AngleUnit.normalizeDegrees(angle - NOT_TIPPED_CENTER_DEG)) <= NOT_TIPPED_HALF_WIDTH_DEG;

            if (looksNotTipped) {
                notTippedTags++;
                if (bestNotTipped == null || f.getTargetArea() > bestNotTipped.getTargetArea()) bestNotTipped = f;
            } else {
                tippedTags++;
                if (bestTipped == null || f.getTargetArea() > bestTipped.getTargetArea()) bestTipped = f;
            }
        }

        if (notTippedTags + tippedTags == 0) return HiveState.CANNOT_READ;   // no usable hive tag in view

        // aim at the biggest tag that matches the state we want to shoot in
        aimTag = SHOOT_WHEN_TIPPED
                ? (bestTipped != null ? bestTipped : bestNotTipped)
                : (bestNotTipped != null ? bestNotTipped : bestTipped);

        return notTippedTags > 0 ? HiveState.NOT_TIPPED : HiveState.TIPPED;
    }

    // Returns one angle (degrees) of a tag. Returns NaN if the Limelight didn't provide it.
    private double signalValue(LLResultTypes.FiducialResult f, Signal s) {
        if (s == Signal.IMAGE_ANGLE) {
            // angle of the tag's first edge in the camera image (uses the tag corner points)
            List<List<Double>> c = f.getTargetCorners();
            if (c == null || c.size() < 2 || c.get(0).size() < 2 || c.get(1).size() < 2) return Double.NaN;
            return Math.toDegrees(Math.atan2(
                    c.get(1).get(1) - c.get(0).get(1),
                    c.get(1).get(0) - c.get(0).get(0)));
        }
        Pose3D pose = f.getTargetPoseCameraSpace();    // tag's 3D position/rotation (needs 3D on in the pipeline)
        if (pose == null) return Double.NaN;
        YawPitchRollAngles o = pose.getOrientation();
        if (o == null) return Double.NaN;
        switch (s) {
            case ROLL:  return o.getRoll(AngleUnit.DEGREES);
            case PITCH: return o.getPitch(AngleUnit.DEGREES);
            case YAW:   return o.getYaw(AngleUnit.DEGREES);
            default:    return Double.NaN;
        }
    }

    // Prints the Limelight status block on the Driver Station (used in INIT and RUN)
    private void showLimelightStatus() {
        telemetry.addLine("------ LIMELIGHT ------");
        telemetry.addData("Limelight connected", limelight.isConnected());   // false = check cable / config name
        telemetry.addData("Limelight running", limelight.isRunning());       // false = camera not started
        telemetry.addData("Data age (ms)", lastResultAgeMs);                 // -1 = no data
        telemetry.addData("All tag IDs seen", tagsSeenTotal == 0 ? "none" : idsSeen.toString());
        telemetry.addData("Our hive tags seen", allianceTagsSeen);
        telemetry.addData("CAN READ HIVE TAGS?", lastState == HiveState.CANNOT_READ ? "NO" : "YES");
        telemetry.addData("HIVE STATE", lastState);                          // NOT_TIPPED / TIPPED / CANNOT_READ
        for (int i = 0; i < tagLines.size() && i < 4; i++) {                 // calibration numbers (max 4 tags)
            telemetry.addLine(tagLines.get(i));
        }
    }

    // ======================= ALIGNING AND SHOOTING =======================

    // Turns the robot until the aim tag is centered in the camera. Stops early if the hive state changes.
    private void alignToTag() {
        HiveState shootState = SHOOT_WHEN_TIPPED ? HiveState.TIPPED : HiveState.NOT_TIPPED;
        long start = System.currentTimeMillis();     // for the timeout
        long alignedSince = -1;                      // when we first got inside the tolerance (-1 = not yet)

        while (opModeIsActive() && System.currentTimeMillis() - start < ALIGN_TIMEOUT_MS) {
            if (readHive() != shootState || aimTag == null) break;    // hive changed or tag lost: stop aligning

            double error = aimTag.getTargetXDegrees() - AIM_OFFSET_DEG;  // + = tag is to the right of center
            long now = System.currentTimeMillis();

            if (Math.abs(error) <= ALIGN_TOLERANCE_DEG) {            // centered
                stopDrive();
                if (alignedSince < 0) alignedSince = now;            // start the settle timer
                if (now - alignedSince >= ALIGN_SETTLE_MS) break;    // stayed centered long enough
            } else {                                                 // still off center, keep turning
                alignedSince = -1;
                double power = Math.min(MAX_TURN_POWER,
                        Math.max(MIN_TURN_POWER, Math.abs(error) * TURN_KP));
                turn(Math.signum(error) * power * (REVERSE_TURN ? -1 : 1));   // right if tag is right, left if left
            }
            sleep(10);
        }
        stopDrive();
    }

    // Feeds ONE pollen: gate opens, transfer runs for SHOOT_BURST_MS, then gate closes.
    private void shootOnce() {
        gateServo.setPosition(OPENED_POSITION);
        transferMotor.setPower(1);
        sleep(SHOOT_BURST_MS);
        transferMotor.setPower(0);
        gateServo.setPosition(CLOSED_POSITION);
    }

    // ======================= DRIVING =======================

    // Turns in place. Positive = turn right, negative = turn left.
    private void turn(double rotate) {
        leftFrontDrive.setPower(rotate);
        leftBackDrive.setPower(rotate);
        rightFrontDrive.setPower(-rotate);
        rightBackDrive.setPower(-rotate);
    }

    private void stopDrive() {
        turn(0);
    }

    // Drives a distance using the wheel encoders. forwardIn: + forward. strafeIn: + right.
    private void driveInches(double forwardIn, double strafeIn) {
        if (forwardIn == 0 && strafeIn == 0) return;                  // nothing to do

        int f = (int) Math.round(forwardIn * TICKS_PER_INCH);         // forward distance in encoder ticks
        int s = (int) Math.round(strafeIn * STRAFE_TICKS_PER_INCH);   // sideways distance in encoder ticks

        setDriveMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);         // zero the encoders
        leftFrontDrive.setTargetPosition(f + s);                      // mecanum wheel math (same as TeleOp)
        rightFrontDrive.setTargetPosition(f - s);
        leftBackDrive.setTargetPosition(f - s);
        rightBackDrive.setTargetPosition(f + s);
        setDriveMode(DcMotor.RunMode.RUN_TO_POSITION);                // motors drive to their targets
        leftFrontDrive.setPower(PARK_POWER);
        rightFrontDrive.setPower(PARK_POWER);
        leftBackDrive.setPower(PARK_POWER);
        rightBackDrive.setPower(PARK_POWER);

        long start = System.currentTimeMillis();
        while (opModeIsActive()
                && (leftFrontDrive.isBusy() || rightFrontDrive.isBusy()
                || leftBackDrive.isBusy() || rightBackDrive.isBusy())
                && System.currentTimeMillis() - start < PARK_TIMEOUT_MS) {
            sleep(10);                                                // wait until parked (or timeout)
        }

        stopDrive();
        setDriveMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);            // back to normal power mode
    }

    private void setDriveMode(DcMotor.RunMode mode) {
        leftFrontDrive.setMode(mode);
        rightFrontDrive.setMode(mode);
        leftBackDrive.setMode(mode);
        rightBackDrive.setMode(mode);
    }

    // ======================= SETUP =======================

    private void initHardware() {
        transferMotor = hardwareMap.get(DcMotorEx.class, "Transfer");
        launchMotor = hardwareMap.get(DcMotorEx.class, "Launcher");
        gateServo = hardwareMap.get(Servo.class, "Gate");

        leftFrontDrive = hardwareMap.get(DcMotorEx.class, "FrontLeft");
        rightFrontDrive = hardwareMap.get(DcMotorEx.class, "RightFront");
        leftBackDrive = hardwareMap.get(DcMotorEx.class, "LeftBack");
        rightBackDrive = hardwareMap.get(DcMotorEx.class, "RightBack");

        leftFrontDrive.setDirection(DcMotor.Direction.FORWARD);       // same directions as BioBuzzTeleop
        rightFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.REVERSE);

        leftFrontDrive.setZeroPowerBehavior(BRAKE);                   // hold position when power is 0
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);
        setDriveMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        transferMotor.setDirection(DcMotor.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        launchMotor.setDirection(DcMotor.Direction.FORWARD);

        gateServo.setPosition(CLOSED_POSITION);

        // ---- Limelight setup ----
        limelight = hardwareMap.get(Limelight3A.class, "limelight");  // name must match Robot Configuration
        limelight.pipelineSwitch(0);                                  // pipeline 0 must be the AprilTag pipeline
        limelight.setPollRateHz(100);                                 // ask the camera for data 100 times per second
        limelight.start();                                            // start the camera
    }
}