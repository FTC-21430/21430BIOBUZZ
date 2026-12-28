package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.config.Config;
import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.resources.ServoPlus;
import org.firstinspires.ftc.teamcode.resources.Vector2D;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferGate;
import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.NectarTurretLauncher;
import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.PollenTurretLauncher;
@Config

/** Coordinates the pollen and nectar launchers and the shooting gate. */
public class ShootingControl implements Subsystem {

    /** Selects which types of balls can pass through the shooting gate. */
    public enum ShootingMode  {
        /** Allows both pollen and nectar. */
        ACTIVE_ALL,
        /** Allows pollen only. */
        ACTIVE_POLLEN,
        /** Allows nectar only. */
        ACTIVE_NECTAR,
        /** Closes the gate. */
        INACTIVE
    }
    private PollenTurretLauncher pollenLauncher;
    private NectarTurretLauncher nectarLauncher;
    private ShootingMode activeMode = ShootingMode.INACTIVE;

    private TransferGate pollenGate;
    private final Telemetry telemetry;
    private TransferGate nectarGate;
    //TODO: tune positions git issue - #61 https://github.com/FTC-21430/21430BIOBUZZ/issues/61
    /** Gate servo position for both ball types. */

    public static double nectarOpenedPos = 0.39;
    public static double nectarClosedPos = 0.818;
    public static double pollenOpenedPos = 0.32;
    public static double pollenClosedPos = 0.725;
    public static double turretTarget = 0;

    private ShootingMode selectedMode = ShootingMode.INACTIVE;

    /**
     * Creates the launchers and gate servo.
     *
     * @param hardwareMap hardware devices used by the launchers and gate
     * @param telemetry telemetry supplied to the launchers
     * @param runtime timer supplied to the launchers
     */
    public ShootingControl(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime) {
        this.telemetry = telemetry;
        pollenLauncher = new PollenTurretLauncher(hardwareMap, telemetry, runtime);
        nectarLauncher = new NectarTurretLauncher(hardwareMap, telemetry, runtime);
        pollenGate = new TransferGate(hardwareMap, "pollenGate", pollenOpenedPos, pollenClosedPos);
        nectarGate = new TransferGate(hardwareMap, "nectarGate", nectarOpenedPos, nectarClosedPos);
        setActiveShootingMode(ShootingMode.INACTIVE);
    }
    @Override
    public void update(){
        pollenLauncher.update();
        nectarLauncher.update();
    }
    @Override
    public void setDisabled(boolean disable) {
        pollenLauncher.setDisabled(disable);
        nectarLauncher.setDisabled(disable);
    }
    /**
     * Updates the aiming vector to both launchers
     * @param aimVector
     * @param localizationPacket
     */
    public void setAimVector(Vector2D aimVector, LocalizationPacket localizationPacket){
        pollenLauncher.updateAimVector(aimVector, localizationPacket);
        nectarLauncher.updateAimVector(aimVector,localizationPacket);
    }
    /**
     * Selects the shooting mode and sets the corresponding gate position.
     *
     * @param mode desired shooting mode
     */
    public void setActiveShootingMode(ShootingMode mode){
        this.activeMode = mode;
        switch (mode){
            case ACTIVE_ALL:
                pollenGate.open();
                nectarGate.open();
                break;
            case ACTIVE_POLLEN:
                pollenGate.open();
                nectarGate.close();
                break;
            case ACTIVE_NECTAR:
                pollenGate.close();
                nectarGate.open();
                break;
            case INACTIVE:
                pollenGate.close();
                nectarGate.close();
                break;
        }
    }
    public PollenTurretLauncher getPollenLauncher(){
        return pollenLauncher;
    }
    public NectarTurretLauncher getNectarLauncher(){
        return nectarLauncher;
    }
    public void idleFlywheels(){
        pollenLauncher.setFlywheelSpeed(PollenTurretLauncher.flywheelIdleRPM);
        nectarLauncher.setFlywheelSpeed(NectarTurretLauncher.flywheelIdleRPM);
    }
    public void selectShootingMode(ShootingMode mode){
        selectedMode = mode;
    }
    public void launchingActive(boolean active){
        if (active){
            setActiveShootingMode(selectedMode);
        }else{
            setActiveShootingMode(ShootingMode.INACTIVE);
        }
    }
}
