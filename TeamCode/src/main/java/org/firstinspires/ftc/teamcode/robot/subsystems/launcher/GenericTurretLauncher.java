package org.firstinspires.ftc.teamcode.robot.subsystems.launcher;

import com.broombots.sweep.Classes.LerpFunction;
import com.broombots.sweep.Classes.LerpFunctionBuilder;
import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Subsystem;

import org.firstinspires.ftc.teamcode.resources.PositionedVector2D;
import org.firstinspires.ftc.teamcode.resources.TrajectoryKinematics;
import org.firstinspires.ftc.teamcode.resources.Vector2D;

/** Combines a turret, adjustable ramp, and flywheel into a launcher subsystem. */
public class GenericTurretLauncher implements Subsystem{
        LauncherRamp launcherRamp;
        Flywheel flywheel;
        Turret turret;

        TrajectoryKinematics trajectoryKinematics;



    /**
     * Creates a launcher from its component subsystems.
     *
     * @param ramp launch-angle adjustment subsystem
     * @param flywheel flywheel subsystem
     * @param turret turret positioning subsystem
     */
    public GenericTurretLauncher(LauncherRamp ramp, Flywheel flywheel, Turret turret, TrajectoryKinematics trajectoryKinematics) {
            this.launcherRamp = ramp;
            this.flywheel = flywheel;
            this.turret = turret;
            this.trajectoryKinematics = trajectoryKinematics;
        }
    @Override
    public void setDisabled(boolean disable) {
        turret.setDisabled(disable);
        launcherRamp.setDisabled(disable);
        flywheel.setDisabled(disable);
    }

    @Override
    public void update() {
        turret.update();
        launcherRamp.update();
        flywheel.update();
    }
    public void updateAimVector(Vector2D aimingVector, LocalizationPacket localizationPacket){
        trajectoryKinematics.calculateTrajectory(aimingVector, flywheel.getCurrentSpeed(), localizationPacket);
        setHoodAngle(trajectoryKinematics.getResultAngle());
        setFlywheelSpeed(trajectoryKinematics.getResultSpeed());
        setTurretAngle(trajectoryKinematics.getResultTurretAngle());
    }

    /**
     * an unexpected drop in velocity started
     * @return true if there was a perceived launch
     */
    public boolean launchedElement(){
        return flywheel.launchedElement();
    }

    /**
     * An unexpected drop in velocity is happening
     * @return true if actively launching
     */
    public boolean launchingElement(){
        return flywheel.launchingElement();
    }

    /**
     * An unexpected drop in velocity just finished
     * @return true if just completed
     */
    public boolean wasLaunchingElement(){
        return flywheel.wasLaunchingElement();
    }

        /**
         * Sets the turret's target angle.
         *
         * @param angle target turret angle
         */
        public void setTurretAngle(double angle) {
            turret.setTurretAngle(angle);
        }
        /**
         * Sets the launch hood's target angle.
         *
         * @param angle target angle in degrees above horizontal
         */
        public void setHoodAngle(double angle) {
            launcherRamp.setLaunchAngle(angle);
        }

        /**
         * Sets the flywheel's target speed.
         *
         * @param speed requested speed in rotations per minute
         */
        public void setFlywheelSpeed(double speed) {
            flywheel.setTargetSpeed(speed);
        }

        /**
         * Returns the angle reported by the turret.
         *
         * @return current turret angle
         */
        public double getTurretAngle() {
            return turret.getTurretAngle();
        }
        /**
         * Returns the angle reported by the launch ramp.
         *
         * @return current hood angle in degrees
         */
        public double getHoodAngle() {
            return launcherRamp.getCurrentAngle();
        }

        /**
         * Returns the last speed recorded by the flywheel subsystem.
         *
         * @return recorded flywheel speed
         */
        public double getFlywheelSpeed() {
            return flywheel.getCurrentSpeed();
        }

        /**
         * Checks the readiness of all three launcher components.
         *
         * @return whether the flywheel, ramp, and turret are at their targets
         */
        public boolean isReadyToFire(){
            return flywheel.isAtSpeed() && launcherRamp.isAtTargetAngle() && turret.isAtAngle();
        }

        /**
         * Home the turret
         */
        public void home(){
                turret.startHoming();
        }
        public TrajectoryKinematics getTrajectoryKinematicsProcessor(){
            return trajectoryKinematics;
        }
}
