package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.resources.vision.processor.TestingProcessor;
import org.firstinspires.ftc.vision.VisionPortal;

@TeleOp(name = "Testing OpMode")
public class VisionTestingOpMode extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {
        TestingProcessor testingProcessor = new TestingProcessor();
        VisionPortal visionPortal = VisionPortal.easyCreateWithDefaults(
                hardwareMap.get(WebcamName.class, "Webcam 1"), testingProcessor);

        while (opModeInInit() || opModeIsActive()) {
            telemetry.addData("Number of pollen detected by intake",
                    testingProcessor.getPollenDetected());
            telemetry.update();
            sleep(20);
        }

        visionPortal.close();
    }
}