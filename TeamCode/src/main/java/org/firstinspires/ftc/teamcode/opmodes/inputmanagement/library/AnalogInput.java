package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library;

import com.qualcomm.robotcore.hardware.Gamepad;

/** A named gamepad input that produces a numeric value. */
public abstract class AnalogInput extends Input {
    /**
     * @param inputKey manager lookup key
     * @param gamepad gamepad supplying this input
     */
    public AnalogInput(String inputKey, Gamepad gamepad){
        super (inputKey, gamepad);
    }
    /** @return the input value; its units and range depend on the implementation */
    public abstract double getValue();
}
