package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.broombots.sweep.Builder.SequenceBuilder;
import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import org.firstinspires.ftc.teamcode.opmodes.autonomous.SWEEPRoute;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobotMovementParameters;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;
import org.firstinspires.ftc.teamcode.robot.actions.IntakeAction;
import org.firstinspires.ftc.teamcode.robot.actions.IntakeAndLaunchAction;
import org.firstinspires.ftc.teamcode.robot.actions.LaunchAction;

@Autonomous
public class SWEEPTest extends SWEEPRoute {
    @Override
    public void defineRoute() {
        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, Robot.Alliance.RED,false);

        Pos2D start = new Pos2D(0,0,0);

        super.robot = robot; // override the SWEEP target robot
        robot.localization.overrideLocalization(start.x,start.y,start.angle);
        robot.getBallControl().shootingControl.selectShootingMode(ShootingControl.ShootingMode.ACTIVE_ALL);
        sequence = new SequenceBuilder(new BioBuzzRobotMovementParameters())
                .start(start.x, start.y, start.angle) // All paths must have a start point as the first
                .splineToAngle(48,0,0,1)
                .splineToAngle(48,48,0,1)
                .splineToAngle(48,0,0,1)
                .splineToAngle(-48,0,0,1)
                .splineToAngle(48,0,0,1)
                .splineToAngle(48,48,-0,1)
                .splineToAngle(48,0,0,1)
                .splineToAngle(-48,0,0,1)
                .splineToAngle(48,0,0,1)
                .splineToAngle(48,48,0,1)
                .splineToAngle(48,0,0,1)
                .splineToAngle(-48,0,0,1)
                .splineToAngle(0,0,0,1)
                .waitAt(2)
                .end(0,0,0)
                .build(); // finalizes the path and returns a Sequence object


    }
}
