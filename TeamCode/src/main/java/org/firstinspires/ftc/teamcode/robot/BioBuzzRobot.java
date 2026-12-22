package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.config.Config;

import com.broombots.sweep.Classes.Localization;
import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPRobot;
import com.broombots.sweep.Classes.Subsystem;
import com.broombots.sweep.Movement.SequenceInterpreter;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.automation.vision.HiveAprilTagsPortal;
import org.firstinspires.ftc.teamcode.robot.actions.ExampleAction;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.FlowerWedge;
import org.firstinspires.ftc.teamcode.robot.subsystems.GobildaPinpointModuleFirmware;
import org.firstinspires.ftc.teamcode.robot.tuning.AprilTagCameraConfiguration;
import org.intellij.lang.annotations.Flow;

@Config
public class BioBuzzRobot extends SWEEPRobot {
    // Robot subsystems
    Drivetrain drivetrain;
    BallControl ballControl;
    FlowerWedge flowerWedge;
    Localization location;
    public BulkHubRead bulkHubRead;

    private final double X_ODOMETRY_POD_OFFSET = -2.705;
    private final double Y_ODOMETRY_POD_OFFSET = -4.682;

    HiveAprilTagsPortal hiveAprilTagsPortal;
    /**
     * Creates the robot and initializes its drivetrain and launchers.
     *
     * @param hardwareMap The hardware map used to access the robot's hardware components.
     * @param telemetry   The telemetry object used for sending data to the driver station.
     */
    public BioBuzzRobot(HardwareMap hardwareMap, Telemetry telemetry, Alliance alliance){
        super.setAlliance(alliance);
        runtime = new ElapsedTime();
        this.ballControl = new BallControl(hardwareMap, telemetry, runtime, getAlliance());
        this.bulkHubRead = new BulkHubRead(hardwareMap);
        this.hiveAprilTagsPortal = new HiveAprilTagsPortal(telemetry, new AprilTagCameraConfiguration(hardwareMap));
        super.telemetry = telemetry;
        super.localization = new GobildaPinpointModuleFirmware(hardwareMap, telemetry, X_ODOMETRY_POD_OFFSET, Y_ODOMETRY_POD_OFFSET, true);
        super.sequenceInterpreter = new SequenceInterpreter(new BioBuzzRobotMovementParameters());
        this.drivetrain = new Drivetrain(hardwareMap, telemetry, true);
        this.flowerWedge = new FlowerWedge(hardwareMap, telemetry);

        subsystems = new Subsystem[]{
                drivetrain,
                ballControl,
                flowerWedge
        };
    }
    /**
     * Initializes the robot's subsystems and sets up any necessary configurations.
     * This method is called once when the robot is initialized.
     */
    public void initialize() {
        bulkHubRead.bulkReadingEnabled(false);
        ballControl.initialize(); // turret homing sequence and other init calibrations for ball systems
        hiveAprilTagsPortal.initProcessor();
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
        hiveAprilTagsPortal.updateProcess(0, runtime.seconds(), true);
        localization.update();
        for (Subsystem subsystem : subsystems){
            subsystem.update();
        }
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
        updateActions();
        telemetry.addData("power x", resultingPowers.x);
        telemetry.addData("power y", resultingPowers.y);
        telemetry.addData("power angle", resultingPowers.angle);
        //noinspection SuspiciousNameCombination
        drivetrain.updateMovementVector(resultingPowers.y, resultingPowers.x, resultingPowers.angle);
        drivetrain.update();
        //Other sweep logic
        telemetry.update();

    }

    /**
     * Resets the yaw to 0, and manually makes the target angle
     * to whatever the robot is at currently
     */
    public void resetYaw(){
        LocalizationPacket location = localization.getLocalizationPacket();
        localization.overrideLocalization(location.getX(),location.getY(),0);
        drivetrain.setTargetAngle(0);
    }
    // Subsystem getters
    public Drivetrain getDrivetrain() {
        return drivetrain;
    }
    public BallControl getBallControl() {
        return ballControl;
    }
    public FlowerWedge getFlowerWedge(){
        return flowerWedge;
    }
    public HiveAprilTagsPortal getHiveAprilTagsPortal() {
        return hiveAprilTagsPortal;
    }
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

    /**
     * Simplified example action which used default parameters
     * @return new exampleAction
     */
    public ExampleAction exampleAction(){
        return new ExampleAction(this);
    }
}
