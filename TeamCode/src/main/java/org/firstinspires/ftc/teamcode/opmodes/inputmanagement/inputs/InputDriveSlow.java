package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.DigitalInput;

/** Slow-drive control mapped to the right bumper. */
public class InputDriveSlow extends DigitalInput {
    /** @param targetGamepad gamepad supplying the right bumper */
    public InputDriveSlow(Gamepad targetGamepad){
        super("slow", targetGamepad);
    }
    /** @return the current right-bumper state */
    @Override
    public boolean getState(){
        return super.targetGamepad.right_bumper;
    }
    /** @return whether the gamepad reports a right-bumper press */
    @Override
    public boolean isPressed(){
        return super.targetGamepad.rightBumperWasPressed();
    }
    /** @return whether the gamepad reports a right-bumper release */
    @Override
    public boolean isReleased(){
        return super.targetGamepad.rightBumperWasReleased();
    }
}
