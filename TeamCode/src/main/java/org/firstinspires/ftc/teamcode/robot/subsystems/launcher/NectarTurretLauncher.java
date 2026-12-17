package org.firstinspires.ftc.teamcode.robot.subsystems.launcher;

import com.acmerobotics.dashboard.config.Config;
import com.broombots.sweep.Classes.LerpFunctionBuilder;
import com.broombots.sweep.Classes.Pos2D;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.resources.PositionedVector2D;
import org.firstinspires.ftc.teamcode.resources.TrajectoryKinematics;
@Config
/** Launcher configured for the nectar hardware devices. */
public class NectarTurretLauncher extends GenericTurretLauncher {
    /** Servo range of motion used to configure the ramp. */
    public static double servoROM = 1;
    /** Ramp range of motion. */
    public static double rampROM = 1;
    /** Minimum ramp angle. */
    public static double minRampAngle = 37.5;
    /** Encoder ticks per turret revolution supplied to the turret constructor. */
    public static double encoderTicksToRevOfTurret = 4000*2.75;
    public static double turretP = 0.1;
    public static double turretI = 0.0;
    public static double turretD = 0.0;
    public static double errorTolerance = 3.0; // degrees
    public static double turretROM = 420; //degrees of rotation for the turret
    public static double homingPower = -0.05;
    public static double movementVelocityAimingCompensation = 0.925;
    public static double flywheelErrorAimingCompensation = 0.03;
    private static final PositionedVector2D turretVector = new PositionedVector2D(1, new Pos2D(0,0,1));


    /**
     * Creates the nectar launcher using its configured hardware names.
     *
     * @param hardwareMap hardware devices available to the robot
     * @param telemetry telemetry supplied to the flywheel
     * @param runtime timer supplied to the flywheel
     */
    public NectarTurretLauncher(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime) {
        super(
            new LauncherRamp(hardwareMap, "nectarLauncherRamp",servoROM,rampROM,minRampAngle),
            new Flywheel(hardwareMap, telemetry, runtime, "nectarFlywheel",true),
            new Turret(hardwareMap, "nectarTurretServo", "nectarTurretEncoder","nectarTurretBeam",encoderTicksToRevOfTurret,turretP,turretI,turretD,errorTolerance,turretROM,homingPower),
            new TrajectoryKinematics(
                    //construct regression values
                    // speed regression
                    new LerpFunctionBuilder()
                            .addPoint(0,0)
                            .build(),
                    // angle regression
                    new LerpFunctionBuilder()
                            .addPoint(0,0)
                            .build(),
                    turretVector,
                    movementVelocityAimingCompensation,
                    flywheelErrorAimingCompensation

            )
        );
    }
}