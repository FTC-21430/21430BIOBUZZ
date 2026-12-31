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

    ElapsedTime generalTimer = new ElapsedTime();
    // time the intake keeps running after reaching the element limit
    private static final double LIMIT_STOP_DELAY = 0.3;
    private final ElapsedTime limitTimer = new ElapsedTime();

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
        elementCounting = new ElementCounting(hardwareMap, alliance);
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
        intakeSystem.setForwardRequested(wantsIntake());
        updateIntakeLogic();
        shootingControl.launchingActive(launching);

        if (transferSystem.getMotorPower() < 0){
            transferSystem.spinForward();
        }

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

        // Field-frame offset from the robot to the target; robot heading is applied to the turret angle in TrajectoryKinematics.
        Vector2D aimingVector = new Vector2D(pos.x - localizationPacket.getX(), pos.y - localizationPacket.getY());

        shootingControl.setAimVector(aimingVector, localizationPacket);
    }
    /** Initialization of the ball-handling components. and set launchers to their starting position, calibrate turret encoders */
    public void initialize() {
        shootingControl.getPollenLauncher().home();
        shootingControl.getNectarLauncher().home();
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
         // A ball counted twice while partially inside must not dump the intake; hold the count at the limit
         if (getBallCount() > ELEMENT_LIMIT){
             setBallCount(ELEMENT_LIMIT);
         }
    }
    /**
     * Drives the intake forward while it should be intaking, and stops it otherwise.
     * Keeps running briefly after reaching the element limit so a partially-entered element can finish going in.
     * Does nothing during a timed reverse so ejects are not cut short.
     */
    private void updateIntakeLogic(){
        if (intakeSystem.isReversing()){
            return;
        }
        if (wantsIntake() || launching){
            if (intakeSystem.getMotorPower() <= 0){
                intakeSystem.goForward();
            }
        } else if (intakeSystem.getMotorPower() != 0){
            intakeSystem.stopIntake();

        }
        if (wantsIntake() || launching){
            transferSystem.spinForward();
        }
        else{
            transferSystem.stop();
        }
    }
    /**
     * @return true if the intake should be running right now
     */
    private boolean wantsIntake(){
        if (!intaking){
            return false;
        }
        if (getBallCount() < ELEMENT_LIMIT){
            limitTimer.reset();
            return true;
        }
        return limitTimer.seconds() < LIMIT_STOP_DELAY;
    }
    public void eject() {
         if (intakeSystem.isReversing()) return;
         intakeSystem.goBackwardFor(0.5);
    }
}
