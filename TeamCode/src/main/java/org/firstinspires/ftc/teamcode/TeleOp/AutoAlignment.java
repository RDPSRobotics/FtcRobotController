package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import java.util.ArrayList;
import java.util.List;

import org.firstinspires.ftc.teamcode.Mechanism.MecanumDrive;
import org.firstinspires.ftc.teamcode.Mechanism.Webcam;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

@TeleOp
public class AutoAlignment extends OpMode {

    Webcam webcam = new Webcam();

    MecanumDrive drive = new MecanumDrive();

    double forward,strafe,rotate;

    double kP = 0.002;
    double error = 0;
    double lastError = 0;
    double goalX = 0;
    double angleTolerance = 0.4;
    double kD = 0.0001;
    double curTime = 0;
    double lastTime = 0;

    //------------------CONTROLLER BASED PD TUNING-------------------------

    double[] stepSizes = {0.1, 0.01, 0.001, 0.0001};

    int stepIndex = 1;

    final String alliance = "R";

    double TIP_THRESHOLD_DEG = 15;

    @Override
    public void init() {

        webcam.init(hardwareMap, telemetry);

        //drive.init(hardwareMap);

    }

    @Override
    public void loop() {

        DetectingAprilTag();

        //Driving();
    }

    public void start() {
        resetRuntime();
        curTime = getRuntime();
    }

    public void DetectingAprilTag() {

        webcam.update();

        AprilTagClusterDetection clusterDetection = webcam.getAprilTagCluster();


        //Auto Align Rotation Logic

        if (gamepad1.left_trigger > 0.3) {
            if (clusterDetection.metadata.name == alliance && Math.abs(clusterDetection.ftcPose.pitch) < TIP_THRESHOLD_DEG) {
                error = goalX - clusterDetection.ftcPose.bearing;

                if (Math.abs(error) < angleTolerance) {
                    rotate = 0;
                }
                else {
                    double pTerm = -error * kP;

                    curTime = getRuntime();
                    double dT = curTime - lastTime;
                    double dTerm = ((-error - lastError)/dT) * kD;

                    rotate = Range.clip(pTerm + dTerm, -0.4, 0.4);

                    lastError = error;
                    lastTime = curTime;

                }
            }
            else {
                telemetry.addData("Alliance Color: ",clusterDetection.metadata.name);
                telemetry.addData("April Tag Degree:" , clusterDetection.ftcPose.pitch);

                lastTime = getRuntime();
                lastError = 0;
            }
        }
        else {
            lastTime = getRuntime();
            lastError = 0;
        }

        //Increasing Step Sizes
        if (gamepad1.bWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
        }

        if (gamepad1.dpadLeftWasPressed()) {
            kP -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadRightWasPressed())  {
            kP += stepSizes[stepIndex];
        }

        if (gamepad1.dpadUpWasPressed()) {
            kD -=  stepSizes[stepIndex];
        }
        if (gamepad1.dpadDownWasPressed()) {
            kD += stepSizes[stepIndex];
        }

        //Telemetry
        if (clusterDetection != null) {
            if (gamepad1.left_trigger > 0.3) {
                telemetry.addLine("AUTO ALIGN");
            }
            webcam.displayDetectionTelemetry();
            telemetry.addData("Error", error);

        } else {
            telemetry.addLine("MANUAL DRIVE");
        }

        telemetry.addLine("-----------------------------");
        telemetry.addData("Tuning P", "%.4f (D Pad L/R)", kP );
        telemetry.addData("Tuning D", "%.4f(D Pad U/P)", kD);
        telemetry.addData("Step Sizes", "%.4f (B Button)", stepSizes[stepIndex]);
    }

    public void Driving() {

        forward = gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;

        drive.drive(forward,-strafe,rotate);
    }

}
