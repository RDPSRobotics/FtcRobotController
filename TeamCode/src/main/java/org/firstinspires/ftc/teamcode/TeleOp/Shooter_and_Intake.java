package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

enum ShootingState {START,SHOOT,INTAKE,END}
@TeleOp
public class Shooter_and_Intake extends OpMode {


    DcMotorEx flywheel;
    double highVelocity = 1375;
    double lowVelocity = 0;
    ShootingState state = ShootingState.START;

    DcMotorEx intake;

    @Override
    public void init() {

        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);

        intake = hardwareMap.get(DcMotorEx.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public void loop() {
        switch (state) {
            case START:
                if (gamepad1.rightTriggerWasPressed()){

                   intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                   intake.setTargetPosition(28);
                   intake.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                   intake.setPower(0.2);

                   state = ShootingState.SHOOT;
                }
                break;
            case SHOOT:

                intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

                flywheel.setVelocity(highVelocity);

                if (flywheel.getVelocity() >= (highVelocity * 2) - 20) {
                    resetRuntime();
                    state = ShootingState.SHOOT;
                }

                break;
            case INTAKE:
                intake.setPower(0.5);

                if (getRuntime() > 1) {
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
}
