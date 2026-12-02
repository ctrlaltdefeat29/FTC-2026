package StarterBot.BOB;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
@TeleOp(name = "BOB_TeleOP", group = "StarterBot")
public class BOB_TeleOp extends OpMode {
    private DcMotor leftDrive = null;
    private DcMotor rightDrive = null;
    private DcMotor intake = null;

    double leftPower;
    double rightPower;
    double intakePower;
    boolean intaking;
    boolean backing;
    public void init(){
        leftDrive = hardwareMap.get(DcMotor.class, "leftdrive");
        rightDrive = hardwareMap.get(DcMotor.class, "rightdrive");
        intake = hardwareMap.get(DcMotor.class, "intake");

        leftDrive.setDirection(DcMotor.Direction.FORWARD);
        rightDrive.setDirection(DcMotor.Direction.REVERSE);
        intake.setDirection(DcMotorSimple.Direction.FORWARD);

        leftDrive.setZeroPowerBehavior(BRAKE);
        rightDrive.setZeroPowerBehavior(BRAKE);
        intake.setZeroPowerBehavior(BRAKE);
        intaking = false;
        backing = false;
        telemetry.addLine("BOB HAS AWOKEN");
    }
    public void loop(){
        arcadeDrive(-gamepad1.left_stick_y, gamepad1.right_stick_x);

        if(gamepad1.y){
            intake.setPower(1);
            intaking = true;
        }
        else if (gamepad1.x){
            intake.setPower(0);
            intaking = false;
        }

        if(gamepad1.b){
            backing = !backing;
            if(backing) {
                intake.setPower(-1);
            }
            else {
                intake.setPower(0);
            }
        }
    }
    void arcadeDrive(double forward, double rotate) {
        leftPower = forward + rotate;
        rightPower = forward - rotate;

        leftDrive.setPower(leftPower);
        rightDrive.setPower(rightPower);
    }
}
