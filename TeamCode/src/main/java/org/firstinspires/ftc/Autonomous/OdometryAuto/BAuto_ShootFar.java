package org.firstinspires.ftc.Autonomous.OdometryAuto;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//@Disabled
@Autonomous
public class BAuto_ShootFar extends OpMode {
    ElapsedTime timer = new ElapsedTime();
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    /*
    Poses are points on the field;
    Bottom left corner is 0,0, by the Red garden
    Top right corner is 141.5,141.5 by the Blue garden
    private final Pose (name) = p.of(x,y,heading)
    heading is degrees. 0 points to Blue parking, 90 points to red's parking flower.
     */
    private final Pose RGarden = p.of(11.7916, 11.7916,270);
    private final Pose BGarden = p.of(129.083, 129.083,90);
    private final Pose RFlowerG = p.of(11.7916,47.16,180);
    private final Pose BFlowerG = p.of(129.083,94.333,0);
    private final Pose RParkClose = p.of(11.7916,94.333,0);
    private final Pose BParkClose = p.of(129.083,47.16,180);
    private final Pose RParkFar = p.of(11.7916,117.916,0);
    private final Pose BParkFar = p.of(129.083,23.583,180);
    private final Pose RFlowerP = p.of(47.16,129.083,90);
    private final Pose BFlowerP = p.of(94.333,11.7916,270);
    private final Pose RCloseStart = p.of(58.9583,11.7916,90);
    private final Pose BCloseStart = p.of(82.5416,129.083,270);
    private final Pose RFarStart = p.of(58.9583,129.083,270);
    private final Pose BFarStart = p.of(82.5416,11.7916,90);
    private final Pose RPrepPark = p.of(58.9583,106.125,0);
    private final Pose BPrepPark = p.of(82.5416,35.375,180);
    private final Pose RCPtoGarden = p.of(23.5833,47.16,90);
    private final Pose BCPtoGarden = p.of(117.916,94.333,315);
    /*
    Paths are lines that connect Poses.
    private Path (name){
        return line([start pose], [end pose]).linear([start heading, [end heading])
    }
    private Path (name) {
        return curve([startPose], [controlPose], [endPose])
    }
     */
    //BLUE
    private Path BPrep_FarPark(){
        return line(BPrepPark, BParkFar).linear(BPrepPark,BParkFar);
    }
    private Path BPrep_ClosePark(){
        return line(BPrepPark, BParkClose).linear(BPrepPark, BParkClose);
    }
    private Path BClose_Garden(){
        return curve(BCloseStart,BCPtoGarden, BGarden).linear(BCloseStart,BGarden);
    }
    private Path BGarden_Close(){
        return line(BGarden, BCloseStart).linear(BGarden,BCloseStart);
    }
    private Path BClose_FlowerG(){
        return line(BCloseStart,BFlowerG).linear(BCloseStart,BFlowerG);
    }
    private Path BClose_Prep(){
        return line(BCloseStart, BPrepPark).linear(BCloseStart,BPrepPark);
    }
    private Path BClose_Far(){
        return line(BCloseStart, BFarStart).linear(BCloseStart,BFarStart);
    }
    private Path BFar_Close(){
        return line(BFarStart, BCloseStart).linear(BFarStart,BCloseStart);
    }
    private Path BFar_Prep(){
        return line(BFarStart,BPrepPark).linear(BFarStart,BPrepPark);
    }
    private Path BFlowerG_FlowerP() {
        return line(BFlowerG, BFlowerP).linear(BFlowerG, BFlowerP);
    }
    private Path BFlowerP_FlowerG(){
        return line(BFlowerP,BFlowerG).linear(BFlowerP,BFlowerG);
    }
    //RED
    private Path RPrep_FarPark(){
        return line(RPrepPark, RParkFar).linear(RPrepPark,RParkFar);
    }
    private Path RPrep_ClosePark(){
        return line(RPrepPark, RParkClose).linear(RPrepPark, RParkClose);
    }
    private Path RClose_Garden(){
        return curve(RCloseStart,RCPtoGarden, RGarden).linear(RCloseStart,RGarden);
    }
    private Path RGarden_Close(){
        return line(RGarden, RCloseStart).linear(RGarden,RCloseStart);
    }
    private Path RClose_FlowerG(){
        return line(RCloseStart,RFlowerG).linear(RCloseStart,RFlowerG);
    }
    private Path RClose_Prep(){
        return line(RCloseStart, RPrepPark).linear(RCloseStart,RPrepPark);
    }
    private Path RClose_Far(){
        return line(RCloseStart, RFarStart).linear(RCloseStart,RFarStart);
    }
    private Path RFar_Close(){
        return line(RFarStart, RCloseStart).linear(RFarStart,RCloseStart);
    }
    private Path RFar_Prep(){
        return line(RFarStart,RPrepPark).linear(RFarStart,RPrepPark);
    }
    private Path RFlowerG_FlowerP() {
        return line(RFlowerG, RFlowerP).linear(RFlowerG, RFlowerP);
    }
    private Path RFlowerP_FlowerG(){
        return line(RFlowerP,RFlowerG).linear(RFlowerP,RFlowerG);
    }

