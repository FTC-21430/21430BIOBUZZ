package org.firstinspires.ftc.teamcode.opmodes.autonomous.routes;

import com.broombots.sweep.Builder.SequenceBuilder;
import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.SWEEPRoute;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobotMovementParameters;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;
import org.firstinspires.ftc.teamcode.robot.actions.IntakeAndLaunchAction;
import org.firstinspires.ftc.teamcode.robot.actions.LaunchAction;

@Autonomous
public class RedPositive1TipAndCollect extends SWEEPRoute {
    @Override
    public void defineRoute() {
        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, Robot.Alliance.RED,false);

        Pos2D start = new Pos2D(62.259,-24.5317,-90);

        super.robot = robot; // override the SWEEP target robot
        robot.localization.overrideLocalization(start.x,start.y,start.angle);
        robot.getBallControl().shootingControl.selectShootingMode(ShootingControl.ShootingMode.ACTIVE_ALL);
        sequence = new SequenceBuilder(new BioBuzzRobotMovementParameters())
                .start(start.x, start.y, start.angle) // All paths must have a start point as the first
                .splineToAngle(start.x-5, start.y,start.angle,0.5)
                .waitAt(0.5)
                .addAction(new LaunchAction(robot))
                .waitAt(2)
                .addAction(new IntakeAndLaunchAction(robot))
                .splineToAngle(61.3,-34,-90,1)
                .splineToAngle(61.3,-59,-90,0.6)
                .waitAt(1.4)
                .splineToAngle(50,-40,-90,1)
                .end(-50,-52,0)

                .build(); // finalizes the path and returns a Sequence object


    }
}
