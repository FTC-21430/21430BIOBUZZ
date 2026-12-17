package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.InputDriveStick;

/** Turn drive input from the right-stick X axis. */
public class InputDriveTurn extends InputDriveStick {
    /** @param targetGamepad gamepad supplying the right-stick X axis */
    public InputDriveTurn(Gamepad targetGamepad){
        super("driveTurn", targetGamepad);
    }
    /** @return right-stick X value, before scaling */
    @Override
    protected double getRawValue(){
        return targetGamepad.right_stick_x;
    }
}
