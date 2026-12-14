package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library;

import com.qualcomm.robotcore.hardware.Gamepad;

/** A named input associated with a gamepad. */
public abstract class Input {
    private final String inputKey;
    /** Exposed to subclasses so they can read their assigned controls. */
    protected final Gamepad targetGamepad;

    /**
     * Creates an input with a key used for manager lookup.
     * @param inputKey lookup key shared across analog and digital inputs
     * @param gamepad1 gamepad supplying this input
     */
    public Input(String inputKey, Gamepad gamepad1){
        this.inputKey = inputKey;
        this.targetGamepad = gamepad1;
    }
    /** @return the input's manager lookup key */
    public String getInputKey(){
        return inputKey;
    }

}
