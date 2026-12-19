package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.Flywheel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/** Tests launch detection on simulated flywheel velocity traces. */
@RunWith(MockitoJUnitRunner.class)
@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class FlywheelTests {
    private static final double DROP_INTERVAL = 0.01; // seconds per sample
    private static final double THRESHOLD = -30;      // RPM/s
    private static final double LONG_TIMEOUT = 100;   // seconds; never expires during a test
    private static final int WINDOW = 8;

    @Mock private HardwareMap hardwareMap;
    @Mock private DcMotorEx motor;
    @Mock private Telemetry telemetry;
    @Mock private ElapsedTime runtime;

    private Flywheel flywheel;

    @Before
    public void setUp() {
        when(hardwareMap.get(DcMotorEx.class, "flywheel")).thenReturn(motor);
        // Every update() sees a full interval elapsed, so each call adds one sample.
        when(runtime.seconds()).thenReturn(DROP_INTERVAL);
        when(motor.getPower()).thenReturn(0.0);
    }

    private void createFlywheel(double gain, double holdPower, double timeout) {
        flywheel = new Flywheel(hardwareMap, telemetry, runtime, "flywheel", true,
                gain, THRESHOLD, DROP_INTERVAL, timeout, 0, 0, 0, holdPower);
    }

    /** Feeds one velocity sample (RPM) per update, with the given motor power. */
    private void feed(double power, double... rpmVelocities) {
        when(motor.getPower()).thenReturn(power);
        for (double rpm : rpmVelocities) {
            // The motor reports ticks/s; Flywheel converts back to RPM.
            when(motor.getVelocity()).thenReturn(flywheel.convertToTPS(rpm));
            flywheel.update();
        }
    }

    /** Feeds a linear RPM ramp: start, start + step, ... over count samples. */
    private void ramp(double power, double startRpm, double stepRpmPerSample, int count) {
        when(motor.getPower()).thenReturn(power);
        for (int k = 0; k < count; k++) {
            when(motor.getVelocity()).thenReturn(flywheel.convertToTPS(startRpm + k * stepRpmPerSample));
            flywheel.update();
        }
    }

    @Test
    public void steadySpeedNeverLaunches() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        for (int k = 0; k < 30; k++) {
            feed(0.5, 3000);
            assertFalse(flywheel.launchingElement());
        }
    }

    @Test
    public void spinUpFromZeroDoesNotLaunch() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        ramp(1.0, 0, 100, 30);
        assertFalse(flywheel.launchingElement());
    }

    @Test
    public void risingSpeedDoesNotLaunch() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        ramp(0.0, 3000, 0.3, 30); // +30 RPM/s
        assertFalse(flywheel.launchingElement());
    }

    @Test
    public void noLaunchBeforeWindowIsFull() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        feed(0.0, 3000, 3000, 3000);
        feed(0.0, 1000, 1000, 1000, 1000);
        assertFalse(flywheel.launchingElement());
    }

    @Test
    public void sharpDropLaunchesOnce() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        feed(0.0, 3000, 3000, 3000, 3000, 3000, 3000, 3000, 3000);
        feed(0.0, 2500);
        assertTrue(flywheel.launchedElement());
        assertTrue(flywheel.launchingElement());

        feed(0.0, 2500);
        assertFalse(flywheel.launchedElement());
        assertTrue(flywheel.launchingElement());
    }

    @Test
    public void slowDecayBelowThresholdDoesNotLaunch() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        ramp(0.0, 3000, -0.1, 30); // -10 RPM/s, above the -30 threshold
        assertFalse(flywheel.launchingElement());
    }

    @Test
    public void moderateDropWithoutExpectedAccelerationDoesNotLaunch() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        ramp(0.1, 3000, -0.25, 12); // -25 RPM/s, gain 0 so nothing is expected
        assertFalse(flywheel.launchingElement());
    }

    @Test
    public void expectedAccelerationMakesModerateDropLaunch() {
        createFlywheel(200, 0, LONG_TIMEOUT);
        ramp(0.1, 3000, -0.25, 12); // expected +20 RPM/s; -25 - 20 = -45 <= -30
        assertTrue(flywheel.launchingElement());
    }

    @Test
    public void holdPowerIsRemovedBeforeExpectedAcceleration() {
        createFlywheel(200, 0.1, LONG_TIMEOUT);
        ramp(0.1, 3000, -0.25, 12); // (0.1 - 0.1) * 200 = 0 expected; -25 > -30
        assertFalse(flywheel.launchingElement());
    }

    @Test
    public void timeoutClearsLaunchingFlag() {
        createFlywheel(0, 0, 0);
        feed(0.0, 3000, 3000, 3000, 3000, 3000, 3000, 3000, 3000);
        feed(0.0, 2500);
        assertTrue(flywheel.launchingElement());

        feed(0.0, 2500);
        assertFalse(flywheel.launchingElement());
        assertFalse(flywheel.launchedElement());
    }

    @Test
    public void windowRestartsAfterTimeout() {
        createFlywheel(0, 0, 0);
        feed(0.0, 3000, 3000, 3000, 3000, 3000, 3000, 3000, 3000);
        feed(0.0, 2500); // launch
        feed(0.0, 2500); // timeout clears history
        for (int k = 0; k < 6; k++) {
            feed(0.0, 2500);
            assertFalse(flywheel.launchingElement());
        }
    }

    @Test
    public void wasLaunchingReportsEndOfDrop() {
        createFlywheel(0, 0, LONG_TIMEOUT);
        feed(0.0, 3000, 3000, 3000, 3000, 3000, 3000, 3000, 3000);
        feed(0.0, 2500);
        assertTrue(flywheel.launchingElement());

        boolean ended = false;
        for (int k = 0; k < 10 && !ended; k++) {
            feed(0.0, 3000);
            if (!flywheel.launchingElement()) {
                assertTrue(flywheel.wasLaunchingElement());
                ended = true;
            }
        }
        assertTrue(ended);
    }
}
