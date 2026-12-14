package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.InputDriveStick;

/** Forward drive input from the inverted left-stick Y axis. */
public class InputDriveForward extends InputDriveStick {
    /** @param targetGamepad gamepad supplying the left-stick Y axis */
    public InputDriveForward(Gamepad targetGamepad){
        super("driveForward", targetGamepad);
    }
    /** @return inverted left-stick Y value, before scaling */
    @Override
    protected double getRawValue(){
        return -targetGamepad.left_stick_y;
    }
}
