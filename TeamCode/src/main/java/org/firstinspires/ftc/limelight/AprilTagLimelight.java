package org.firstinspires.ftc.limelight;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;


import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

@TeleOp(name = "LLtest", group = "StarterBot")
@Disabled
public class AprilTagLimelight extends OpMode {
    private Limelight3A limelight;
    private IMU imu;
    private double CameraHeight = 15.132; //inches
    private double GoalHeight = 54; //inches
    private double CameraAngle = 32.2; //angle A


    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class,"limelight");

        limelight.pipelineSwitch(8); //april tag #11 pipeline
        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);// double check both directions...
        imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));
    }

    @Override
    public void start() {
        limelight.start();
    }

    @Override
    public void loop() {
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw());
        LLResult llResult = limelight.getLatestResult();
        if (llResult != null && llResult.isValid()){
            Pose3D botpose = llResult.getBotpose_MT2();
            for(LLResultTypes.FiducialResult tag: llResult.getFiducialResults()){
                int tagID = tag.getFiducialId();
                telemetry.addData("TagID", tagID);
            }
            telemetry.addData("Tx", llResult.getTx());
            telemetry.addData("Ty", llResult.getTy());
            telemetry.addData("Ta", llResult.getTa());
            telemetry.addData("DirectDistance", getDirectDistance(llResult.getTy()));
            telemetry.addData("HorizontalDistance", getHorizontalDistance(llResult.getTy()));

        } else {
            telemetry.addData("No valid target", "Nope");
        }

    }

    public double getDirectDistance(double ty){
        double heightDifference = GoalHeight - CameraHeight;
        double angleInDegrees = CameraAngle + ty;

        return heightDifference / Math.sin(Math.toRadians(angleInDegrees));
    }
    public double getHorizontalDistance(double ty){
        double heightDifference = GoalHeight - CameraHeight;
        double angleInDegrees = CameraAngle + ty;

        return heightDifference / Math.tan(Math.toRadians(angleInDegrees));
    }


}
