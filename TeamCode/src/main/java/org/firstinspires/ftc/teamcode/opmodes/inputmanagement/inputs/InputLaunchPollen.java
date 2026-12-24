package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.DigitalInput;

/** Example digital input mapped to the X button. */
public class InputLaunchPollen extends DigitalInput {
    /** @param targetGamepad gamepad supplying the X button */
    public InputLaunchPollen(Gamepad targetGamepad){
        super("launchPollen", targetGamepad);
    }
    /** @return the current X-button state */
    @Override
    public boolean getState(){
        return super.targetGamepad.left_bumper;
    }
    /** @return whether the gamepad reports an X-button press */
    @Override
    public boolean isPressed(){
        return super.targetGamepad.leftBumperWasPressed();
    }
    /** @return whether the gamepad reports an X-button release */
    @Override
    public boolean isReleased(){
        return super.targetGamepad.leftBumperWasReleased();
    }
}
