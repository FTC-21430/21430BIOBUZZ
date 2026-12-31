package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.acmerobotics.dashboard.config.Config;
import com.broombots.sweep.Classes.Localization;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.GobildaPinpointModuleFirmware;

/**
 * Finds the Pinpoint X / Y pod offsets.
 *
 * The Pinpoint is created with zero offsets and the robot is turned in place by a known angle using the
 * Drivetrain's PID angle controller. A pod that is not on the robot's center of rotation rides an arc of
 * radius equal to its offset, so its raw encoder reading changes by (offset * turn angle in radians).
 * Dividing the raw pod travel by the turn angle gives the offset directly. This uses the raw encoder
 * ticks instead of the integrated X / Y pose, so it does not depend on how the Pinpoint integrates its
 * position.
 *
 * Usage: place the robot on open floor, press Play, then press Cross to run a trial. Repeat for a better
 * average (Circle clears the average). Enter the averaged values as the offsets in the robot classes.
 *
 * Offsets follow the Pinpoint convention (inches): X offset = how far LEFT of center the forward pod is,
 * Y offset = how far FORWARD of center the strafe pod is.
 *
 * Counter-clockwise turns are positive.
 */
@Config
@Utility
public class PinpointOffsetTuner extends LinearOpMode {
    public static double TURN_ANGLE_DEGREES = 180;
    public static double P = -0.02, I = 0.002, D = 0;
    public static double ANGLE_TOLERANCE_DEGREES = 1;
    public static double SETTLE_TIME_SECONDS = 0.5;
    public static double TRIAL_TIMEOUT_SECONDS = 8;
    // goBILDA 4 bar odometry pod resolution
    private static final double TICKS_PER_MM = 19.89436789;
    private static final double MM_PER_INCH = 25.4;

    @Override
    public void runOpMode() {
        Drivetrain drivetrain = new Drivetrain(hardwareMap, telemetry, Robot.Alliance.RED, false);
        Localization localization = new GobildaPinpointModuleFirmware(hardwareMap, telemetry, 0, 0, true);
        // Same device instance the localization class updates every loop, used here for raw pod ticks
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        int startTicksX = 0, startTicksY = 0;
        int deltaTicksX = 0, deltaTicksY = 0;
        drivetrain.initRotationControl(P, I, D, 0);
        drivetrain.setTargetAngle(0);

        ElapsedTime settleTimer = new ElapsedTime();
        ElapsedTime trialTimer = new ElapsedTime();
        boolean trialRunning = false;
        int trials = 0;
        double sumXOffset = 0, sumYOffset = 0;
        double lastXOffset = 0, lastYOffset = 0;
        double lastMeasuredX = 0, lastMeasuredY = 0, lastMeasuredAngle = 0;
        String status = "Idle - press Cross to run a trial";

        waitForStart();
        while (opModeIsActive()) {
            localization.update();
            double yaw = localization.getLocalizationPacket().getYaw(); // degrees

            if (!trialRunning && gamepad1.crossWasPressed()) {
                localization.overrideLocalization(0, 0, 0);
                localization.update();
                startTicksX = pinpoint.getEncoderX();
                startTicksY = pinpoint.getEncoderY();
                // Fresh controller so the integral, last error and timing from the idle time / last trial don't carry over
                drivetrain.initRotationControl(P, I, D, 0);
                drivetrain.setTargetAngle(TURN_ANGLE_DEGREES);
                settleTimer.reset();
                trialTimer.reset();
                trialRunning = true;
                status = "Turning...";
            }
            if (gamepad1.circleWasPressed()) {
                trials = 0;
                sumXOffset = 0;
                sumYOffset = 0;
            }

            if (trialRunning) {
                drivetrain.updatePIDConstants(P, I, D);
                drivetrain.updateMovementVector(0, 0, 0.0, yaw);

                if (Math.abs(yaw - TURN_ANGLE_DEGREES) > ANGLE_TOLERANCE_DEGREES) {
                    settleTimer.reset();
                }
                boolean settled = settleTimer.seconds() >= SETTLE_TIME_SECONDS;
                boolean timedOut = trialTimer.seconds() >= TRIAL_TIMEOUT_SECONDS;

                if (settled || timedOut) {
                    trialRunning = false;
                    drivetrain.updateMovementVector(0, 0, 0);
                    if (settled) {
                        lastMeasuredX = localization.getLocalizationPacket().getX();
                        lastMeasuredY = localization.getLocalizationPacket().getY();
                        lastMeasuredAngle = yaw;
                        deltaTicksX = pinpoint.getEncoderX() - startTicksX;
                        deltaTicksY = pinpoint.getEncoderY() - startTicksY;
                        double[] offsets = calculateOffsets(deltaTicksX, deltaTicksY, Math.toRadians(lastMeasuredAngle));
                        if (offsets != null) {
                            lastXOffset = offsets[0];
                            lastYOffset = offsets[1];
                            sumXOffset += lastXOffset;
                            sumYOffset += lastYOffset;
                            trials++;
                            status = "Trial complete - press Cross to run another";
                        } else {
                            status = "Turned angle too small, trial discarded";
                        }
                    } else {
                        status = "Trial timed out - check PID gains / turn direction";
                    }
                }
            } else {
                drivetrain.updateMovementVector(0, 0, 0);
            }
            drivetrain.update();

            telemetry.addData("Status", status);
            telemetry.addData("Current yaw (deg)", yaw);
            telemetry.addData("Target angle (deg)", TURN_ANGLE_DEGREES);
            telemetry.addLine("--- Last trial ---");
            telemetry.addData("Measured X (in)", lastMeasuredX);
            telemetry.addData("Measured Y (in)", lastMeasuredY);
            telemetry.addData("Measured angle (deg)", lastMeasuredAngle);
            telemetry.addData("X pod ticks moved", deltaTicksX);
            telemetry.addData("Y pod ticks moved", deltaTicksY);
            telemetry.addData("X pod offset (in)", lastXOffset);
            telemetry.addData("Y pod offset (in)", lastYOffset);
            telemetry.addLine("--- Average ---");
            telemetry.addData("Trials", trials);
            telemetry.addData("Average X pod offset (in)", trials > 0 ? sumXOffset / trials : 0);
            telemetry.addData("Average Y pod offset (in)", trials > 0 ? sumYOffset / trials : 0);
            telemetry.addLine("Cross: run trial   Circle: clear average");
            telemetry.update();
        }
        drivetrain.setDisabled(true);
    }

    /**
     * Converts the raw pod travel during an in-place turn into pod offsets.
     *
     * Turning counter-clockwise by theta moves the X (forward) pod, sitting xOffset to the left of center,
     * backwards by xOffset * theta, and the Y (strafe) pod, sitting yOffset ahead of center, left by
     * yOffset * theta.
     *
     * @param ticksX change in the raw X pod encoder during the turn
     * @param ticksY change in the raw Y pod encoder during the turn
     * @param theta turn angle in radians, positive counter-clockwise
     * @return {xOffset, yOffset} in inches, or null if the robot barely turned
     */
    private static double[] calculateOffsets(int ticksX, int ticksY, double theta) {
        if (Math.abs(theta) < Math.toRadians(5)) return null;
        double xTravelInches = ticksX / TICKS_PER_MM / MM_PER_INCH;
        double yTravelInches = ticksY / TICKS_PER_MM / MM_PER_INCH;
        return new double[]{-xTravelInches / theta, yTravelInches / theta};
    }
}
