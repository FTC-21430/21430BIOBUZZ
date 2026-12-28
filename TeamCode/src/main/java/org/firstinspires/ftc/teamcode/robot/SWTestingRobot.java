package org.firstinspires.ftc.teamcode.robot;

import com.acmerobotics.dashboard.config.Config;
import static com.broombots.sweep.Classes.Robot.Alliance;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPRobot;
import com.broombots.sweep.Classes.Subsystem;
import com.broombots.sweep.Movement.SequenceInterpreter;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.GobildaPinpointModuleFirmware;

@Config
public class SWTestingRobot extends SWEEPRobot {
    private final double X_ODOMETRY_POD_OFFSET = -2.705;
    private final double Y_ODOMETRY_POD_OFFSET = -4.682;

    private Drivetrain drivetrain;

    /**
     * Creates the test robot with only the hardware used by the testing platform.
     *
     * @param hardwareMap hardware components available on the robot
     * @param telemetry telemetry output for the driver station
     * @param alliance this robot's alliance
     */
    public SWTestingRobot(HardwareMap hardwareMap, Telemetry telemetry, Alliance alliance) {
        super();
        setAlliance(alliance);
        this.telemetry = telemetry;
        runtime = new ElapsedTime();
        localization = new GobildaPinpointModuleFirmware(
                hardwareMap, telemetry, X_ODOMETRY_POD_OFFSET, Y_ODOMETRY_POD_OFFSET, true);
        sequenceInterpreter = new SequenceInterpreter(new BioBuzzRobotMovementParameters());
        drivetrain = new Drivetrain(hardwareMap, telemetry, Alliance.RED,true);
        subsystems = new Subsystem[]{drivetrain};
    }

    @Override
    public void initialize() {
        drivetrain.enableFieldCentricDriving(false);
    }

    /**
     * Updates the robot's subsystems and actions during teleop mode.
     */
    public void teleopUpdate() {
        localization.update();
        for (Subsystem subsystem : subsystems){
            subsystem.update();
        }
        updateActions();
    }

    /**
     * Updates the robot's subsystems and actions during autonomous mode.
     */
    public void autonomousUpdate() {
        updateActions();
        localization.update();

        Pos2D resultingPowers = new Pos2D(0, 0, 0);
        if (sequenceInterpreter.hasActiveSequence()) {
            resultingPowers = sequenceInterpreter.update(localization.getLocalizationPacket());
        }

        telemetry.addData("power x", resultingPowers.x);
        telemetry.addData("power y", resultingPowers.y);
        telemetry.addData("power angle", resultingPowers.angle);
        drivetrain.updateMovementVector(resultingPowers.y, resultingPowers.x, resultingPowers.angle);
        drivetrain.update();
    }

    public Drivetrain getDrivetrain() {
        return drivetrain;
    }
}
