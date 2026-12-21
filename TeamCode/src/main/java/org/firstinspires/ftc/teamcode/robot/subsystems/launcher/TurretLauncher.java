package org.firstinspires.ftc.teamcode.robot.subsystems.launcher;

import com.broombots.sweep.Classes.Subsystem;
@SuppressWarnings("unused")
public class TurretLauncher implements Subsystem {
    private final LauncherRamp LAUNCHER_RAMP;
    private final Flywheel FLYWHEEL;
    private final Turret TURRET;
        public TurretLauncher(LauncherRamp launcherRamp, Flywheel flywheel, Turret turret) {
                this.LAUNCHER_RAMP = launcherRamp;
                this.FLYWHEEL = flywheel;
                this.TURRET = turret;
        }
        public void update(){
            this.LAUNCHER_RAMP.update();
            this.FLYWHEEL.update();
            this.TURRET.update();
        }
    @Override
    public void setDisabled(boolean disabled){
        LAUNCHER_RAMP.setDisabled(disabled);
        FLYWHEEL.setDisabled(disabled);
        TURRET.setDisabled(disabled);
    }
        public void setTurretAngle(double angle) {
                TURRET.setTurretAngle(angle);
        }
        public void setHoodAngle(double angle) {
                LAUNCHER_RAMP.setLaunchAngle(angle);
        }

        public void setFlywheelSpeed(double speed) {
                FLYWHEEL.setTargetSpeed(speed);
        }

        public double getTurretAngle() {
                return TURRET.getTurretAngle();
        }
        public double getHoodAngle() {
            return LAUNCHER_RAMP.getCurrentAngle();
        }

        public double getFlywheelSpeed() {
            return FLYWHEEL.getCurrentSpeed();
        }

        public boolean isReadyToFire(){
            return FLYWHEEL.isAtSpeed() && LAUNCHER_RAMP.isAtTargetAngle() && TURRET.isAtAngle();
        }
}