package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.acmerobotics.dashboard.config.Config;
import com.broombots.sweep.Classes.Localization;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.GobildaPinpointModuleFirmware;

@Utility
@Config
public class DrivetrainTesting extends LinearOpMode {
    public static double X_ODOMETRY_POD_OFFSET = 2.65598;
    public static double Y_ODOMETRY_POD_OFFSET = -4.68189;;
    @Override
    public void runOpMode(){
        Drivetrain drivetrain = new Drivetrain(hardwareMap, telemetry, Robot.Alliance.RED, true);
        Localization localization = new GobildaPinpointModuleFirmware(hardwareMap,telemetry,X_ODOMETRY_POD_OFFSET,Y_ODOMETRY_POD_OFFSET,true);
        waitForStart();
        while(opModeIsActive()){
            localization.update();
            if (gamepad1.squareWasPressed()){
                localization.overrideLocalization(0,0,0);
            }
            drivetrain.updateMovementVector(gamepad1.left_stick_x, -gamepad1.left_stick_y, gamepad1.right_stick_x);
            telemetry.addData("Robot X", localization.getLocalizationPacket().getX());
            telemetry.addData("Robot Y", localization.getLocalizationPacket().getY());
            telemetry.addData("Robot Yaw", localization.getLocalizationPacket().getYaw());
            drivetrain.update();
            telemetry.update();
        }
    }
}
