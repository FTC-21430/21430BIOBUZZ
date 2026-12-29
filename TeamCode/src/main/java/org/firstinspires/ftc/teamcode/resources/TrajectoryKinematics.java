package org.firstinspires.ftc.teamcode.resources;

import com.broombots.sweep.Classes.LerpFunction;
import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Pos2D;

/**
 * Calculates the launcher ramp angle, flywheel speed, and turret aim angle
 * from a target offset and the robot's current localization.
 *
 * <p>Distances and positions are in inches, angles are in degrees, and
 * flywheel speeds are in RPM. Distance-to-output mappings are supplied as
 * interpolation functions.</p>
 */
public class TrajectoryKinematics {
    /** Most recently calculated launcher ramp angle, in degrees. */
    private double resultRampAngle = 0;
    /** Most recently calculated turret aim angle, in degrees. */
    private double resultTurretAngle = 0;
    /** Most recently calculated flywheel speed, in RPM. */
    private double resultSpeed = 0;

    /** Lead time in seconds used to convert robot velocity into target displacement. */
    private final double velocityCompensationScalar;
    /** Ramp-angle adjustment in degrees per RPM of flywheel speed error. */
    private final double flywheelErrorToAngle;

    /** Maps target distance in inches to launcher ramp angle in degrees. */
    private LerpFunction magnitudeToAngle;
    /** Maps target distance in inches to flywheel speed in RPM. */
    private LerpFunction magnitudeToSpeed;
    /** Turret offset from the robot center, including its mounting direction. */
    private final PositionedVector2D turretVector;
    private double lastMagnitude = 0;

    /**
     * Creates a trajectory calculator using the supplied distance mappings and
     * turret mounting offset.
     *
     * @param magnitudeToAngle maps distance in inches to ramp angle in degrees
     * @param magnitudeToSpeed maps distance in inches to flywheel speed in RPM
     * @param turretVector turret offset in inches and mounting angle relative to the robot
     * @param velocityCompensationScalar lead time in seconds; multiplies robot
     *                                   velocity in inches per second to get a
     *                                   target-position correction in inches
     * @param flywheelErrorToAngle ramp-angle adjustment in degrees per RPM of speed error
     */
    public TrajectoryKinematics(LerpFunction magnitudeToAngle, LerpFunction magnitudeToSpeed, PositionedVector2D turretVector, double velocityCompensationScalar, double flywheelErrorToAngle){
        overrideLerpFunctions(magnitudeToAngle, magnitudeToSpeed);
        this.velocityCompensationScalar = velocityCompensationScalar;
        this.turretVector = turretVector;
        this.flywheelErrorToAngle = flywheelErrorToAngle;
    }

    /**
     * Replaces the distance mappings used for ramp angle and flywheel speed.
     *
     * @param magnitudeToAngle maps distance in inches to ramp angle in degrees
     * @param magnitudeToSpeed maps distance in inches to flywheel speed in RPM
     */
    public void overrideLerpFunctions(LerpFunction magnitudeToAngle, LerpFunction magnitudeToSpeed){
        this.magnitudeToAngle = magnitudeToAngle;
        this.magnitudeToSpeed = magnitudeToSpeed;
    }

    /**
     * Calculates the launcher ramp angle, flywheel speed, and turret aim angle.
     * The target offset is added to the robot's field position, then adjusted
     * opposite the robot's velocity to compensate for motion. The turret mounting
     * offset and robot yaw are applied when calculating the turret-to-target angle.
     * Call this before reading results with {@link #getResultAngle()},
     * {@link #getResultTurretAngle()}, or {@link #getResultSpeed()}.
     *
     * @param vector2D target offset from the robot position in field-coordinate
     *                 directions, in inches
     * @param currentFlywheelRPM current flywheel speed in RPM, used to adjust the
     *                           ramp angle for the difference from the mapped speed
     * @param localizationPacket robot field position in inches, yaw in degrees, and
     *                           measured velocity in inches per second
     */
    public void calculateTrajectory(Vector2D vector2D, double currentFlywheelRPM, LocalizationPacket localizationPacket) {
        // Move the aim point opposite the robot's measured motion.
        Pos2D originalTarget = new Pos2D(localizationPacket.getX() + vector2D.getX(), localizationPacket.getY() + vector2D.getY(), 0);
        Pos2D translatedTarget = new Pos2D(
                localizationPacket.getVelX() * -velocityCompensationScalar + originalTarget.x,
                localizationPacket.getVelY() * -velocityCompensationScalar + originalTarget.y,
                0);

        // Rebuild the turret's field position and heading from its robot-relative mount.
        turretVector.resetToOriginalVector();
        turretVector.setTranslationTo(localizationPacket.getX(),localizationPacket.getY());
        turretVector.setRotationTo(localizationPacket.getYaw());
        Pos2D turretPosition = turretVector.getEndpoint();
        double magnitude = Pos2D.getDistanceBetweenCoordinates(turretPosition,translatedTarget);

        resultSpeed = magnitudeToSpeed.getValue(magnitude);
        resultRampAngle = magnitudeToAngle.getValue(magnitude);
        // The endpoint angle is field-referenced; the turret is robot-referenced, so remove the robot heading.
        resultTurretAngle = turretVector.getEndpointAngleToPosition(translatedTarget) - localizationPacket.getYaw();

        // Correct the mapped ramp angle by the difference between target and current RPM.
        resultRampAngle += (resultSpeed - currentFlywheelRPM) * flywheelErrorToAngle;
        lastMagnitude = magnitude;
    }

    /**
     * Returns the most recently calculated ramp angle. Call
     * {@link #calculateTrajectory(Vector2D, double, LocalizationPacket)} first.
     *
     * @return computed ramp angle in degrees
     */
    public double getResultAngle(){
          return resultRampAngle;
    }

    /**
     * Returns the most recently calculated angle from the turret endpoint to the
     * target, in degrees. Call
     * {@link #calculateTrajectory(Vector2D, double, LocalizationPacket)} first.
     *
     * @return computed turret aim angle in degrees
     */
    public double getResultTurretAngle(){
        return resultTurretAngle;
    }

    /**
     * Returns the most recently calculated flywheel speed. Call
     * {@link #calculateTrajectory(Vector2D, double, LocalizationPacket)} first.
     *
     * @return computed flywheel speed in RPM
     */
    public double getResultSpeed(){
       return resultSpeed;
    }

    /**
     * return whatever last magnitude was calculated
     * @return
     */
    public double getLastMagnitude() {return lastMagnitude;}
}