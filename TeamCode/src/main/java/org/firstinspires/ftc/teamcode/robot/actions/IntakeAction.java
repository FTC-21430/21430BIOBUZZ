package org.firstinspires.ftc.teamcode.robot.actions;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;

import org.firstinspires.ftc.teamcode.robot.BallControl;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;

public class IntakeAction extends SWEEPAction {
    BioBuzzRobot robot;

    /**
     * Creates an intake action that triggers around a pos2D and can run for a set amount of time.
     * Used while running SWEEP Sequences
     *
     * @param pos2D trigger center pos2D
     * @param time action runtime in seconds
     * @param range trigger radius in inches
     * @param waitTime time to wait before executing the action
     */
    public IntakeAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
        this.robot = robot;
    }

    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public IntakeAction(BioBuzzRobot robot){
        super(robot);
        this.robot = robot;
    }

    @Override
    public void execute() {
        robot.getBallControl().shootingControl.setShootingMode(ShootingControl.ShootingMode.INACTIVE);
        robot.getBallControl().intakeSystem.goForward();
        robot.getBallControl().transferSystem.spinForward();
    }
    @Override
    public void process(){
        robot.getBallControl().shootingControl.setAimPosition(robot.getAimTarget());
    }
    @Override
    public boolean completion(){
        return robot.getBallControl().getBallCount() == BallControl.ELEMENT_LIMIT;
    }
    @Override
    public boolean interrupt(){
        robot.getBallControl().intakeSystem.stopIntake();
        return true;
    }
    @Override public void end(){
        robot.getBallControl().intakeSystem.stopIntake();
        robot.getBallControl().transferSystem.stop();
    }
}
