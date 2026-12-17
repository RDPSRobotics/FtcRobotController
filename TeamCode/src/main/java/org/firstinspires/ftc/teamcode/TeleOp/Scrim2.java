package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Mechanism.MecanumDrive;

@TeleOp(name = "MAIN")
public class Scrim2 extends OpMode {

    //---------------Driving Variables-----------
    MecanumDrive drive = new MecanumDrive();
    public double forward,strafe,rotate;

    //------------------Shooter Variables----------------
    DcMotorEx flywheel;
    PIDFCoefficients fpidfCoefficients = new PIDFCoefficients(30,0,0,15);
    double highVelocity = 1275;
    double lowVelocity = 0;
    double velocityTolerance = 60;
    ShootingState state = ShootingState.START;

    ElapsedTime runtime = new ElapsedTime();

    //-------------------Intake Variables---------------------
    DcMotorEx intake;

    //------------------Flower Intake Variables---------------

    Servo flowerServo;

    boolean flowerStatus = false;


    @Override
    public void init() {

        //--------------------Drive Init--------------------------
        drive.init(hardwareMap);

        //--------------------Flywheel Init-----------------------
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, fpidfCoefficients);
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);

        //------------------Intake Init---------------------------
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        //-------------------Flower Init--------------------------
        flowerServo = hardwareMap.get(Servo.class, "flowerServo");

        telemetry.addLine("MOVE USING JOYSTICK");
        telemetry.addLine("SHOOT USING RT");
        telemetry.addLine("INTAKE USING RB");
        telemetry.addLine("FLOWER INTAKE USING A");

    }

    @Override
    public void loop() {

        setDrive();

        Shoot();

        setIntake();

        setFlowerIntake();

    }

    public void setDrive() {

        forward = gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        drive.drive(-forward,-strafe,rotate);
    }

    public void Shoot() {

        switch (state) {
            case START:
                if (gamepad1.rightTriggerWasPressed()){

                    state = ShootingState.SHOOT;
                }
                break;
            case SHOOT:

                flywheel.setVelocity(highVelocity);

                if (Math.abs(flywheel.getVelocity() - highVelocity) <= velocityTolerance) {

                    runtime.reset();
                    state = ShootingState.INTAKE;
                }

                break;

            case INTAKE:

                intake.setPower(0.65);

                if (Math.abs(flywheel.getVelocity() - highVelocity) >= 100) {

                    intake.setPower(0.0);

                    state = ShootingState.SHOOT;

                }
                else if (runtime.seconds() >= 1) {

                    runtime.reset();

                    state = ShootingState.END;

                }

                break;

            case END:
                flywheel.setVelocity(lowVelocity);

                intake.setPower(0);

                if (runtime.seconds() >= 1) {
                    state = ShootingState.START;
                }


                break;
        }


    }

    public void setIntake() {

        if (gamepad1.right_bumper && state != ShootingState.INTAKE) {

            intake.setPower(0.07);

        }
        else if (state != ShootingState.INTAKE) {

            intake.setPower(0);

        }

    }

    public void setFlowerIntake() {

        if (gamepad1.aWasPressed()) {

            flowerStatus = !flowerStatus;

        }

        if (!flowerStatus) {
            flowerServo.setPosition(1);
        }
        else {
            flowerServo.setPosition(0);
        }

    }

    public void autoAlignment(){

    }
}
