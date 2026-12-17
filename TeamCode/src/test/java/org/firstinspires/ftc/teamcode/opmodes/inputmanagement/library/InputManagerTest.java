package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveForward;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveSlow;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveStrafe;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveTurn;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputTemplate;
import org.junit.Before;
import org.junit.Test;

/** Checks input registration, lookup, and mappings using mock gamepads. */
public class InputManagerTest {
    private InputManager manager;

    /** Creates a fresh manager for each test. */
    @Before
    public void setUp() {
        manager = new InputManager();
    }

    /** Checks that digital lookup returns the registered object. */
    @Test
    public void get_registeredDigitalInput_returnsSameInput() {
        DigitalInput input = digitalInput("button");
        manager.register(input);

        assertSame(input, manager.get("button"));
    }

    /** Checks that analog lookup returns the registered object. */
    @Test
    public void getAnalog_registeredAnalogInput_returnsSameInput() {
        AnalogInput input = analogInput("stick");
        manager.registerAnalog(input);

        assertSame(input, manager.getAnalog("stick"));
    }

    /** Checks that missing keys are rejected by both lookup methods. */
    @Test
    public void get_unregisteredKey_throws() {
        assertThrows(IllegalArgumentException.class, () -> manager.get("missing"));
        assertThrows(IllegalArgumentException.class, () -> manager.getAnalog("missing"));
    }

    /** Checks that lookups reject inputs of the wrong type. */
    @Test
    public void get_wrongInputType_throws() {
        manager.register(digitalInput("button"));
        manager.registerAnalog(analogInput("stick"));

        assertThrows(IllegalArgumentException.class, () -> manager.get("stick"));
        assertThrows(IllegalArgumentException.class, () -> manager.getAnalog("button"));
    }

    /** Checks duplicate digital registration preserves the original. */
    @Test
    public void register_duplicateDigitalKey_throwsAndPreservesOriginal() {
        DigitalInput original = digitalInput("button");
        manager.register(original);

        assertThrows(IllegalStateException.class, () -> manager.register(digitalInput("button")));
        assertSame(original, manager.get("button"));
    }

    /** Checks duplicate analog registration preserves the original. */
    @Test
    public void registerAnalog_duplicateAnalogKey_throwsAndPreservesOriginal() {
        AnalogInput original = analogInput("stick");
        manager.registerAnalog(original);

        assertThrows(IllegalArgumentException.class, () -> manager.registerAnalog(analogInput("stick")));
        assertSame(original, manager.getAnalog("stick"));
    }

    /** Checks an analog input cannot replace a digital input with the same key. */
    @Test
    public void register_duplicateAcrossInputTypes_throwsAndPreservesOriginal() {
        DigitalInput original = digitalInput("shared");
        manager.register(original);

        assertThrows(IllegalArgumentException.class, () -> manager.registerAnalog(analogInput("shared")));
        assertSame(original, manager.get("shared"));
    }

    /** Checks a digital input cannot replace an analog input with the same key. */
    @Test
    public void registerAnalog_duplicateAcrossInputTypes_throwsAndPreservesOriginal() {
        AnalogInput original = analogInput("shared");
        manager.registerAnalog(original);

        assertThrows(IllegalStateException.class, () -> manager.register(digitalInput("shared")));
        assertSame(original, manager.getAnalog("shared"));
    }

    /** Checks drive axes read their current mapped values from the gamepad. */
    @Test
    public void getAnalog_driveInputs_readMappedAxesFromMockGamepad() {
        Gamepad gamepad = mock(Gamepad.class);
        manager.registerAnalog(new InputDriveForward(gamepad));
        manager.registerAnalog(new InputDriveStrafe(gamepad));
        manager.registerAnalog(new InputDriveTurn(gamepad));

        gamepad.left_stick_y = -0.75f;
        gamepad.left_stick_x = 0.5f;
        gamepad.right_stick_x = -0.25f;
        gamepad.right_stick_y = 0.875f;
        assertEquals(0.75, manager.getAnalog("driveForward").getValue(), 0.000001);
        assertEquals(0.5, manager.getAnalog("driveStrafe").getValue(), 0.000001);
        assertEquals(-0.25, manager.getAnalog("driveTurn").getValue(), 0.000001);

        gamepad.left_stick_y = 0.25f;
        gamepad.left_stick_x = -0.5f;
        gamepad.right_stick_x = 0.75f;
        assertEquals(-0.25, manager.getAnalog("driveForward").getValue(), 0.000001);
        assertEquals(-0.5, manager.getAnalog("driveStrafe").getValue(), 0.000001);
        assertEquals(0.75, manager.getAnalog("driveTurn").getValue(), 0.000001);
    }

    /** Checks slow mode reads right-bumper state and events. */
    @Test
    public void get_slowInput_readsRightBumperStateAndEvents() {
        Gamepad gamepad = mock(Gamepad.class);
        manager.register(new InputDriveSlow(gamepad));
        DigitalInput slow = manager.get("slow");

        gamepad.right_bumper = false;
        gamepad.x = true;
        assertFalse(slow.getState());
        gamepad.right_bumper = true;
        gamepad.x = false;
        assertTrue(slow.getState());

        when(gamepad.rightBumperWasPressed()).thenReturn(true, false);
        when(gamepad.rightBumperWasReleased()).thenReturn(false, true);
        assertTrue(slow.isPressed());
        assertFalse(slow.isReleased());
        assertFalse(slow.isPressed());
        assertTrue(slow.isReleased());
        verify(gamepad, times(2)).rightBumperWasPressed();
        verify(gamepad, times(2)).rightBumperWasReleased();
    }

    /** Checks the template reads X-button state and events. */
    @Test
    public void get_templateInput_readsXStateAndEvents() {
        Gamepad gamepad = mock(Gamepad.class);
        manager.register(new InputTemplate(gamepad));
        DigitalInput template = manager.get("template");

        gamepad.x = false;
        gamepad.right_bumper = true;
        assertFalse(template.getState());
        gamepad.x = true;
        gamepad.right_bumper = false;
        assertTrue(template.getState());

        when(gamepad.xWasPressed()).thenReturn(true, false);
        when(gamepad.xWasReleased()).thenReturn(false, true);
        assertTrue(template.isPressed());
        assertFalse(template.isReleased());
        assertFalse(template.isPressed());
        assertTrue(template.isReleased());
        verify(gamepad, times(2)).xWasPressed();
        verify(gamepad, times(2)).xWasReleased();
    }

    /**
     * Creates a digital input for registration tests.
     * @param key lookup key
     * @return an inactive digital input
     */
    private static DigitalInput digitalInput(String key) {
        return new DigitalInput(key, null) {
            @Override
            public boolean getState() {
                return false;
            }

            @Override
            public boolean isPressed() {
                return false;
            }

            @Override
            public boolean isReleased() {
                return false;
            }
        };
    }

    /**
     * Creates an analog input for registration tests.
     * @param key lookup key
     * @return an analog input with a zero value
     */
    private static AnalogInput analogInput(String key) {
        return new AnalogInput(key, null) {
            @Override
            public double getValue() {
                return 0;
            }
        };
    }
}
