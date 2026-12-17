package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;

public abstract class GeneralCompetitionTeleop extends LinearOpMode {

    final Robot.Alliance alliance;

    public GeneralCompetitionTeleop(Robot.Alliance alliance){
        this.alliance = alliance;
    }

    @Override
    public void runOpMode(){
        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, alliance);
        robot.initialize();
        waitForStart();
        while (opModeIsActive()){

            // action triggers and stuff

            robot.teleopUpdate();
        }

    }
}
