package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.DigitalInput;

public class InputLaunchNectar extends DigitalInput {
    /** @param targetGamepad gamepad supplying the RightBumper button */
    public InputLaunchNectar(Gamepad targetGamepad){
        super("launchNectar", targetGamepad);
    }
    /** @return the current X-button state */
    @Override
    public boolean getState(){
        return super.targetGamepad.right_bumper;
    }
    /** @return whether the gamepad reports an rightBumper-button press */
    @Override
    public boolean isPressed(){
        return super.targetGamepad.rightTriggerWasPressed();
    }
    /** @return whether the gamepad reports an rightBumper-button release */
    @Override
    public boolean isReleased(){
        return super.targetGamepad.rightBumperWasReleased();
    }
}
