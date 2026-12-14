package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.InputDriveStick;

/** Strafe drive input from the left-stick X axis. */
public class InputDriveStrafe extends InputDriveStick {
    /** @param targetGamepad gamepad supplying the left-stick X axis */
    public InputDriveStrafe(Gamepad targetGamepad){
        super("driveStrafe", targetGamepad);
    }
    /** @return left-stick X value, before scaling */
    @Override
    protected double getRawValue(){
        return targetGamepad.left_stick_x;
    }
}
