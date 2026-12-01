package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.Mechanism.MecanumDrive;

@TeleOp
public class Scrim2 extends OpMode {

    //---------------Driving Variables-----------
    MecanumDrive drive = new MecanumDrive();
    public double forward,strafe,rotate;

    //------------------Shooter Variables----------------
    DcMotorEx flywheel;
    PIDFCoefficients fpidfCoefficients = new PIDFCoefficients(0,0,0,14.8);
    double highVelocity = 1275;
    double lowVelocity = 0;
    double velocityTolerance = 20;
    ShootingState state = ShootingState.START;

    //-------------------Intake Variables---------------------
    DcMotorEx intake;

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

    }

    @Override
    public void loop() {

        setDrive();

        Shoot();

        setIntake();

    }

    public void setDrive() {

        forward = gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        drive.drive(forward,-strafe,rotate);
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

                double error = Math.abs(flywheel.getVelocity() - highVelocity);

                if (error <= velocityTolerance) {

                    resetRuntime();
                    state = ShootingState.INTAKE;
                }
                break;

            case INTAKE:
                intake.setPower(0.5);

                if (getRuntime() > 2) {
                    resetRuntime();

                    state = ShootingState.END;
                }
                break;

            case END:
                flywheel.setVelocity(lowVelocity);

                intake.setPower(0);

                //Turn off auto alignment

                if (getRuntime() > 1) {

                    state = ShootingState.START;
                    telemetry.addLine("Start");
                }
                break;
        }


    }

    public void setIntake() {

        if (gamepad1.right_bumper && state != ShootingState.INTAKE) {

            intake.setPower(0.5);

        }
        else if (state != ShootingState.INTAKE) {

            intake.setPower(0);

        }

    }

    public void autoAlignment(){

    }
}
