package org.firstinspires.ftc.teamcode.opmodes.inputmanagement;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveForward;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveSlow;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveStrafe;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputDriveTurn;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputFlowerWedge;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputIntake;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputLaunch;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputLaunchNectar;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputLaunchPollen;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputResetHeading;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputSelectLeftCell;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.inputs.InputSelectRightCell;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.InputDriveStick;
import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library.InputManager;

import java.util.ArrayList;

/** Registers the BioBuzz drive axes and controls their shared scaling. */
public class BioBuzzInputManager extends InputManager {
    private final ArrayList<InputDriveStick> DRIVE_STICKS = new ArrayList<>();
    /**
     * Creates and registers forward, strafe, and turn inputs from the first gamepad.
     * @param gamepad1 gamepad supplying the drive axes
     * @param gamepad2 second gamepad; currently unused
     */
    public BioBuzzInputManager(Gamepad gamepad1, Gamepad gamepad2){
        super();
        DRIVE_STICKS.add(new InputDriveForward(gamepad1));
        DRIVE_STICKS.add(new InputDriveStrafe(gamepad1));
        DRIVE_STICKS.add(new InputDriveTurn(gamepad1));
        register(new InputDriveSlow(gamepad1));
        register(new InputResetHeading(gamepad1));

        registerAnalog(DRIVE_STICKS.get(0));
        registerAnalog(DRIVE_STICKS.get(1));
        registerAnalog(DRIVE_STICKS.get(2));

        register(new InputIntake(gamepad2));
        register(new InputLaunch(gamepad2));

        register(new InputLaunchNectar(gamepad2));
        register(new InputLaunchPollen(gamepad2));

        register(new InputSelectLeftCell(gamepad2));
        register(new InputSelectRightCell(gamepad2));

        register(new InputFlowerWedge(gamepad2));
    }

    /**
     * Sets the scalar for all registered drive axes.
     * @param scalar dimensionless multiplier, clipped by each axis to [0, 1]
     */
    public void setDriveScalar(double scalar){
        for (InputDriveStick stick : DRIVE_STICKS){
            stick.setPowerScalar(scalar);
        }
    }
}
