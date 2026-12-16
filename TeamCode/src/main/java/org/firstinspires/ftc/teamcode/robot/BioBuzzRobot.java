package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.config.Config;
import static com.broombots.sweep.Classes.Robot.Alliance;

import com.broombots.sweep.Classes.Localization;
import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPRobot;
import com.broombots.sweep.Classes.Subsystem;
import com.broombots.sweep.Movement.SequenceInterpreter;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.resources.ElementCounting;
import org.firstinspires.ftc.teamcode.robot.actions.ExampleAction;
import org.firstinspires.ftc.teamcode.robot.subsystems.ColorSensor;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.GobildaPinpointModuleFirmware;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;

@Config
public class BioBuzzRobot extends SWEEPRobot {
    // Robot subsystems
    Drivetrain drivetrain;
    BallControl ballControl;
    TransferSystem transferSystem;
    Localization location;

    ColorSensor colorSensor;
    public BulkHubRead bulkHubRead;

    private final double X_ODOMETRY_POD_OFFSET = -2.705;
    private final double Y_ODOMETRY_POD_OFFSET = -4.682;


    /**
     * Creates the robot and initializes its drivetrain and launchers.
     *
     * @param hardwareMap The hardware map used to access the robot's hardware components.
     * @param telemetry   The telemetry object used for sending data to the driver station.
     */
    //Will update numbers when testing for flywheel and nectar speeds that we need. Right now this works for Siphysius
    public BioBuzzRobot(HardwareMap hardwareMap, Telemetry telemetry){
        runtime = new ElapsedTime();
        super.localization = new GobildaPinpointModuleFirmware(hardwareMap, telemetry, X_ODOMETRY_POD_OFFSET, Y_ODOMETRY_POD_OFFSET, false);
        this.colorSensor = new ColorSensor(hardwareMap, "colorSensor");
        this.drivetrain = new Drivetrain(hardwareMap, telemetry, false);
        this.ballControl = new BallControl(hardwareMap, telemetry, runtime, getAlliance());
        this.bulkHubRead = new BulkHubRead(hardwareMap);
        subsystems = new Subsystem[]{
                drivetrain,
                ballControl
        };
    }
    /**
     * Initializes the robot's subsystems and sets up any necessary configurations.
     * This method is called once when the robot is initialized.
     */
    public void initialize() {
        drivetrain.enableFieldCentricDriving(false);
        bulkHubRead.bulkReadingEnabled(false);
    }
    /**
     * Initializes the robot's subsystems and sets up any necessary configurations.
     * This method is called once when the robot is initialized.
     */
    public void initialize(boolean bulkReadingEnabled) {
        drivetrain.enableFieldCentricDriving(false);
        bulkHubRead.bulkReadingEnabled(bulkReadingEnabled);
    }

    /**
     * Updates the robot's subsystems and actions during teleop mode.
     * This method is called repeatedly during the teleop period.
     */
    public void teleopUpdate() {
        localization.update();
        drivetrain.update();
        updateActions();
        telemetry.update();
        bulkHubRead.clearCache();
    }
    /**
     * Updates the robot's subsystems and actions during autonomous mode.
     * This method is called repeatedly during the autonomous period.
     */
    public void autonomousUpdate() {
        updateActions();
        bulkHubRead.clearCache();
        localization.update();
        Pos2D resultingPowers = new Pos2D(0,0,0);
        if (sequenceInterpreter.hasActiveSequence()){
            resultingPowers = sequenceInterpreter.update(localization.getLocalizationPacket());
        }
        telemetry.addData("power x", resultingPowers.x);
        telemetry.addData("power y", resultingPowers.y);
        telemetry.addData("power angle", resultingPowers.angle);
        //noinspection SuspiciousNameCombination
        drivetrain.updateMovementVector(resultingPowers.y, resultingPowers.x, resultingPowers.angle);
        drivetrain.update();
        //Other sweep logic
        telemetry.update();

    }
    // Subsystem getters
    public Drivetrain getDrivetrain() {
        return drivetrain;
    }
    public BallControl getBallControl() {
        return ballControl;
    }
    public TransferSystem getTransferSystem(){return transferSystem;}
    // Robot action definitions
    /**
     * Creates an ExampleAction to demonstrate how actions should be defined
     * @param position The coordinate around which the action is triggered.
     * @param time       The duration for which the action runs (in seconds).
     * @param range      The trigger radius for the action (in inches).
     * @return An instance of ExampleAction.
     */
    public ExampleAction exampleAction(Pos2D position, double time, double range){
        return new ExampleAction(this, position, time, range, 0);
    }
    /*
    public SetFlywheelSpeedAction flywheelAction(Pos2D position, double time,double speed){
        return new SetFlywheelSpeedAction(this, position,time,speed);
    }
     */


    /**
     * Simplified example action which used default parameters
     * @return new exampleAction
     */
    public ExampleAction exampleAction(){
        return new ExampleAction(this);
    }
}
