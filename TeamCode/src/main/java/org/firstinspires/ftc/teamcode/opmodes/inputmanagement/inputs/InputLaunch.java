package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.DigitalInput;

/** Example digital input mapped to the X button. */
public class InputLaunch extends DigitalInput {
    /** @param targetGamepad gamepad supplying the X button */
    public InputLaunch(Gamepad targetGamepad){
        super("launch", targetGamepad);
    }
    /** @return the current X-button state */
    @Override
    public boolean getState(){
        return super.targetGamepad.right_trigger_pressed;
    }
    /** @return whether the gamepad reports an X-button press */
    @Override
    public boolean isPressed(){
        return super.targetGamepad.rightTriggerWasPressed();
    }
    /** @return whether the gamepad reports an X-button release */
    @Override
    public boolean isReleased(){
        return super.targetGamepad.rightTriggerWasReleased();
    }
}
