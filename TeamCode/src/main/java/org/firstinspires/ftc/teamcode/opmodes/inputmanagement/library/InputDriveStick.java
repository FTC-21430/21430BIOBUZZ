package org.firstinspires.ftc.teamcode.opmodes.inputmanagement.library;

import com.qualcomm.robotcore.hardware.Gamepad;

/** A drive axis whose dimensionless value is multiplied by a configurable scalar. */
public abstract class InputDriveStick extends AnalogInput {
    // Dimensionless multiplier, clipped to [0, 1].
    private double powerScalar = 1.0;
    /**
     * @param inputKey manager lookup key
     * @param gamepad gamepad supplying the drive axis
     */
    public InputDriveStick(String inputKey, Gamepad gamepad){
        super (inputKey, gamepad);
    }
    /** @return the dimensionless axis value before scaling */
    protected abstract double getRawValue();
    /** @return the raw axis value multiplied by the dimensionless power scalar */
    @Override
    public double getValue(){
        return getRawValue() * powerScalar;
    }
    /**
     * Sets the multiplier for subsequent values.
     * @param scalar dimensionless multiplier, clipped to [0, 1]
     */
    public void setPowerScalar(double scalar){
        scalar = Math.min(1.0, Math.max(0.0, scalar)); // clip to range
        powerScalar = scalar;
    }
}
