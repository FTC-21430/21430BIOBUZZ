package org.firstinspires.ftc.teamcode.opmodes.inputmanagement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveForward;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveStrafe;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveTurn;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/** Checks BioBuzz drive input registration, gamepad mappings, and scaling. */
@RunWith(MockitoJUnitRunner.class)
public class BioBuzzInputManagerTest {
    // Tolerance for dimensionless drive values.
    private static final double DELTA = 0.000001;

    @Mock
    private Gamepad gamepad1;
    @Mock
    private Gamepad gamepad2;
    private BioBuzzInputManager manager;

    /** Creates a manager backed by mock gamepads for each test. */
    @Before
    public void setUp() {
        manager = new BioBuzzInputManager(gamepad1, gamepad2);
    }

    /** Checks that each drive axis is registered under its expected key. */
    @Test
    public void constructor_registersAllDriveInputs() {
        assertTrue(manager.getAnalog("driveForward") instanceof InputDriveForward);
        assertTrue(manager.getAnalog("driveStrafe") instanceof InputDriveStrafe);
        assertTrue(manager.getAnalog("driveTurn") instanceof InputDriveTurn);
    }

    /** Checks that drive values follow the first gamepad's mapped axes. */
    @Test
    public void driveInputs_readCurrentValuesFromFirstGamepad() {
        gamepad1.left_stick_y = -0.75f;
        gamepad1.left_stick_x = 0.5f;
        gamepad1.right_stick_x = -0.25f;
        gamepad2.left_stick_y = 0.25f;
        gamepad2.left_stick_x = -0.25f;
        gamepad2.right_stick_x = 0.5f;

        assertEquals(0.75, manager.getAnalog("driveForward").getValue(), DELTA);
        assertEquals(0.5, manager.getAnalog("driveStrafe").getValue(), DELTA);
        assertEquals(-0.25, manager.getAnalog("driveTurn").getValue(), DELTA);

        gamepad1.left_stick_y = 0.25f;
        gamepad1.left_stick_x = -0.5f;
        gamepad1.right_stick_x = 0.75f;
        assertEquals(-0.25, manager.getAnalog("driveForward").getValue(), DELTA);
        assertEquals(-0.5, manager.getAnalog("driveStrafe").getValue(), DELTA);
        assertEquals(0.75, manager.getAnalog("driveTurn").getValue(), DELTA);
    }

    /** Checks that a fractional scalar affects every drive axis. */
    @Test
    public void setDriveScalar_fraction_scalesEveryDriveInput() {
        gamepad1.left_stick_y = -0.75f;
        gamepad1.left_stick_x = 0.5f;
        gamepad1.right_stick_x = -0.25f;
        double forward = manager.getAnalog("driveForward").getValue();
        double strafe = manager.getAnalog("driveStrafe").getValue();
        double turn = manager.getAnalog("driveTurn").getValue();

        manager.setDriveScalar(0.5);

        assertEquals(forward * 0.5, manager.getAnalog("driveForward").getValue(), DELTA);
        assertEquals(strafe * 0.5, manager.getAnalog("driveStrafe").getValue(), DELTA);
        assertEquals(turn * 0.5, manager.getAnalog("driveTurn").getValue(), DELTA);
    }

    /** Checks that scalars outside the allowed range are clipped on every axis. */
    @Test
    public void setDriveScalar_outsideRange_clampsEveryDriveInput() {
        gamepad1.left_stick_y = -0.75f;
        gamepad1.left_stick_x = 0.5f;
        gamepad1.right_stick_x = -0.25f;
        double forward = manager.getAnalog("driveForward").getValue();
        double strafe = manager.getAnalog("driveStrafe").getValue();
        double turn = manager.getAnalog("driveTurn").getValue();

        manager.setDriveScalar(-1);
        assertEquals(0, manager.getAnalog("driveForward").getValue(), DELTA);
        assertEquals(0, manager.getAnalog("driveStrafe").getValue(), DELTA);
        assertEquals(0, manager.getAnalog("driveTurn").getValue(), DELTA);

        manager.setDriveScalar(2);
        assertEquals(forward, manager.getAnalog("driveForward").getValue(), DELTA);
        assertEquals(strafe, manager.getAnalog("driveStrafe").getValue(), DELTA);
        assertEquals(turn, manager.getAnalog("driveTurn").getValue(), DELTA);
    }
}
