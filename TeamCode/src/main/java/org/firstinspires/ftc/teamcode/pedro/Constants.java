package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.Encoder;
import com.pedropathing.revhub.localizers.RevHubIMU;
import com.pedropathing.revhub.localizers.TwoWheelConfig;
import com.pedropathing.revhub.localizers.TwoWheelLocalizer;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("FrontLeft");
        c.frontRightName.set("RightFront");
        c.backLeftName.set("LeftBack");
        c.backRightName.set("RightBack");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });
    public static TwoWheelConfig localizerConfig = new TwoWheelConfig(c -> {
        c.xPodName.set("RightFront");
        c.yPodName.set("FrontLeft");
        c.imuName.set("imu");
        c.xPodOffset.set(0.20379208577602015);
        c.yPodOffset.set(-40.809898647017675);
        c.forwardTicksToInches.set(0.0019840384951031334);
        c.strafeTicksToInches.set(0.0058096725715024765);
        c.xPodDirection.set(Encoder.FORWARD);
        c.yPodDirection.set(Encoder.FORWARD);
        c.imu.set(new RevHubIMU(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.FORWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.DOWN
        )));
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3487070272502648);
                Controller secondaryTranslationalForward = Controller.proportional(0.1288379289455996);
                Controller primaryTranslationalLateral = Controller.proportional(0.18136718453950226);
                Controller secondaryTranslationalLateral = Controller.proportional(0.06701032846692108);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.012478118577840789));
                c.brake.set(Controller.proportionalFeedforward(0.01060640079116467));

                c.headingFeedback.set(Controller.proportional(16.754913737268005));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.112762815159811, -6.078504496910418E-4));

                c.linearBrakeCoefficients.set(Matrix.diag(0.10595155799646847, 0.03551006498323045));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0011675365032445064, 8.30524418233049E-4));

                c.maxAchievableForwardVelocity.set(79.84656454065595);
                c.maxAchievableStrafeVelocity.set(145.65324003616996);
                c.naturalForwardDeceleration.set(36.14917179896966);
                c.naturalStrafeDeceleration.set(122.95560754360402);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new TwoWheelLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );

    }

}