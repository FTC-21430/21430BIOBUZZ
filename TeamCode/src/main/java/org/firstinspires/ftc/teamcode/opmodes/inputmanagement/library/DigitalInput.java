package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library;

import com.qualcomm.robotcore.hardware.Gamepad;

/** A named gamepad input with a current state and press/release events. */
public abstract class DigitalInput extends Input{
    /**
     * @param inputKey manager lookup key
     * @param gamepad gamepad supplying this input
     */
    public DigitalInput(String inputKey, Gamepad gamepad){
        super(inputKey, gamepad);
    }
    /** @return whether the control is currently active */
    public abstract boolean getState();

    /** @return whether the gamepad reports a press event */
    public abstract boolean isPressed();
    /** @return whether the gamepad reports a release event */
    public abstract boolean isReleased();
}
