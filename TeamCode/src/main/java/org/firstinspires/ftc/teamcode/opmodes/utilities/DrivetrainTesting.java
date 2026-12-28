package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;

@TeleOp
public class DrivetrainTesting extends LinearOpMode {
    @Override
    public void runOpMode(){
        Drivetrain drivetrain = new Drivetrain(hardwareMap, telemetry, true);
//        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, Robot.Alliance.RED);
//        robot.initialize();
//        robot.localization.overrideLocalization(0,0,0);
//        robot.getDrivetrain().enableFieldCentricDriving(true);
        waitForStart();
        while(opModeIsActive()){

            drivetrain.updateMovementVector(gamepad1.left_stick_x, -gamepad1.left_stick_y, gamepad1.right_stick_x);
//            telemetry.addData("Robot X", robot.localization.getLocalizationPacket().getX());
//            telemetry.addData("Robot Y", robot.localization.getLocalizationPacket().getY());
//            telemetry.addData("Robot Yaw", robot.localization.getLocalizationPacket().getYaw());
            drivetrain.update();
            telemetry.update();
        }
    }
}
