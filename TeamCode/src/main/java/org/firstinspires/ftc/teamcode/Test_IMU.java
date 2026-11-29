package org.firstinspires.ftc.teamcode;


import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Test_IMU {
    public IMU imu;

    public void init(HardwareMap hwMap){
        imu = hwMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot RevOrientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.FORWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.LEFT
        );
        imu.initialize(new IMU.Parameters(RevOrientation));
    }
    public double getYaw(){
        return(imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
    }
    public double getPitch(){
        return(imu.getRobotYawPitchRollAngles().getPitch(AngleUnit.DEGREES));
    }
    public double getRoll(){
        return(imu.getRobotYawPitchRollAngles().getRoll(AngleUnit.DEGREES));
    }
}
