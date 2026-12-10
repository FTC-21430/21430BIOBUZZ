package org.firstinspires.ftc.teamcode.opmodes.utilities.visionTesting;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.resources.vision.processor.PollenProcessor;
import org.firstinspires.ftc.vision.VisionPortal;

@TeleOp(name = "Testing OpMode")
public class PollenVisionTestingOpMode extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        PollenProcessor pollenProcessor = new PollenProcessor();
        VisionPortal visionPortal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), pollenProcessor);

        while (opModeInInit() || opModeIsActive()) {
            telemetry.addData("Number of pollen detected by intake camera",
                    pollenProcessor.getPollenDetected());
            telemetry.update();
            sleep(20);
        }

        visionPortal.close();
    }
}