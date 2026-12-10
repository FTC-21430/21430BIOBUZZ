package org.firstinspires.ftc.teamcode.opmodes.utilities.visionTesting;

import android.util.Size;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.resources.vision.processor.BlueNectarProcessor;
import org.firstinspires.ftc.vision.VisionPortal;

@TeleOp(name = "Testing OpMode")
public class BlueNectarVisionTestingOpMode extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        BlueNectarProcessor blueNectarProcessor = new BlueNectarProcessor();
        VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Intake Camera"))
                .setCameraResolution(new Size(320, 240))
                .addProcessor(blueNectarProcessor)
                .build();

        while (opModeInInit() || opModeIsActive()) {
            telemetry.addData("Number of blue nectar detected by intake camera",
                    blueNectarProcessor.getBlueNectarDetected());
            telemetry.update();
            sleep(20);
        }

        visionPortal.close();
    }
}