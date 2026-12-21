package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class TransferSystem implements Subsystem {
    private final Telemetry TELEMETRY;
    private final DcMotorEx TRANSFER_SYSTEM;
    private final double constantMotorSpeed = 1;
    private double motorPower = 0;
    private boolean isDisabled  = false;

    public TransferSystem(HardwareMap hardwareMap, Telemetry telemetry){
        this.TELEMETRY = telemetry;
        this.TRANSFER_SYSTEM = hardwareMap.get(DcMotorEx.class, "transferMotor");
        this.TRANSFER_SYSTEM.setDirection(DcMotorSimple.Direction.FORWARD);
        this.TRANSFER_SYSTEM.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    @Override
    //This sets the motor power when it is not disabled
    public void update() {
        if(isDisabled){
            TRANSFER_SYSTEM.setPower(0);
        }
    }
//This is what happens when it is disabled
    @Override
    public void setDisabled(boolean disabled) {
        isDisabled = disabled;
        if(isDisabled){motorPower = 0;}
    }
    //It sets the direction forward
    public void spinForward(){
      motorPower = constantMotorSpeed;
      TRANSFER_SYSTEM.setPower(motorPower);
    }
    //It sets the direction reverse
    public void spinReverse(){
        motorPower = -constantMotorSpeed;
        TRANSFER_SYSTEM.setPower(motorPower);
    }
    //It stops the motor
    public void stop(){
        TRANSFER_SYSTEM.setPower(0);
        motorPower = 0;
    }
    //It gives you the telemetry
    public void postTelemetry(){
        TELEMETRY.addLine("----TRANSFER");
        TELEMETRY.addData("Motor Power",motorPower);
    }
}
