package org.firstinspires.ftc.teamcode.opmodes.utilities;

import android.annotation.SuppressLint;
import android.util.Size;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;
import java.util.List;

@TeleOp(name = "AprilTagTesting")
@SuppressWarnings("unused")
public class AprilTagsTesting extends LinearOpMode {
        /**
         * The variable to store our instance of the AprilTag processor.
         */
        private AprilTagProcessor aprilTag;
        /**
         * The variable to store our instance of the vision portal.
         */
        private VisionPortal visionPortal;

        @Override
        public void runOpMode() {
            BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, Robot.Alliance.RED);
            initAprilTag();

            // Wait for the DS start button to be touched.
            telemetry.addData("DS preview on/off", "3 dots, Camera Stream");
            telemetry.addData(">", "Touch START to start OpMode");
            telemetry.update();
            waitForStart();

            while (opModeIsActive()) {

                telemetryAprilTag();
                telemetry.update();

                // Save CPU resources; can resume streaming when needed.
                if (gamepad1.dpad_down) {
                    visionPortal.stopStreaming();
                } else if (gamepad1.dpad_up) {
                    visionPortal.resumeStreaming();
                }
                List<AprilTagDetection> currentDetections = aprilTag.getDetections();
                for (AprilTagDetection detection : currentDetections) {
                    robot.getBallControl().setTargetAimPoint(new Pos2D(detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.yaw));
                }
                // Share the CPU.
                sleep(20);
            }

            // Save more CPU resources when camera is no longer needed.
            visionPortal.close();

        }

        /**
         * Initialize the AprilTag processor.
         */
        private void initAprilTag() {

            aprilTag = new AprilTagProcessor.Builder()

                    .setDrawAxes(true) // Changed in V12.0
                    .setDrawTagOutline(true)
                    .setTagFamily(AprilTagProcessor.TagFamily.TAG_36h11)
                    .setTagLibrary(AprilTagGameDatabase.getCenterStageTagLibrary())
                    .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                    .setDrawCubeProjection(false)

                    .setLensIntrinsics(578.272, 578.272, 402.145, 221.506)
                    .build();

            // Decimation = 1 - Detect 2" Tag from 10 feet away at 10 Frames per second
            // Decimation = 2 - Detect 2" Tag from 6  feet away at 22 Frames per second
            // Decimation = 3 - Detect 2" Tag from 4  feet away at 30 Frames Per Second (default)
            // Decimation = 3 - Detect 5" Tag from 10 feet away at 30 Frames Per Second (default)
            //Example: aprilTag.setDecimation(3);

            VisionPortal.Builder builder = new VisionPortal.Builder();
            builder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));

            // Choose res
            builder.setCameraResolution(new Size(640, 480));

            // Enable the RC preview (LiveView).  Set "false" to omit camera monitoring.
            builder.enableLiveView(true);

            // Set the stream format; MJPEG uses less bandwidth than default YUY2.
            builder.setStreamFormat(VisionPortal.StreamFormat.YUY2);

            // Choose if LiveView stops when no processors are enabled.
            // If set "true", monitor shows solid orange screen if no processors enabled.
            // If set "false", monitor shows camera view without annotations.
            builder.setAutoStopLiveView(false);

            // Set and enable the processor.
            builder.addProcessor(aprilTag);

            // Build the Vision Portal, using the above settings.
            visionPortal = builder.build();

            // Disable or re-enable the aprilTag processor at any time.
            visionPortal.setProcessorEnabled(aprilTag, true);

        }


        /**
         * Add telemetry about AprilTag detections.
         */
        @SuppressLint("DefaultLocale")
        private void telemetryAprilTag() {

            List<AprilTagDetection> currentDetections = aprilTag.getDetections();
            telemetry.addData("# AprilTags Detected", currentDetections.size());

            telemetry.addLine("\nkey:\nXYZ = X (Right), Y (Forward), Z (Up) dist.");
            telemetry.addLine("PRY = Pitch, Roll & Yaw (XYZ Rotation)");
            telemetry.addLine("RBE = Range, Bearing & Elevation");

            // Step through the list of detections and display info for each one.
            for (AprilTagDetection detection : currentDetections) {

                telemetry.addLine(String.format("XYZ %6.1f %6.1f %6.1f  (inch)", detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z));
                telemetry.addLine(String.format("PRY %6.1f %6.1f %6.1f  (deg)", detection.ftcPose.pitch, detection.ftcPose.roll, detection.ftcPose.yaw));
                telemetry.addLine(String.format("RBE %6.1f %6.1f %6.1f  (inch, deg, deg)", detection.ftcPose.range, detection.ftcPose.bearing, detection.ftcPose.elevation));

                if (detection instanceof AprilTagSingleDetection) {
                    AprilTagSingleDetection singleDet = (AprilTagSingleDetection) detection;

                    if (singleDet.metadata != null) {
                        telemetry.addLine(String.format("\n==== (ID %d) %s", singleDet.id, singleDet.metadata.name));
                    } else {
                        telemetry.addLine(String.format("\n==== (ID %d) Unknown", singleDet.id));
                        telemetry.addLine(String.format("Center %6.0f %6.0f   (pixels)", singleDet.center.x, singleDet.center.y));
                    }
                } else {
                    AprilTagClusterDetection clusterDet = (AprilTagClusterDetection) detection;
                    telemetry.addLine(String.format("\n==== Tag Cluster (%s)", clusterDet.metadata.name));
                    telemetry.addLine(String.format("Percent tags found: %d", clusterDet.percentClusterFound));
                }
            }
        }
}
