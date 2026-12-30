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
        c.xPodOffset.set(2.15527936698655);
        c.yPodOffset.set(1.8788686780585113);
        c.forwardTicksToInches.set(0.0030634343633178817);
        c.strafeTicksToInches.set(0.0019753069995687438);
        c.xPodDirection.set(Encoder.FORWARD);
        c.yPodDirection.set(Encoder.FORWARD);
        c.imu.set(new RevHubIMU(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.FORWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.DOWN
        )));
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.20521863815491576);
                Controller secondaryTranslationalForward = Controller.proportional(0.07582280325523799);
                Controller primaryTranslationalLateral = Controller.proportional(1.0906184606604472);
                Controller secondaryTranslationalLateral = Controller.proportional(0.402954379352053);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.00815230889499078));
                c.brake.set(Controller.proportionalFeedforward(0.006929462560742163));

                c.headingFeedback.set(Controller.proportional(1.5309464336828391));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.11884071509320117, -6.785603967227288E-4));

                c.linearBrakeCoefficients.set(Matrix.diag(0.08866170741532559, 0.09345485882060268));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0012280270963808935, 0.0018288949533926287));

                c.maxAchievableForwardVelocity.set(111.56492038599973);
                c.maxAchievableStrafeVelocity.set(59.985062458559966);
                c.naturalForwardDeceleration.set(50.760951272550166);
                c.naturalStrafeDeceleration.set(76.62786602316388);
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