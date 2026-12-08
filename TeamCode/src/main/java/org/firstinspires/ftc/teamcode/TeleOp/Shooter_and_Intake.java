package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

enum ShootingState {START,SHOOT,INTAKE,END}
@TeleOp
public class Shooter_and_Intake extends OpMode {

    DcMotorEx flywheel;
    PIDFCoefficients fpidfCoefficients = new PIDFCoefficients(30,0,0,15);
    double highVelocity = 1275;
    double lowVelocity = 0;
    double velocityTolerance = 20;

    ShootingState state = ShootingState.START;
    DcMotorEx intake;

    ElapsedTime runtime = new ElapsedTime();

    static final double TICKS_PER_REV = 28;

    @Override
    public void init() {

        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, fpidfCoefficients);
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);

        intake = hardwareMap.get(DcMotorEx.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void loop() {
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

        double ticksPerSecond = flywheel.getVelocity();
        double rpm = (ticksPerSecond / TICKS_PER_REV) * 60.0;

        telemetry.addData("Ticks/Sec", ticksPerSecond);
        telemetry.addData("Current RPM", rpm);
        telemetry.addData("Shooting State", state);
        telemetry.update();
    }
}
