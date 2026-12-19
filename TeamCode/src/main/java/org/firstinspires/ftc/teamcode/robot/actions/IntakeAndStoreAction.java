package org.firstinspires.ftc.teamcode.robot.actions;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;

import org.firstinspires.ftc.teamcode.robot.BallControl;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;

public class IntakeAndStoreAction extends SWEEPAction {
    BioBuzzRobot robot;

    /**
     * Creates an intake-and-store action that triggers around a pos2D and can run for a set amount of time.
     * Used while running SWEEP Sequences
     *
     * @param pos2D trigger center pos2D
     * @param time action runtime in seconds
     * @param range trigger radius in inches
     * @param waitTime time to wait before executing the action
     */
    public IntakeAndStoreAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
        this.robot = robot;
    }

    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public IntakeAndStoreAction(BioBuzzRobot robot){
        super(robot);
        this.robot = robot;
    }

    @Override
    public void execute() {
        robot.getBallControl().transferSystem.spinForward();
        robot.getBallControl().intakeSystem.goForward();
    }
    @Override
    public void process(){
        boolean full = robot.getBallControl().getBallCount() >= BallControl.ELEMENT_LIMIT;
        if (full){
            robot.getBallControl().intakeSystem.stopIntake();
            robot.getBallControl().transferSystem.stop();
        } else {
            robot.getBallControl().intakeSystem.goForward();
            robot.getBallControl().transferSystem.spinForward();
        }
    }
    @Override public boolean completion(){
        return robot.getBallControl().getBallCount() >= BallControl.ELEMENT_LIMIT;
    }
    @Override
    public boolean interrupt(){
        stopStore();
        return true;
    }
    @Override public void end(){
        stopStore();
    }

    private void stopStore(){
        robot.getBallControl().intakeSystem.stopIntake();
        robot.getBallControl().transferSystem.stop();
    }
}
