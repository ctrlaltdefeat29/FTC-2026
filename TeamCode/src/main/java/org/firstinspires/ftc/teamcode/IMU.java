package org.firstinspires.ftc.teamcode;


import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class IMU {
    public com.qualcomm.robotcore.hardware.IMU imu;

    public void init(HardwareMap hwMap){
        imu = hwMap.get(com.qualcomm.robotcore.hardware.IMU.class, "imu");

        RevHubOrientationOnRobot RevOrientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.FORWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.LEFT
        );
        imu.initialize(new com.qualcomm.robotcore.hardware.IMU.Parameters(RevOrientation));
    }
    public double getYaw(){
        return(imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
    }
    public double getPitch(){return(imu.getRobotYawPitchRollAngles().getPitch(AngleUnit.DEGREES));}
    public double getRoll(){
        return(imu.getRobotYawPitchRollAngles().getRoll(AngleUnit.DEGREES));
    }
}
