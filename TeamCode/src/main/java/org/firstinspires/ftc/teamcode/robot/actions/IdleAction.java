package org.firstinspires.ftc.teamcode.robot.actions;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;

public class IdleAction extends SWEEPAction {
    BioBuzzRobot robot;

    /**
     * Creates an idle action that triggers around a pos2D and can run for a set amount of time.
     * Used while running SWEEP Sequences
     *
     * @param pos2D trigger center pos2D
     * @param time action runtime in seconds
     * @param range trigger radius in inches
     * @param waitTime time to wait before executing the action
     */
    public IdleAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
        this.robot = robot;
    }

    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public IdleAction(BioBuzzRobot robot){
        super(robot);
        this.robot = robot;
    }

    @Override
    public void execute() {
        robot.getBallControl().shootingControl.setShootingMode(ShootingControl.ShootingMode.INACTIVE);
        robot.getBallControl().intakeSystem.stopIntake();
        robot.getBallControl().transferSystem.stop();
        // TODO(#112): drop both flywheels to idle speed once ShootingControl has an idle method
    }
    @Override
    public void process(){
        robot.getBallControl().shootingControl.setAimPosition(robot.getAimTarget());
    }
    @Override public boolean completion(){
        return false; // holds in teleop until another action replaces it
    }
    @Override
    public boolean interrupt(){
        return true; // idle is always safe to leave
    }
    @Override public void end(){
    }
}
