package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.broombots.sweep.Builder.SequenceBuilder;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.opmodes.autonomous.SWEEPRoute;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobotMovementParameters;

//@Disabled
@Autonomous
public class SWEEPTest extends SWEEPRoute {
    @Override
    public void defineRoute() {
        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, Robot.Alliance.RED);
        super.robot = robot; // override the SWEEP target robot
        sequence = new SequenceBuilder(new BioBuzzRobotMovementParameters())
                .start(0, 0, 0) // All paths must have a start point as the first
                .splineToAngle(20,0,0,1)
                .waitAt(1)
                .end(20, 0, 0) // robot will move to the end point with the specified coordinates and heading
                .build(); // finalizes the path and returns a Path object
        robot.localization.overrideLocalization(0,0,0);

    }
}