    private Command autoRoutine(){
        Command shootAll = Command.build()
                .setStart(() -> {
                    gateServo.setPosition(CLOSED_POSITION);
                    launchMotor.setVelocity(FLYWHEEL_VELOCITY);
                })
                .setExecute(() -> {
                    gateServo.setPosition(OPENED_POSITION);
                    transferMotor.setVelocity(TRANSFER_FINAl_VELOCITY);
                    timer.reset();
                })
                .setDone(() ->{
                    return timer.seconds() >= 3;
                })
                .setEnd(endCondition -> {
                    launchMotor.setVelocity(0);
                    transferMotor.setVelocity(0);
                    gateServo.setPosition(CLOSED_POSITION);
                });
        return sequential(
                shootAll,
                follow(follower, BFar_Prep()),
                follow(follower, BPrep_FarPark())
        );
    }



    private DcMotor leftFrontDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightBackDrive = null;
    final double STOP_SPEED = 0;
    double maxStep = 0.02;
    private DcMotorEx intakeMotor = null;
    private DcMotorEx transferMotor = null;
    //    private boolean intake = false;
    public final int INTAKE_VELOCITY = 2000;
    public final int BACKOUT_VELOCITY = -800;
    public final int TRANSFER_INIT_VELOCITY = 200;
    public final int TRANSFER_FINAl_VELOCITY = 2000;
    public final int FLYWHEEL_VELOCITY = 1100;
    public final int MIN_FLYWHEEL_VELOCITY = 1050;
    private DcMotorEx launchMotor = null;

    Servo gateServo = null;
    final double CLOSED_POSITION = 0.01;
    final double OPENED_POSITION = 0.28;
    @Override
    public void init(){
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(BFarStart);
        follower.update();

        leftFrontDrive = hardwareMap.get(DcMotor.class, "FrontLeft");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "RightFront");
        leftBackDrive = hardwareMap.get(DcMotor.class, "LeftBack");
        rightBackDrive = hardwareMap.get(DcMotor.class, "RightBack");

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
        gateServo = hardwareMap.get(Servo.class, "Gate");

        intakeMotor.setDirection(DcMotor.Direction.FORWARD);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        transferMotor.setDirection(DcMotor.Direction.REVERSE);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        launchMotor.setDirection(DcMotor.Direction.FORWARD);
        launchMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        launchMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        intakeMotor.setZeroPowerBehavior(BRAKE);

        gateServo.setPosition(CLOSED_POSITION);
        telemetry.addLine("F### it, we ball");
    }
    @Override
    public void start(){
        schedule(autoRoutine());
    }
    @Override
    public void loop(){
        follower.update();
        Scheduler.execute();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();
    }

}