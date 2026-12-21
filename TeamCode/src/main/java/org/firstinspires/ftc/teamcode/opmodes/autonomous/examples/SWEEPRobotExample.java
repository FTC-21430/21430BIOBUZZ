package org.firstinspires.ftc.teamcode.opmodes.autonomous.examples;

import com.broombots.sweep.Builder.SequenceBuilder;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.SWEEPRoute;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobotMovementParameters;

//@Disabled
@Autonomous (group = "example")
@SuppressWarnings("unused")
public class SWEEPRobotExample extends SWEEPRoute {
    @Override
    public void defineRoute() {
        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, Robot.Alliance.RED);
        super.robot = robot; // override the SWEEP target robot
        robot.getDrivetrain().enableFieldCentricDriving(false);
        sequence = new SequenceBuilder(new BioBuzzRobotMovementParameters())
                .start(48, 0, 0) // All paths must have a start point as the first
                .splineToAngle(48,0,180,0.8)
                .splineToAngle(0,0,180,1)
                .splineToAngle(-48, 0,180, 1) // robot will move in a spline path toward end point from wherever the last point was (start), robot heading will follow the curve of the path
                .waitAt(2) // robot will wait at the current point for the specified duration (in seconds)
                .splineToAngle(-48,0,108,0.5)
                .end(-48, 0, 0) // robot will move to the end point with the specified coordinates and heading
                .build(); // finalizes the path and returns a Path object

    }
}
