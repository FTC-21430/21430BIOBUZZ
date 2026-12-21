package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;

@TeleOp
@SuppressWarnings("unused")
public class DrivetrainTesting extends LinearOpMode {
    @Override
    public void runOpMode(){
        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, Robot.Alliance.RED);
        robot.initialize();
        robot.localization.overrideLocalization(0,0,0);
        robot.getDrivetrain().enableFieldCentricDriving(true);
        waitForStart();
        while(opModeIsActive()){
            if (gamepad1.shareWasPressed()) robot.localization.overrideLocalization(robot.localization.getLocalizationPacket().getX(), robot.localization.getLocalizationPacket().getY(),0);
            //noinspection SuspiciousNameCombination
            robot.getDrivetrain().updateMovementVector(-gamepad1.left_stick_y,gamepad1.left_stick_x,gamepad1.right_stick_x, robot.localization.getLocalizationPacket().getYaw());
            robot.teleopUpdate();
            telemetry.addData("Robot X", robot.localization.getLocalizationPacket().getX());
            telemetry.addData("Robot Y", robot.localization.getLocalizationPacket().getY());
            telemetry.addData("Robot Yaw", robot.localization.getLocalizationPacket().getYaw());
        }
    }
}
