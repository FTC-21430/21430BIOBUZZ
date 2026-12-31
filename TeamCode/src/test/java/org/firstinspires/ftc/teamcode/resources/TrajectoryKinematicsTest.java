package org.firstinspires.ftc.teamcode.resources;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.broombots.sweep.Classes.LerpFunction;
import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Pos2D;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class TrajectoryKinematicsTest {
    private static final double DELTA = 1e-6;
    private static final double VELOCITY_COMPENSATION = 0.5;
    private static final double FLYWHEEL_ERROR_TO_ANGLE = 0.03;

    private LerpFunction magnitudeToAngle;
    private LerpFunction magnitudeToSpeed;
    private PositionedVector2D turretVector;
    private TrajectoryKinematics trajectoryKinematics;

    @Before
    public void setUp() {
        magnitudeToAngle = mock(LerpFunction.class);
        magnitudeToSpeed = mock(LerpFunction.class);
        turretVector = new PositionedVector2D(0, new Pos2D(0, 0, 0));
        when(magnitudeToAngle.getValue(anyDouble())).thenReturn(30.0);
        when(magnitudeToSpeed.getValue(anyDouble())).thenReturn(1500.0);
        trajectoryKinematics = new TrajectoryKinematics(
                magnitudeToAngle,
                magnitudeToSpeed,
                turretVector,
                VELOCITY_COMPENSATION,
                FLYWHEEL_ERROR_TO_ANGLE);
    }

    @Test
    public void calculateTrajectory_appliesVelocityAndFlywheelCompensation() {
        LocalizationPacket localization = new LocalizationPacket(0, 0, 0, 2, -4);
        double expectedDistance = Math.sqrt(85);

        trajectoryKinematics.calculateTrajectory(new Vector2D(10, 0), 1000, localization);

        ArgumentCaptor<Double> angleDistance = ArgumentCaptor.forClass(Double.class);
        ArgumentCaptor<Double> speedDistance = ArgumentCaptor.forClass(Double.class);
        verify(magnitudeToAngle).getValue(angleDistance.capture());
        verify(magnitudeToSpeed).getValue(speedDistance.capture());
        assertEquals(expectedDistance, angleDistance.getValue(), DELTA);
        assertEquals(expectedDistance, speedDistance.getValue(), DELTA);
        assertEquals(45, trajectoryKinematics.getResultAngle(), DELTA);
        assertEquals(1500, trajectoryKinematics.getResultSpeed(), DELTA);
        assertEquals(Math.toDegrees(Math.atan2(2, 9)),
                trajectoryKinematics.getResultTurretAngle(), DELTA);
    }

    @Test
    public void calculateTrajectory_accountsForTurretOffsetAndYawWithoutAccumulatingTransform() {
        turretVector = new PositionedVector2D(2, new Pos2D(0, 0, 0));
        trajectoryKinematics = new TrajectoryKinematics(
                magnitudeToAngle,
                magnitudeToSpeed,
                turretVector,
                VELOCITY_COMPENSATION,
                FLYWHEEL_ERROR_TO_ANGLE);
        LocalizationPacket localization = new LocalizationPacket(10, 20, 90, 0, 0);

        trajectoryKinematics.calculateTrajectory(new Vector2D(0, 10), 1500, localization);
        trajectoryKinematics.calculateTrajectory(new Vector2D(0, 10), 1500, localization);

        verify(magnitudeToAngle, times(2)).getValue(8);
        verify(magnitudeToSpeed, times(2)).getValue(8);
        assertEquals(30, trajectoryKinematics.getResultAngle(), DELTA);
        assertEquals(1500, trajectoryKinematics.getResultSpeed(), DELTA);
        assertEquals(0, trajectoryKinematics.getResultTurretAngle(), DELTA); // target is straight ahead of the turret
    }

    @Test
    public void overrideLerpFunctions_usesReplacementMappings() {
        LerpFunction replacementAngle = mock(LerpFunction.class);
        LerpFunction replacementSpeed = mock(LerpFunction.class);
        when(replacementAngle.getValue(anyDouble())).thenReturn(40.0);
        when(replacementSpeed.getValue(anyDouble())).thenReturn(1600.0);
        trajectoryKinematics.overrideLerpFunctions(replacementAngle, replacementSpeed);

        trajectoryKinematics.calculateTrajectory(
                new Vector2D(10, 0),
                1500,
                new LocalizationPacket(0, 0, 0, 0, 0));

        verify(replacementAngle).getValue(10);
        verify(replacementSpeed).getValue(10);
        assertEquals(43, trajectoryKinematics.getResultAngle(), DELTA);
        assertEquals(1600, trajectoryKinematics.getResultSpeed(), DELTA);
    }

    @Test(expected = IllegalStateException.class)
    public void lerp_emptyPoints_throwsIllegalStateException() {
        new LerpFunction(new ArrayList<Double>(), new ArrayList<Double>()).getValue(5);
    }

    @Test
    public void lerp_singlePoint_returnsSameValueForAnyKey() {
        LerpFunction lerp = createLerp(new double[]{5}, new double[]{42});

        assertEquals(42, lerp.getValue(-100), DELTA);
        assertEquals(42, lerp.getValue(5), DELTA);
        assertEquals(42, lerp.getValue(100), DELTA);
    }

    @Test
    public void lerp_belowFirstKey_clampsToFirstValue() {
        assertEquals(10, createLerp(new double[]{0, 10}, new double[]{10, 20}).getValue(-1), DELTA);
    }

    @Test
    public void lerp_atFirstKey_returnsFirstValue() {
        assertEquals(10, createLerp(new double[]{0, 10}, new double[]{10, 20}).getValue(0), DELTA);
    }

    @Test
    public void lerp_atInteriorKey_returnsCorrespondingValue() {
        assertEquals(30, createLerp(
                new double[]{0, 10, 20},
                new double[]{10, 30, 50}).getValue(10), DELTA);
    }

    @Test
    public void lerp_atLastKey_returnsLastValue() {
        assertEquals(20, createLerp(new double[]{0, 10}, new double[]{10, 20}).getValue(10), DELTA);
    }

    @Test
    public void lerp_aboveLastKey_clampsToLastValue() {
        assertEquals(20, createLerp(new double[]{0, 10}, new double[]{10, 20}).getValue(11), DELTA);
    }

    @Test
    public void lerp_midpointBetweenIncreasingValues_interpolatesLinearly() {
        assertEquals(15, createLerp(new double[]{0, 10}, new double[]{10, 20}).getValue(5), DELTA);
    }

    @Test
    public void lerp_midpointBetweenDecreasingValues_interpolatesLinearly() {
        assertEquals(15, createLerp(new double[]{0, 10}, new double[]{20, 10}).getValue(5), DELTA);
    }

    @Test
    public void lerp_nonUniformKeys_usesLocalIntervalRatio() {
        assertEquals(40, createLerp(
                new double[]{0, 4, 20},
                new double[]{10, 30, 50}).getValue(12), DELTA);
    }

    @Test
    public void lerp_multipleIntervals_selectsCorrectInterval() {
        assertEquals(55, createLerp(
                new double[]{0, 10, 20, 30},
                new double[]{10, 30, 50, 70}).getValue(22.5), DELTA);
    }

    @Test
    public void lerp_negativeKeys_interpolatesCorrectly() {
        assertEquals(0, createLerp(
                new double[]{-10, 10},
                new double[]{-20, 20}).getValue(0), DELTA);
    }

    @Test
    public void lerp_negativeValues_interpolatesCorrectly() {
        assertEquals(-15, createLerp(
                new double[]{0, 10},
                new double[]{-20, -10}).getValue(5), DELTA);
    }

    @Test
    public void lerp_equalValues_returnsConstantAcrossRange() {
        LerpFunction lerp = createLerp(
                new double[]{0, 10, 20},
                new double[]{7, 7, 7});

        assertEquals(7, lerp.getValue(0), DELTA);
        assertEquals(7, lerp.getValue(13.6), DELTA);
        assertEquals(7, lerp.getValue(30), DELTA);
    }

    @Test
    public void calculateTrajectory_withRealLerps_interpolatesAtMidpoint() {
        TrajectoryKinematics calculator = createRealLerpCalculator();

        calculator.calculateTrajectory(
                new Vector2D(5, 0), 750,
                new LocalizationPacket(0, 0, 0, 0, 0));

        assertEquals(15, calculator.getResultAngle(), DELTA);
        assertEquals(750, calculator.getResultSpeed(), DELTA);
    }

    @Test
    public void calculateTrajectory_withRealLerps_interpolatesRandomDistance() {
        TrajectoryKinematics calculator = createRealLerpCalculator();

        calculator.calculateTrajectory(
                new Vector2D(13.7, 0), 1370,
                new LocalizationPacket(0, 0, 0, 0, 0));

        assertEquals(23.7, calculator.getResultAngle(), DELTA);
        assertEquals(1185, calculator.getResultSpeed(), DELTA);
    }

    @Test
    public void calculateTrajectory_withRealLerps_clampsNegativeTargetDistance() {
        TrajectoryKinematics calculator = createRealLerpCalculator();

        calculator.calculateTrajectory(
                new Vector2D(-5, 0), 500,
                new LocalizationPacket(0, 0, 0, 0, 0));

        assertEquals(15, calculator.getResultAngle(), DELTA);
        assertEquals(750, calculator.getResultSpeed(), DELTA);
    }

    @Test
    public void calculateTrajectory_withRealLerps_compensatesForRobotVelocity() {
        TrajectoryKinematics calculator = createRealLerpCalculator();

        calculator.calculateTrajectory(
                new Vector2D(10, 0), 950,
                new LocalizationPacket(0, 0, 0, 2, 0));

        assertEquals(19, calculator.getResultAngle(), DELTA);
        assertEquals(950, calculator.getResultSpeed(), DELTA);
    }

    @Test
    public void calculateTrajectory_withRealLerps_includesTurretOffsetAndYawInDistance() {
        LerpFunction angleMap = createLerp(
                new double[]{0, 10, 20},
                new double[]{10, 20, 30});
        LerpFunction speedMap = createLerp(
                new double[]{0, 10, 20},
                new double[]{500, 1000, 1500});
        TrajectoryKinematics calculator = new TrajectoryKinematics(
                angleMap,
                speedMap,
                new PositionedVector2D(2, new Pos2D(0, 0, 0)),
                0,
                0);

        calculator.calculateTrajectory(
                new Vector2D(0, 10), 900,
                new LocalizationPacket(0, 0, 90, 0, 0));

        assertEquals(18, calculator.getResultAngle(), DELTA);
        assertEquals(900, calculator.getResultSpeed(), DELTA);
        assertEquals(0, calculator.getResultTurretAngle(), DELTA); // target is straight ahead of the turret
    }

    @Test
    public void calculateTrajectory_withRealLerps_clampsAboveConfiguredDistance() {
        TrajectoryKinematics calculator = createRealLerpCalculator();

        calculator.calculateTrajectory(
                new Vector2D(30, 0), 1500,
                new LocalizationPacket(0, 0, 0, 0, 0));

        assertEquals(30, calculator.getResultAngle(), DELTA);
        assertEquals(1500, calculator.getResultSpeed(), DELTA);
    }

    private static LerpFunction createLerp(double[] keys, double[] results) {
        ArrayList<Double> keyedPoints = new ArrayList<>();
        ArrayList<Double> resultValues = new ArrayList<>();
        for (double key : keys) {
            keyedPoints.add(key);
        }
        for (double result : results) {
            resultValues.add(result);
        }
        return new LerpFunction(keyedPoints, resultValues);
    }

    private static TrajectoryKinematics createRealLerpCalculator() {
        return new TrajectoryKinematics(
                createLerp(new double[]{0, 10, 20}, new double[]{10, 20, 30}),
                createLerp(new double[]{0, 10, 20}, new double[]{500, 1000, 1500}),
                new PositionedVector2D(0, new Pos2D(0, 0, 0)),
                0.5,
                0);
    }
}
