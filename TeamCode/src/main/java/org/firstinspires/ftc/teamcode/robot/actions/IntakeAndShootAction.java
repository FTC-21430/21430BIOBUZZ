package org.firstinspires.ftc.teamcode.robot.actions;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.BallControl;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;

public class IntakeAndShootAction extends SWEEPAction {
    /** Seconds the launchers may stay not ready before the launch set is aborted. */
    public static double LAUNCH_SET_TIMEOUT = 5.0;

    BioBuzzRobot robot;
    private final ElapsedTime notReadyTimer = new ElapsedTime();
    private final ElapsedTime actionTimer = new ElapsedTime();
    private double actionTimeout = -1; // negative means no optional length
    private boolean launchTimedOut = false;

    /**
     * Creates an intake-and-shoot action that triggers around a pos2D and can run for a set amount of time.
     * Used while running SWEEP Sequences
     *
     * @param pos2D trigger center pos2D
     * @param time action runtime in seconds
     * @param range trigger radius in inches
     * @param waitTime time to wait before executing the action
     */
    public IntakeAndShootAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
        this.robot = robot;
    }

    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public IntakeAndShootAction(BioBuzzRobot robot){
        super(robot);
        this.robot = robot;
    }

    /**
     * Sets an optional length for this action. Without it the action runs until it is replaced.
     * @param seconds how long the action runs before it completes
     * @return this action, for chaining
     */
    public IntakeAndShootAction withTimeout(double seconds){
        actionTimeout = seconds;
        return this;
    }

    @Override
    public void execute() {
        actionTimer.reset();
        notReadyTimer.reset();
        launchTimedOut = false;
        robot.getBallControl().shootingControl.setShootingMode(ShootingControl.ShootingMode.INACTIVE);
        robot.getBallControl().transferSystem.spinForward();
    }
    @Override
    public void process(){
        robot.getBallControl().setTargetAimPoint(robot.getAimTarget());
        // TODO(#109, #121): set turret angles, hood angle and flywheel speed from launch kinematics

        boolean ready = allLaunchersReady();
        if (ready) notReadyTimer.reset();
        launchTimedOut = notReadyTimer.seconds() > LAUNCH_SET_TIMEOUT;
        // gates open only while every launcher in use is ready and the launch set has not timed out
        robot.getBallControl().shootingControl.setShootingMode(ready && !launchTimedOut ? ShootingControl.ShootingMode.ACTIVE_ALL : ShootingControl.ShootingMode.INACTIVE);

        if (robot.getBallControl().getBallCount() < BallControl.ELEMENT_LIMIT){
            robot.getBallControl().intakeSystem.goForward();
        } else {
            robot.getBallControl().intakeSystem.stopIntake();
        }
        // TODO(#106, #135): deduct one element per detected shot
        if (launchTimedOut) robot.telemetry.addLine("Launch set timed out: gates closed");
    }
    @Override public boolean completion(){
        return actionTimeout >= 0 && actionTimer.seconds() >= actionTimeout;
    }
    @Override
    public boolean interrupt(){
        stopShooting();
        return true;
    }
    @Override public void end(){
        stopShooting();
    }

    private boolean allLaunchersReady(){
        ShootingControl shooting = robot.getBallControl().shootingControl;
        return shooting.getPollenLauncher().isReadyToFire() && shooting.getNectarLauncher().isReadyToFire();
    }
    private void stopShooting(){
        robot.getBallControl().shootingControl.setShootingMode(ShootingControl.ShootingMode.INACTIVE);
        robot.getBallControl().intakeSystem.stopIntake();
        robot.getBallControl().transferSystem.stop();
        // TODO(#112): drop flywheels to idle speed once ShootingControl has an idle method
    }
}
