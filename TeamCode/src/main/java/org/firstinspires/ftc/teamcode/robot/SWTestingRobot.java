package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.config.Config;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPRobot;
import com.broombots.sweep.Classes.Subsystem;
import com.broombots.sweep.Movement.SequenceInterpreter;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.actions.ExampleAction;
import org.firstinspires.ftc.teamcode.robot.subsystems.ColorSensor;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.GobildaPinpointModuleFirmware;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;

// This class is designed for on robot testing using the SW Testing robot, to make use of existing systems without needing to change or comment out tuning numbers between switching platforms :)
@Config
public class SWTestingRobot extends SWEEPRobot {
    // Robot subsystems
    Drivetrain drivetrain;

    // FIND CORRECT OFFSET VALUES
    private final double X_ODOMETRY_POD_OFFSET = -2.705;
    private final double Y_ODOMETRY_POD_OFFSET = -4.682;


    /**
     * Creates the robot and initializes its drivetrain and launchers.
     *
     * @param hardwareMap The hardware map used to access the robot's hardware components.
     * @param telemetry   The telemetry object used for sending data to the driver station.
     */
    //Will update numbers when testing for flywheel and nectar speeds that we need. Right now this works for Siphysius
    public SWTestingRobot(HardwareMap hardwareMap, Telemetry telemetry){
        runtime = new ElapsedTime();
        super.telemetry = telemetry;
        super.localization = new GobildaPinpointModuleFirmware(hardwareMap, telemetry, X_ODOMETRY_POD_OFFSET, Y_ODOMETRY_POD_OFFSET, true);
        super.sequenceInterpreter = new SequenceInterpreter(new BioBuzzRobotMovementParameters());
        this.drivetrain = new Drivetrain(hardwareMap, telemetry, true);
        subsystems = new Subsystem[]{
                drivetrain,
        };
    }
    /**
     * Initializes the robot's subsystems and sets up any necessary configurations.
     * This method is called once when the robot is initialized.
     */
    public void initialize() {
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
    }
    /**
     * Updates the robot's subsystems and actions during autonomous mode.
     * This method is called repeatedly during the autonomous period.
     */
    public void autonomousUpdate() {
        updateActions();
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
}
