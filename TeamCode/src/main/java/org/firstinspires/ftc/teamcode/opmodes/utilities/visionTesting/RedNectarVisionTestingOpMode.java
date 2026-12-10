package org.firstinspires.ftc.teamcode.opmodes.utilities.visionTesting;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.resources.vision.processor.RedNectarProcessor;
import org.firstinspires.ftc.vision.VisionPortal;

@TeleOp(name = "Testing OpMode")
public class RedNectarVisionTestingOpMode extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        RedNectarProcessor redNectarProcessor = new RedNectarProcessor();
        VisionPortal visionPortal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), redNectarProcessor);

        while (opModeInInit() || opModeIsActive()) {
            telemetry.addData("Number of red nectar detected by intake camera",
                    redNectarProcessor.getRedNectarDetectedDetected());
            telemetry.update();
            sleep(20);
        }

        visionPortal.close();
    }
}