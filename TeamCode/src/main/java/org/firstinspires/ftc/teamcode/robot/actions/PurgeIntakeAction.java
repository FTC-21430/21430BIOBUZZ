package org.firstinspires.ftc.teamcode.robot.actions;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;

public class PurgeIntakeAction extends SWEEPAction {
    BioBuzzRobot robot;
    private final ElapsedTime actionTimer = new ElapsedTime();
    private double actionTimeout = -1; // negative means no optional length

    /**
     * Creates a reverse-intake action that triggers around a pos2D and can run for a set amount of time.
     * Used while running SWEEP Sequences
     *
     * @param pos2D trigger center pos2D
     * @param time action runtime in seconds
     * @param range trigger radius in inches
     * @param waitTime time to wait before executing the action
     */
    public PurgeIntakeAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
        this.robot = robot;
    }

    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public PurgeIntakeAction(BioBuzzRobot robot){
        super(robot);
        this.robot = robot;
    }

    /**
     * Sets an optional length for this action. Without it the action runs until it is replaced.
     * @param seconds how long the action runs before it completes
     * @return this action, for chaining
     */
    public PurgeIntakeAction withTimeout(double seconds){
        actionTimeout = seconds;
        return this;
    }

    @Override
    public void execute() {
        actionTimer.reset();
        robot.getBallControl().intakeSystem.goBackward();
    }
    @Override
    public void process(){
        robot.getBallControl().intakeSystem.goBackward();
    }
    @Override public boolean completion(){
        return actionTimeout >= 0 && actionTimer.seconds() >= actionTimeout;
    }
    @Override
    public boolean interrupt(){
        robot.getBallControl().intakeSystem.stopIntake();
        return true;
    }
    @Override public void end(){
        robot.getBallControl().intakeSystem.stopIntake();
    }
}
