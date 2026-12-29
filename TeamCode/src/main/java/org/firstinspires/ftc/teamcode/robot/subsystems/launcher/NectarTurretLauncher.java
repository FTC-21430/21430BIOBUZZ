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
    public static double turretP = 0.01;
    public static double turretI = 0.0001;
    public static double turretD = 0.0000001;
    public static double errorTolerance = 3.0; // degrees
    public static double turretROM = 386; //degrees of rotation for the turret
    public static double homingPower = -0.10;
    static private final PositionedVector2D turretVector = new PositionedVector2D(4.188, new Pos2D(0,0,81.75)); // Measurement taken from full robot assembly CAD Model 12/11/2026 at 11:11 pm
    public static double turretZeroOffset = -83; // TODO find value
    public static double turretZeroOffsetFromRobot = 93.5; // degrees from robot forward 96.2
    public static double flywheelDropMeasurementInterval = 0.01; // Seconds
    public static double flywheelAccelerationThreshold = -30; // RPM/S
    public static double flywheelLaunchDetectionTimeout = 1.0; // Seconds a detected drop can last before it is cleared
    public static double flywheelMotorAffectOnAcceleration = 200; //RPM/s // TODO: tune values
    public static double flywheelPConstant = 49;
    public static double flywheelIConstant = 0.7;
    public static double flywheelDConstant = 10;
    public static double flywheelFConstant = 9.6;
    public static double movementVelocityAimingCompensation = 0;
    public static double flywheelErrorAimingCompensation = 0;
    public static double flywheelIdleRPM = 2000;
    /**
     * Creates the nectar launcher using its configured hardware names.
     *
     * @param hardwareMap hardware devices available to the robot
     * @param telemetry telemetry supplied to the flywheel
     * @param runtime timer supplied to the flywheel
     */
    public NectarTurretLauncher(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime) {
        super(
            new LauncherRamp(hardwareMap, "nectarRamp",servoROM,rampROM,minRampAngle),
            new Flywheel(hardwareMap, telemetry, runtime, "nectarFlywheel",false,flywheelMotorAffectOnAcceleration,flywheelAccelerationThreshold,flywheelDropMeasurementInterval,flywheelLaunchDetectionTimeout,flywheelPConstant,flywheelIConstant,flywheelDConstant,flywheelFConstant),
            new Turret(hardwareMap, "nectarTurretServo", "fl","nectarHome",turretP,turretI,turretD,errorTolerance,turretROM,homingPower, turretVector, turretZeroOffset, turretZeroOffsetFromRobot),
            new TrajectoryKinematics(
                    //construct regression values
                    // angle regression
                    new LerpFunctionBuilder()
                            .addPoint(0,0)
                            .build(),
                    // speed regression
                    new LerpFunctionBuilder()
                            .addPoint(68.27,3200)
                            .addPoint(86.64,3580)
                            .addPoint(90.99,4100)
                            .build(),
                    turretVector,
                    movementVelocityAimingCompensation,
                    flywheelErrorAimingCompensation

            )
        );
    }
    public void updatePIDFCoeffs(){
        flywheel.setPIDFCoefficients(flywheelPConstant,flywheelIConstant,flywheelDConstant,flywheelFConstant);
        turret.setPIDCoefficients(turretP,turretI,turretD);
    }
}