package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.util.List;

/**
 * TEST ONLY. Does not use any motors or the drive code.
 * It only asks the Limelight which AprilTags it sees and prints them.
 */
@TeleOp(name = "Limelight Tag Reader", group = "Test")
public class LimelightTagReader extends OpMode {

    private Limelight3A limelight;

    // ---- Settings you may need to change ----
    private static final String LIMELIGHT_NAME = "limelight"; // must match the name in Robot Configuration
    private static final int APRILTAG_PIPELINE = 0;           // pipeline number set up in the Limelight web page

    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class, LIMELIGHT_NAME);
        limelight.pipelineSwitch(APRILTAG_PIPELINE);
        telemetry.addLine("Initialized - press START");
    }

    @Override
    public void start() {
        limelight.start();
    }

    @Override
    public void loop() {
        telemetry.addData("Limelight connected", limelight.isConnected());
        telemetry.addData("Limelight running", limelight.isRunning());

        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
            telemetry.addData("Tags seen", tags.size());

            for (LLResultTypes.FiducialResult tag : tags) {
                int id = tag.getFiducialId();
                telemetry.addLine(String.format("ID %d (%s) | tx %.1f deg | ty %.1f deg",
                        id, groupOf(id), tag.getTargetXDegrees(), tag.getTargetYDegrees()));
            }
        } else {
            telemetry.addLine("No tags detected");
        }

        telemetry.update();
    }

    // Red hive tags are 30-37, blue hive tags are 38-45
    private String groupOf(int id) {
        if (id >= 30 && id <= 37) return "RED hive";
        if (id >= 38 && id <= 45) return "BLUE hive";
        return "other tag";
    }

    @Override
    public void stop() {
        limelight.stop();
    }
}