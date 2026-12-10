package org.firstinspires.ftc.teamcode.opmodes.utilities.visionTesting;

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
        VisionPortal visionPortal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), blueNectarProcessor);

        while (opModeInInit() || opModeIsActive()) {
            telemetry.addData("Number of blue nectar detected by intake camera",
                    blueNectarProcessor.getBlueNectarDetected());
            telemetry.update();
            sleep(20);
        }

        visionPortal.close();
    }
}