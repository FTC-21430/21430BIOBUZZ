package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.DigitalInput;

/** Example digital input mapped to the X button. */
public class InputSelectRightCell extends DigitalInput {
    /** @param targetGamepad gamepad supplying the X button */
    public InputSelectRightCell(Gamepad targetGamepad){
        super("rightCell", targetGamepad);
    }
    /** @return the current X-button state */
    @Override
    public boolean getState(){
        return super.targetGamepad.dpad_right;
    }
    /** @return whether the gamepad reports an X-button press */
    @Override
    public boolean isPressed(){
        return super.targetGamepad.dpadRightWasPressed();
    }
    /** @return whether the gamepad reports an X-button release */
    @Override
    public boolean isReleased(){
        return super.targetGamepad.dpadRightWasReleased();
    }
}
