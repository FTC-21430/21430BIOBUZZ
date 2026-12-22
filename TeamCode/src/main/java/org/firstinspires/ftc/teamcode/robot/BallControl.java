package org.firstinspires.ftc.teamcode.robot;

import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import static com.broombots.sweep.Classes.Robot.Alliance;
import static org.firstinspires.ftc.teamcode.robot.ShootingControl.ShootingMode;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.resources.Vector2D;
import org.firstinspires.ftc.teamcode.robot.subsystems.ElementCounting;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;

/** Coordinates ball handling and delegates shooting commands to {@link ShootingControl}. */
public class BallControl implements Subsystem {
    // public for simpler access for ball control subsystems for special circumstances, and reducing duplicated methods from all attributes in this class.
    public ElementCounting elementCounting; // counts elements entering the robot
    public ShootingControl shootingControl; // controls both turrets and ensures they are aiming correctly
    public TransferSystem transferSystem;
    public Intake intakeSystem;
    public boolean intaking = false;
    public boolean launching = false;

    public static final int ELEMENT_LIMIT = 4;
    //TODO - add intake vision system here please!

    // intake
    // transfer
    /**
     * Creates the shooting controller for the ball-handling subsystem.
     *
     * @param hardwareMap hardware devices used by the shooting controller
     * @param telemetry telemetry supplied to the launchers
     * @param runtime timer supplied to the launchers
     * @param alliance robot alliance; not yet used
     */
    public BallControl(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime, Alliance alliance) {
        shootingControl = new ShootingControl(hardwareMap,telemetry,runtime);
        elementCounting = new ElementCounting(hardwareMap, new ElapsedTime(), alliance);
        transferSystem = new TransferSystem(hardwareMap, telemetry);
        intakeSystem = new Intake(hardwareMap, telemetry);
    }

    /**
     * Selects which types of balls may be shot.
     *
     * @param mode desired shooting mode
     */
    public void setShootingMode(ShootingMode mode){
        shootingControl.setActiveShootingMode(mode);
    }
    @Override
    public void update() {
        shootingControl.update();
        transferSystem.update();
        elementCounting.update();
        intakeSystem.update();
        checkForOpposingAllianceNectar();
        checkForOverPossession();
        if (shootingControl.getNectarLauncher().launchedElement()){
            elementCounting.changeElement(-1);
        }
        if (shootingControl.getPollenLauncher().launchedElement()){
            elementCounting.changeElement(-1);
        }
    }
    @Override
    public void setDisabled(boolean disable) {
        shootingControl.setDisabled(disable);
        transferSystem.setDisabled(disable);
        intakeSystem.setDisabled(disable);
    }
    /**
     * Passes an aiming target to the shooting controller.
     *
     * @param pos target position
     * @param localizationPacket
     */
    public void setTargetAimPoint(Pos2D pos, LocalizationPacket localizationPacket){

        Vector2D aimingVector = new Vector2D(pos.x - localizationPacket.getX(), pos.y - localizationPacket.getY());

        shootingControl.setAimVector(aimingVector, localizationPacket);
    }
    /** Initialization of the ball-handling components. and set launchers to their starting position, calibrate turret encoders */
    public void initialize() {
        // initialize intake, transfer, and ball counter systems
    }

    /**
     * manually set the number of elements that the robot has
     * @param count
     */
    public void setBallCount(int count){
        elementCounting.setElementCount(count);
    }

    /**.
     * @return the current ball count from the ball counter system
     */
    public int getBallCount() {
        return elementCounting.getElementCount();
    }

    /**
     * logic to check for opposing alliance balls in the intake or transfer system
     *
     */
     private void checkForOpposingAllianceNectar() {
        if (elementCounting.isEjecting()) {
            eject();
            elementCounting.stopEjecting();
        }
    }
    private void checkForOverPossession(){
         if (getBallCount() > ELEMENT_LIMIT){
             setBallCount(0);
             transferSystem.spinReverse(); // TODO - make reverse for time to briefly empty elements
             intakeSystem.goBackwardFor(3);
         }
         if (getBallCount() == ELEMENT_LIMIT){
             intakeSystem.goBackward();
         }
    }
    public void eject() {
         intakeSystem.goBackwardFor(1.5);
    }
}
