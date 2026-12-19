package org.firstinspires.ftc.teamcode.robot.actions;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;

public class ShootOneRoundAction extends SWEEPAction {
    /** Seconds the launchers may stay not ready before the round is aborted. */
    public static double LAUNCH_SET_TIMEOUT = 2.0;

    BioBuzzRobot robot;
    private final ElapsedTime notReadyTimer = new ElapsedTime();
    private boolean launchTimedOut = false;

    /**
     * Creates a shoot-one-round action that triggers around a pos2D and can run for a set amount of time.
     * Used while running SWEEP Sequences
     *
     * @param pos2D trigger center pos2D
     * @param time action runtime in seconds
     * @param range trigger radius in inches
     * @param waitTime time to wait before executing the action
     */
    public ShootOneRoundAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
        this.robot = robot;
    }

    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public ShootOneRoundAction(BioBuzzRobot robot){
        super(robot);
        this.robot = robot;
    }

    @Override
    public void execute() {
        notReadyTimer.reset();
        launchTimedOut = false;
        robot.getBallControl().shootingControl.setShootingMode(ShootingControl.ShootingMode.INACTIVE);
        robot.getBallControl().intakeSystem.stopIntake(); // nothing enters during the round
        robot.getBallControl().transferSystem.spinForward();
    }
    @Override
    public void process(){
        robot.getBallControl().setTargetAimPoint(robot.getAimTarget());
        // TODO(#109, #121): set turret angles, hood angle and flywheel speed from launch kinematics

        boolean ready = allLaunchersReady();
        if (ready) notReadyTimer.reset();
        launchTimedOut = notReadyTimer.seconds() > LAUNCH_SET_TIMEOUT;
        robot.getBallControl().shootingControl.setShootingMode(ready && !launchTimedOut ? ShootingControl.ShootingMode.ACTIVE_ALL : ShootingControl.ShootingMode.INACTIVE);
        // TODO(#106, #135): count detected shots against the starting count
    }
    @Override public boolean completion(){
        if (launchTimedOut) robot.telemetry.addLine("Shoot one round timed out");
        return robot.getBallControl().getBallCount() <= 0 || launchTimedOut;
    }
    @Override
    public boolean interrupt(){
        stopShooting();
        return true;
    }
    @Override public void end(){
        stopShooting();
        if (!isInterrupted()) robot.runAction(new IntakeAction(robot));
    }

    private boolean allLaunchersReady(){
        return robot.getBallControl().shootingControl.getPollenLauncher().isReadyToFire()
                && robot.getBallControl().shootingControl.getNectarLauncher().isReadyToFire();
    }
    private void stopShooting(){
        robot.getBallControl().shootingControl.setShootingMode(ShootingControl.ShootingMode.INACTIVE);
        robot.getBallControl().transferSystem.stop();
    }
}
