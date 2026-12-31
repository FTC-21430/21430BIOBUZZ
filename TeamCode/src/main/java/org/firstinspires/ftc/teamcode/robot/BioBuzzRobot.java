package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.broombots.sweep.Classes.Action;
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
    public static double aimDebugTargetX = 0;
    public static double aimDebugTargetY = 0;

    private final double X_ODOMETRY_POD_OFFSET = 2.65598;
    private final double Y_ODOMETRY_POD_OFFSET = -4.68189;
    private boolean automatedHiveSwitchEnabled = false;
    private HiveAprilTagsPortal.CELLS currentTargetCell;

    HiveAprilTagsPortal hiveAprilTagsPortal;
    /**
     * Creates the robot and initializes its drivetrain and launchers.
     *
     * @param hardwareMap The hardware map used to access the robot's hardware components.
     * @param telemetry   The telemetry object used for sending data to the driver station.
     */
    public BioBuzzRobot(HardwareMap hardwareMap, Telemetry telemetry, Alliance alliance){
        super.setAlliance(alliance);
        if (alliance == Alliance.RED){
            currentTargetCell = HiveAprilTagsPortal.CELLS.RED_POSITIVE; // default starting position of red hive
        }else{
            currentTargetCell = HiveAprilTagsPortal.CELLS.BLUE_NEGATIVE; // default starting position of blue hive
        }

        runtime = new ElapsedTime();
        this.ballControl = new BallControl(hardwareMap, telemetry, runtime, getAlliance());
        this.bulkHubRead = new BulkHubRead(hardwareMap);
//        this.hiveAprilTagsPortal = new HiveAprilTagsPortal(telemetry, new AprilTagCameraConfiguration(hardwareMap), getAlliance());
        super.telemetry = telemetry;
        super.localization = new GobildaPinpointModuleFirmware(hardwareMap, telemetry, X_ODOMETRY_POD_OFFSET, Y_ODOMETRY_POD_OFFSET, true);
        super.sequenceInterpreter = new SequenceInterpreter(new BioBuzzRobotMovementParameters());
        this.drivetrain = new Drivetrain(hardwareMap, telemetry, alliance, false);
        this.flowerWedge = new FlowerWedge(hardwareMap, telemetry);

        subsystems = new Subsystem[]{
                drivetrain,
                ballControl,
                flowerWedge
        };
    }
    /**
     * Creates the robot and initializes its drivetrain and launchers.
     *
     * @param hardwareMap The hardware map used to access the robot's hardware components.
     * @param telemetry   The telemetry object used for sending data to the driver station.
     */
    public BioBuzzRobot(HardwareMap hardwareMap, Telemetry telemetry, Alliance alliance, boolean localizationReset){
        super.setAlliance(alliance);
        if (alliance == Alliance.RED){
            currentTargetCell = HiveAprilTagsPortal.CELLS.RED_POSITIVE; // default starting position of red hive
        }else{
            currentTargetCell = HiveAprilTagsPortal.CELLS.BLUE_NEGATIVE; // default starting position of blue hive
        }

        runtime = new ElapsedTime();
        this.ballControl = new BallControl(hardwareMap, telemetry, runtime, getAlliance());
        this.bulkHubRead = new BulkHubRead(hardwareMap);
//        this.hiveAprilTagsPortal = new HiveAprilTagsPortal(telemetry, new AprilTagCameraConfiguration(hardwareMap), getAlliance());
        super.telemetry = telemetry;
        super.localization = new GobildaPinpointModuleFirmware(hardwareMap, telemetry, X_ODOMETRY_POD_OFFSET, Y_ODOMETRY_POD_OFFSET, localizationReset);
        super.sequenceInterpreter = new SequenceInterpreter(new BioBuzzRobotMovementParameters());
        this.drivetrain = new Drivetrain(hardwareMap, telemetry, alliance, false);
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
//        hiveAprilTagsPortal.initProcessor();
    }
    /**
     * Initializes the robot's subsystems and sets up any necessary configurations.
     * This method is called once when the robot is initialized.
     */
    public void initialize(boolean bulkReadingEnabled) {
        drivetrain.enableFieldCentricDriving(false);
        bulkHubRead.bulkReadingEnabled(bulkReadingEnabled);
        ballControl.initialize();
    }

    public void setAutomatedHiveSwitchEnabled(boolean enabled){
        automatedHiveSwitchEnabled = enabled;
    }
    /**
     * Updates the robot's subsystems and actions during teleop mode.
     * This method is called repeatedly during the teleop period.
     */
    public void teleopUpdate() {
//        hiveAprilTagsPortal.updateProcess(0, runtime.seconds(), true);
        if (automatedHiveSwitchEnabled){
//            setTargetCell(hiveAprilTagsPortal.getTargetHive());
        }
        localization.update();
        ballControl.setTargetAimPoint(getAimTarget(),localization.getLocalizationPacket());
        updateActions();
        for (Subsystem subsystem : subsystems){
            subsystem.update();
        }

        telemetry.update();
        bulkHubRead.clearCache();
    }
    /**
     * Updates the robot's subsystems and actions during autonomous mode.
     * This method is called repeatedly during the autonomous period.
     */
    public void autonomousUpdate() {
        bulkHubRead.clearCache();
        localization.update();
//        hiveAprilTagsPortal.updateProcess(ballControl.shootingControl.getPollenLauncher().getTurretAngle(),getGameTime(),false);
        if (automatedHiveSwitchEnabled){
//            setTargetCell(hiveAprilTagsPortal.getTargetHive());
        }

        Pos2D resultingPowers = new Pos2D(0,0,0);
        if (sequenceInterpreter.hasActiveSequence()){
            resultingPowers = sequenceInterpreter.update(localization.getLocalizationPacket());
        }

        updateActions();
        ballControl.setTargetAimPoint(getAimTarget(), localization.getLocalizationPacket());

        drivetrain.updateMovementVector(resultingPowers.x, resultingPowers.y, resultingPowers.angle);
        telemetry.addData("drive X", resultingPowers.x);
        telemetry.addData("drive Y", resultingPowers.y);
        telemetry.addData("drive Yaw", resultingPowers.angle);
        for (Subsystem subsystem : subsystems){
            subsystem.update();
        }
        postLocalizationTelemetry();
        telemetry.addData("SWEEP X Target", sequenceInterpreter.getPathPoint().position.x);
        telemetry.addData("SWEEP Y Target", sequenceInterpreter.getPathPoint().position.y);
        telemetry.addData("SWEEP Yaw Target", sequenceInterpreter.getPathPoint().position.angle);
        telemetry.update();
        bulkHubRead.clearCache();

    }

    /**
     * Field heading (degrees) the driver faces from their station. Red driver faces field +Y, Blue faces -Y.
     * Field-centric driving treats this direction as forward.
     */
    public double getDriverHeading(){
        return getAlliance() == Alliance.RED ? 90 : -90;
    }
    /**
     * Sets the robot's heading to the driver's forward direction at its current position,
     * so forward on the stick drives the robot forward from the driver's point of view.
     */
    public void resetYaw(){
        LocalizationPacket location = localization.getLocalizationPacket();
        localization.overrideLocalization(location.getX(),location.getY(),getDriverHeading());
        drivetrain.setTargetAngle(getDriverHeading());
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
    public Pos2D getAimTarget(){
        return getTargetHivePosition(currentTargetCell);
    }
    public Pos2D getTargetHivePosition(HiveAprilTagsPortal.CELLS targetCell){
        Pos2D result;
        final double HIVE_TARGET_X = 16.225;
        final double HIVE_TARGET_Y = 12.742;
        switch (targetCell){
            case RED_POSITIVE:
                result = new Pos2D(HIVE_TARGET_X, -HIVE_TARGET_Y, 0);
                break;
            case RED_NEGATIVE:
                result = new Pos2D(-HIVE_TARGET_X, -HIVE_TARGET_Y, 0);
                break;
            case BLUE_POSITIVE:
                result = new Pos2D(HIVE_TARGET_X, HIVE_TARGET_Y, 0);
                break;
            default: // blue negative
                result = new Pos2D(-HIVE_TARGET_X, HIVE_TARGET_Y, 0);
                break;
        }
        return result;
    }
    public void switchTargetCell(){
        switch (getAlliance()){
            case RED:
                if (currentTargetCell == HiveAprilTagsPortal.CELLS.RED_NEGATIVE){
                    currentTargetCell = HiveAprilTagsPortal.CELLS.RED_POSITIVE;
                }else{
                    currentTargetCell = HiveAprilTagsPortal.CELLS.RED_NEGATIVE;
                }
                break;
            case BLUE:
                if (currentTargetCell == HiveAprilTagsPortal.CELLS.BLUE_NEGATIVE){
                    currentTargetCell = HiveAprilTagsPortal.CELLS.BLUE_POSITIVE;
                }else{
                    currentTargetCell = HiveAprilTagsPortal.CELLS.BLUE_NEGATIVE;
                }
                break;
        }
    }
    public void setTargetCell(HiveAprilTagsPortal.CELLS cell){
        currentTargetCell = cell;
    }
    public void postLocalizationTelemetry(){
        LocalizationPacket packet = localization.getLocalizationPacket();
        telemetry.addData("Robot X", packet.getX());
        telemetry.addData("Robot Y", packet.getY());
        telemetry.addData("Robot Yaw", packet.getYaw());
        TelemetryPacket telemetryPacket = new TelemetryPacket(false);
        telemetryPacket.put("x", packet.getX());
        telemetryPacket.put("y", packet.getY());
        telemetryPacket.put("yaw", packet.getYaw());
        telemetryPacket.fieldOverlay().fillCircle(packet.getX(), packet.getY(), 2);

        FtcDashboard.getInstance().sendTelemetryPacket(telemetryPacket);
    }






}
