package org.firstinspires.ftc.teamcode.robot.actions;

import com.acmerobotics.dashboard.config.Config;
import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;

@Config
public class PurgeAction extends SWEEPAction {
    /** Seconds the intake and transfer reverse when no optional length is set. Tune on the robot. */
    public static double PURGE_TIME = 2.0;

    BioBuzzRobot robot;
    private final ElapsedTime purgeTimer = new ElapsedTime();
    private double purgeTimeout = -1; // negative means use PURGE_TIME

    /**
     * Creates a purge action that triggers around a pos2D and can run for a set amount of time.
     * Used while running SWEEP Sequences
     *
     * @param pos2D trigger center pos2D
     * @param time action runtime in seconds
     * @param range trigger radius in inches
     * @param waitTime time to wait before executing the action
     */
    public PurgeAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
        this.robot = robot;
    }

    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public PurgeAction(BioBuzzRobot robot){
        super(robot);
        this.robot = robot;
    }

    /**
     * Overrides the default PURGE_TIME for this action.
     * @param seconds purge length in seconds
     * @return this action, for chaining
     */
    public PurgeAction withTimeout(double seconds){
        purgeTimeout = seconds;
        return this;
    }

    @Override
    public void execute() {
        purgeTimer.reset();
        robot.getBallControl().shootingControl.setShootingMode(ShootingControl.ShootingMode.INACTIVE);
        // TODO(#112): set flywheels to idle speed once ShootingControl has an idle method
        robot.getBallControl().intakeSystem.goBackward();
        robot.getBallControl().transferSystem.spinReverse();
    }
    @Override
    public void process(){
        robot.getBallControl().intakeSystem.goBackward();
        robot.getBallControl().transferSystem.spinReverse();
        // TODO(#105): stop early when the beam break reports empty for a short time and the minimum purge time has passed
    }
    @Override public boolean completion(){
        double duration = purgeTimeout >= 0 ? purgeTimeout : PURGE_TIME;
        return purgeTimer.seconds() >= duration;
    }
    @Override
    public boolean interrupt(){
        stopPurge();
        return true;
    }
    @Override public void end(){
        stopPurge();
        robot.getBallControl().setBallCount(0);
    }

    private void stopPurge(){
        robot.getBallControl().intakeSystem.stopIntake();
        robot.getBallControl().transferSystem.stop();
    }
}
