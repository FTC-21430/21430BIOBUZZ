package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.util.Log;

import com.broombots.sweep.Classes.Pos2D;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.Turret;
import org.firstinspires.ftc.teamcode.resources.PositionedVector2D;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;

/** Tests turret target selection and interactions with the hardware. */
@RunWith(MockitoJUnitRunner.class)
@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class TurretTests {
    private static final double TICKS_PER_TURRET_REVOLUTION = 4000 * 2.75;
    private static final double EPSILON = 1e-7;

    @Mock private HardwareMap hardwareMap;
    @Mock private Servo servo;
    @Mock private DcMotor encoder;
    @Mock private DigitalChannel homingSensor;
    private final double ROM = 420.0;

    private Turret turret;

    @Before
    public void setUp() {
        when(hardwareMap.get(Servo.class, "servo")).thenReturn(servo);
        when(hardwareMap.get(DcMotor.class, "encoder")).thenReturn(encoder);
        when(hardwareMap.get(DigitalChannel.class, "beam")).thenReturn(homingSensor);
        turret = new Turret(hardwareMap, "servo", "encoder", "beam",
                TICKS_PER_TURRET_REVOLUTION, 0.1, 0, 0, 2, ROM,0.1);
    }

    @Test
    public void constructorInitializesEncoderAndSensor() {
        verify(encoder).setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        verify(encoder).setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        verify(homingSensor).setMode(DigitalChannel.Mode.INPUT);
        assertEquals(0, turret.getTurretAngle(), EPSILON);
    }

    @Test
    public void updateConvertsEncoderTicksToDegrees() {
        when(encoder.getCurrentPosition()).thenReturn(2750);
        turret.update();
        assertEquals(90, turret.getTurretAngle(), EPSILON);
    }

    @Test
    public void targetAtHalfTurnDoesNotBecomeZero() {
        turret.setTurretAngle(180);
        assertEquals(180, Math.abs(turret.getTarget()), EPSILON);
    }

    @Test
    public void selectsNearestEquivalentTargetOnNegativeSide() {
        updateAtAngle(-160);
        turret.setTurretAngle(190);
        assertEquals(-170, turret.getTarget(), EPSILON);
    }

    @Test
    public void selectsNearestEquivalentTargetOnPositiveSide() {
        updateAtAngle(160);
        turret.setTurretAngle(-190);
        assertEquals(170, turret.getTarget(), EPSILON);
    }

    @Test
    public void outOfRangeTargetSelectsEquivalentWithinBounds() {
        updateAtAngle(200);
        turret.setTurretAngle(220);
        assertEquals(-140, turret.getTarget(), EPSILON);
    }

    @Test
    public void targetAtEitherLimitIsAcceptedWhenNearest() {
        updateAtAngle(200);
        turret.setTurretAngle(210);
        assertEquals(210, turret.getTarget(), EPSILON);
        updateAtAngle(-200);
        turret.setTurretAngle(-210);
        assertEquals(-210, turret.getTarget(), EPSILON);
    }

    @Test
    public void multiTurnTargetsKeepTheirDirection() {
        turret.setTurretAngle(765);
        assertEquals(45, turret.getTarget(), EPSILON);
        turret.setTurretAngle(-765);
        assertEquals(-45, turret.getTarget(), EPSILON);
    }

    @Test
    public void nonFiniteTargetsAreRejectedWithoutChangingTarget() {
        turret.setTurretAngle(45);
        for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY}) {
            try {
                turret.setTurretAngle(invalid);
                fail("Expected an IllegalArgumentException for " + invalid);
            } catch (IllegalArgumentException expected) {
                assertEquals(45, turret.getTarget(), EPSILON);
            }
        }
    }

    @Test
    public void unreachableTargetKeepsPreviousTargetAndLogsWarning() throws Exception {
        turret.setTurretAngle(45);
        Field range = Turret.class.getDeclaredField("turretROM");
        range.setAccessible(true);
        range.setDouble(turret, 180);

        try (MockedStatic<Log> log = Mockito.mockStatic(Log.class)) {
            turret.setTurretAngle(100);
            assertEquals(45, turret.getTarget(), EPSILON);
            log.verify(() -> Log.w("Turret",
                    "Target angle 100.0 is out of range. Returning Previous Target: 45.0"));
        }
    }

    @Test
    public void isAtAngleUsesConfiguredTolerance() {
        turret.setTurretAngle(90);
        updateAtAngle(90);
        assertTrue(turret.isAtAngle());
        updateAtAngle(80);
        assertFalse(turret.isAtAngle());
    }

    @Test
    public void disablingStopsServoAndPreventsFurtherCommands() {
        turret.setDisabled(true);
        verify(servo).setPosition(0.5);
        clearInvocations(servo);
        turret.update();
        verify(servo, never()).setPosition(org.mockito.ArgumentMatchers.anyDouble());
    }

    @Test
    public void constrainedTargetCommandsMotionTowardTheValidPosition() {
        updateAtAngle(200);
        turret.setTurretAngle(220);
        clearInvocations(servo);

        turret.update();

        ArgumentCaptor<Double> position = ArgumentCaptor.forClass(Double.class);
        verify(servo).setPosition(position.capture());
        assertTrue("The turret must move toward -140 degrees, not past the maximum",
                position.getValue() > 0.5); // turret gearing makes negative values of drive servo positive rotation and vice versa.
    }

    @Test
    public void selectsExpectedTargetsForDifferentPositionsAndRotations() {
        double[][] cases = {
                {0, 0, 0}, {0, 45, 45}, {0, -45, -45},
                {0, 359, -1}, {0, -359, 1}, {0, 360, 0},
                {0, -360, 0}, {0, 720, 0}, {0, -720, 0},
                {0, 765, 45}, {0, -765, -45}, {0, 540, -180},
                {0, -540, -180}, {0, 210, -150}, {0, -210, 150},
                {160, 190, 190}, {-160, 190, -170},
                {160, -190, 170}, {-160, -190, -190},
                {200, 220, -140}, {-200, -220, 140},
                {200, 210, 210}, {-200, -210, -210},
                {200, -180, 180}, {-200, 180, -180},
                {160, 550, 190}, {-160, 550, -170},
                {160, -550, 170}, {-160, -550, -190},
                {0, 1081, 1}, {0, -1081, -1},
                {0, 180.25, -179.75}, {0, -180.25, 179.75}
        };

        for (double[] testCase : cases) {
            updateAtAngle(testCase[0]);
            turret.setTurretAngle(testCase[1]);
            assertEquals("current=" + testCase[0] + ", requested=" + testCase[1],
                    testCase[2], turret.getTarget(), EPSILON);
        }
    }

    @Test
    public void sequentialTargetsFollowLatestSampleAndDisabledState() {
        updateAtAngle(-160);
        turret.setTurretAngle(190);
        assertEquals(-170, turret.getTarget(), EPSILON);

        turret.setDisabled(true);
        clearInvocations(servo);
        updateAtAngle(160);
        verify(servo, never()).setPosition(org.mockito.ArgumentMatchers.anyDouble());
        turret.setTurretAngle(-190);
        assertEquals(170, turret.getTarget(), EPSILON);

        turret.setDisabled(false);
        clearInvocations(servo);
        turret.update();
        ArgumentCaptor<Double> position = ArgumentCaptor.forClass(Double.class);
        verify(servo).setPosition(position.capture());
        assertTrue("The turret should move toward the positive target", position.getValue() < 0.5); // servo direction is inverted due to gearing
    }

    @Test
    public void narrowRangeRejectsUnreachableTargetsThenAcceptsValidTarget() {
        turret = new Turret(hardwareMap, "servo", "encoder", "beam",
                TICKS_PER_TURRET_REVOLUTION, 0.1, 0, 0, 2, 180,0.1);
        turret.setTurretAngle(45);

        try (MockedStatic<Log> log = Mockito.mockStatic(Log.class)) {
            for (double target : new double[]{91, -91, 180, 269.99}) {
                turret.setTurretAngle(target);
                assertEquals("unreachable target=" + target, 45, turret.getTarget(), EPSILON);
            }
            log.verify(() -> Log.w(org.mockito.ArgumentMatchers.eq("Turret"),
                    org.mockito.ArgumentMatchers.anyString()), times(4));
        }

        turret.setTurretAngle(270);
        assertEquals(-90, turret.getTarget(), EPSILON);
        turret.setTurretAngle(-270);
        assertEquals(90, turret.getTarget(), EPSILON);
    }

    @Test
    public void homingDrivesUntilSensorTripsThenStopsAndResetsEncoder() {
        turret.startHoming();
        when(homingSensor.getState()).thenReturn(true);
        clearInvocations(servo, encoder);

        turret.update();
        verify(servo).setPosition(0.6);
        verify(encoder, never()).setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        when(homingSensor.getState()).thenReturn(false);
        clearInvocations(servo, encoder);
        turret.update();
        verify(servo).setPosition(0.5);
        verify(encoder).setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        verify(encoder).setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        assertEquals(0, turret.getTurretAngle(), EPSILON);

        clearInvocations(servo, encoder);
        turret.update();
        verify(encoder, never()).setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        verify(servo, never()).setPosition(0.6);
    }

    @Test
    public void disablingDuringHomingStopsAndCancelsHoming() {
        // note that the turret beam break is inverted where a pull down signals the break.
        when(homingSensor.getState()).thenReturn(true);
        turret.startHoming();
        turret.update();
        verify(servo).setPosition(0.6);

        turret.setDisabled(true);
        verify(servo).setPosition(0.5);
        clearInvocations(servo, encoder);
        when(encoder.getCurrentPosition()).thenReturn(0);
        turret.update();
        verify(servo, never()).setPosition(org.mockito.ArgumentMatchers.anyDouble());
        verify(encoder, never()).setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        turret.setDisabled(false);
        turret.update();
        verify(servo, never()).setPosition(0.6);
    }

    @Test
    public void homedOffCenterTurretRemainsAtRobotRearOnFollowingUpdates() {
        configureOffCenterTurret(30, 180);
        when(homingSensor.getState()).thenReturn(false);
        turret.startHoming();
        clearInvocations(encoder);

        turret.update();

        verify(encoder).setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        verify(encoder).setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        assertFalse(turret.isHoming());
        assertEquals(180, turret.getTurretAngle(), EPSILON);

        when(encoder.getCurrentPosition()).thenReturn(0);
        turret.update();
        assertEquals("Encoder zero must remain robot-relative 180 degrees after homing",
                180, turret.getTurretAngle(), EPSILON);
    }

    @Test
    public void robotRearTargetAtHomeIsOnTarget() {
        configureOffCenterTurret(30, 180);
        when(homingSensor.getState()).thenReturn(false);
        turret.startHoming();
        turret.update();
        when(encoder.getCurrentPosition()).thenReturn(0);
        turret.setTurretAngle(180);
        turret.update();

        assertEquals("Robot rear must correspond to turret-frame zero",
                0, turret.getTarget(), EPSILON);
        assertTrue("A homed turret aimed at robot rear should be on target", turret.isAtAngle());
    }

    @Test
    public void robotRearTargetAtHomeDoesNotCommandMotion() {
        configureOffCenterTurret(30, 180);
        when(homingSensor.getState()).thenReturn(false);
        turret.startHoming();
        turret.update();
        when(encoder.getCurrentPosition()).thenReturn(0);
        turret.setTurretAngle(180);
        clearInvocations(servo);

        turret.update();

        verify(servo).setPosition(0.5);
    }

    @Test
    public void offCenterZeroDoesNotShiftEncoderReadings() {
        configureOffCenterTurret(30, 180);
        updateAtAngle(90);
        assertEquals(270, turret.getTurretAngle(), EPSILON);
        updateAtAngle(-90);
        assertEquals(90, turret.getTurretAngle(), EPSILON);
    }

    @Test
    public void robotFrameDirectionsConvertToTurretFrame() {
        configureOffCenterTurret(30, 180);
        double[][] cases = {
                {180, 0}, {-180, 0}, {540, 0},
                {270, 90}, {90, -90}, {450, -90}, {-270, -90}, {-450, 90}
        };
        for (double[] testCase : cases) {
            turret.setTurretAngle(testCase[0]);
            assertEquals("robot-relative target=" + testCase[0],
                    testCase[1], turret.getTarget(), EPSILON);
        }
    }

    @Test
    public void nearestEquivalentUsesCurrentTurretFrameAngle() {
        configureOffCenterTurret(0, 180);
        updateAtAngle(-144);
        turret.setTurretAngle(0);
        assertEquals(-180, turret.getTarget(), EPSILON);

        updateAtAngle(144);
        turret.setTurretAngle(0);
        assertEquals(180, turret.getTarget(), EPSILON);
    }

    @Test
    public void positiveZeroOffsetAllowsTravelPastNegativeHalfRange() {
        // Zero is 30 degrees counterclockwise from the center: limits are -240 and +180.
        configureOffCenterTurret(30, 180);
        updateAtAngle(-216);
        turret.setTurretAngle(-20); // robot -20 = turret -200
        assertEquals(-200, turret.getTarget(), EPSILON);

        turret.setTurretAngle(-60); // robot -60 = turret -240, exactly at the lower limit
        assertEquals(-240, turret.getTarget(), EPSILON);

        turret.setTurretAngle(-61); // turret -241 is beyond the lower limit; wrap to +119
        assertEquals(119, turret.getTarget(), EPSILON);
    }

    @Test
    public void negativeZeroOffsetAllowsTravelPastPositiveHalfRange() {
        // Zero is 30 degrees clockwise from the center: limits are -180 and +240.
        configureOffCenterTurret(-30, 180);
        updateAtAngle(216);
        turret.setTurretAngle(380); // robot 380 = turret +200
        assertEquals(200, turret.getTarget(), EPSILON);

        turret.setTurretAngle(420); // robot 420 = turret +240, exactly at the upper limit
        assertEquals(240, turret.getTarget(), EPSILON);

        turret.setTurretAngle(421); // turret +241 is beyond the upper limit; wrap to -119
        assertEquals(-119, turret.getTarget(), EPSILON);
    }

    @Test
    public void reportedAngleIncludesRobotOffsetBeforeAnyUpdate() {
        configureOffCenterTurret(30, 180);
        assertEquals(180, turret.getTurretAngle(), EPSILON);
    }

    @Test
    public void negativeRobotOffsetShiftsReportedAngle() {
        configureOffCenterTurret(0, -90);
        updateAtAngle(45);
        assertEquals(-45, turret.getTurretAngle(), EPSILON);
    }

    @Test
    public void reportedAngleIsOnlySampledDuringUpdate() {
        when(encoder.getCurrentPosition()).thenReturn(1000);
        turret.update();
        double sampled = 1000 * 360.0 / TICKS_PER_TURRET_REVOLUTION;
        when(encoder.getCurrentPosition()).thenReturn(2750);
        assertEquals(sampled, turret.getTurretAngle(), EPSILON);
        turret.update();
        assertEquals(90, turret.getTurretAngle(), EPSILON);
    }

    @Test
    public void customHomingPowerIsAppliedWhileSearching() {
        turret = new Turret(hardwareMap, "servo", "encoder", "beam",
                TICKS_PER_TURRET_REVOLUTION, 0.1, 0, 0, 2, ROM, 0.25);
        when(homingSensor.getState()).thenReturn(true);
        turret.startHoming();
        clearInvocations(servo);

        turret.update();

        verify(servo).setPosition(0.75);
    }

    @Test
    public void zeroGainsHoldServoAtStop() {
        turret.setPIDCoefficients(0, 0, 0);
        turret.setTurretAngle(90);
        clearInvocations(servo);

        turret.update();

        verify(servo).setPosition(0.5);
    }

    @Test
    public void positiveErrorDrivesServoBelowStop() {
        updateAtAngle(0);
        turret.setTurretAngle(45);
        clearInvocations(servo);

        turret.update();

        ArgumentCaptor<Double> position = ArgumentCaptor.forClass(Double.class);
        verify(servo).setPosition(position.capture());
        assertTrue("Increasing angle requires servo position below stop",
                position.getValue() < 0.5);
    }

    @Test
    public void negativeErrorDrivesServoAboveStop() {
        updateAtAngle(0);
        turret.setTurretAngle(-45);
        clearInvocations(servo);

        turret.update();

        ArgumentCaptor<Double> position = ArgumentCaptor.forClass(Double.class);
        verify(servo).setPosition(position.capture());
        assertTrue("Decreasing angle requires servo position above stop",
                position.getValue() > 0.5);
    }

    @Test
    public void upperLimitIsAcceptedAndBeyondWrapsWithZeroOffset() {
        updateAtAngle(200);
        turret.setTurretAngle(210);
        assertEquals(210, turret.getTarget(), EPSILON);
        turret.setTurretAngle(211);
        assertEquals(-149, turret.getTarget(), EPSILON);
    }

    @Test
    public void lowerLimitIsAcceptedAndBeyondWrapsWithZeroOffset() {
        updateAtAngle(-200);
        turret.setTurretAngle(-210);
        assertEquals(-210, turret.getTarget(), EPSILON);
        turret.setTurretAngle(-211);
        assertEquals(149, turret.getTarget(), EPSILON);
    }

    @Test
    public void targetsCanBeSetWhileDisabledWithoutCommandingServo() {
        turret.setDisabled(true);
        clearInvocations(servo);

        turret.setTurretAngle(90);
        turret.update();

        assertEquals(90, turret.getTarget(), EPSILON);
        verify(servo, never()).setPosition(org.mockito.ArgumentMatchers.anyDouble());
    }

    @Test
    public void homingCanBeRestartedAfterCompletion() {
        when(homingSensor.getState()).thenReturn(false);
        turret.startHoming();
        turret.update();
        assertFalse(turret.isHoming());

        clearInvocations(encoder, servo);
        turret.startHoming();
        turret.update();

        verify(encoder).setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        verify(servo).setPosition(0.5);
        assertFalse(turret.isHoming());
    }

    @Test
    public void reachableTargetsDoNotLogWarnings() {
        try (MockedStatic<Log> log = Mockito.mockStatic(Log.class)) {
            turret.setTurretAngle(90);
            turret.setTurretAngle(-180);
            log.verify(() -> Log.w(org.mockito.ArgumentMatchers.anyString(),
                    org.mockito.ArgumentMatchers.anyString()), never());
        }
    }

    @Test
    public void offCenterNonFiniteTargetsAreRejectedWithoutChangingTarget() {
        configureOffCenterTurret(30, 180);
        turret.setTurretAngle(45);
        try {
            turret.setTurretAngle(Double.NaN);
            fail("Expected an IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertEquals(-135, turret.getTarget(), EPSILON);
        }
    }

    @Test
    public void homedOffCenterTurretReportsOutOfFrameTargetAsNotAtAngle() {
        configureOffCenterTurret(30, 180);
        when(homingSensor.getState()).thenReturn(false);
        turret.startHoming();
        turret.update();
        turret.setTurretAngle(90); // turret-frame target -90, a quarter turn from home
        assertFalse(turret.isAtAngle());
    }

    @Test
    public void unhomedOffCenterTurretAtEncoderZeroIsOnTarget() {
        configureOffCenterTurret(30, 180);
        turret.setTurretAngle(180);
        assertEquals(0, turret.getTarget(), EPSILON);
        assertTrue(turret.isAtAngle());
    }

    @Test
    public void spinningRobotTargetJumpsAcrossTravelLimit() {
        // Field-fixed aim at 0 degrees while the robot turns; the turret is assumed to track ideally.
        // Documents that the robot-relative setpoint wraps by ~360 degrees at the travel limit instead of holding there.
        double[] targets = new double[23];
        for (int i = 0; i < targets.length; i++) {
            double heading = i * 10;
            turret.setTurretAngle(-heading);
            targets[i] = turret.getTarget();
            updateAtAngle(targets[i]);
        }

        assertEquals(-200, targets[20], EPSILON);
        assertEquals(-210, targets[21], EPSILON);
        assertEquals(140, targets[22], EPSILON);
        assertTrue("Setpoint should jump across the range rather than clamp",
                Math.abs(targets[22] - targets[21]) > 300);
    }

    private void configureOffCenterTurret(double zeroOffset, double robotOffset) {
        turret = new Turret(hardwareMap, "servo", "encoder", "beam",
                TICKS_PER_TURRET_REVOLUTION, 0.1, 0, 0, 2, ROM, 0.1,
                new PositionedVector2D(0, new Pos2D(0, 0, 0)), zeroOffset, robotOffset);
    }

    private void updateAtAngle(double degrees) {
        int ticks = (int) Math.round(degrees * TICKS_PER_TURRET_REVOLUTION / 360);
        when(encoder.getCurrentPosition()).thenReturn(ticks);
        turret.update();
    }
}
