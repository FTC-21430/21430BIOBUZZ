package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class TransferSystem implements Subsystem {
    private Telemetry telemetry = null;
    private DcMotorEx transferSystem;
    private final double constantMotorSpeed = 1;
    private double motorPower = 0;
    private boolean isDisabled  = false;

    public TransferSystem(HardwareMap hardwareMap, Telemetry telemetry){
        this.telemetry = telemetry;
        this.transferSystem = hardwareMap.get(DcMotorEx.class, "transferMotor");
        this.transferSystem.setDirection(DcMotorSimple.Direction.FORWARD);
        this.transferSystem.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    @Override
    //This sets the motor power when it is not disabled
    public void update() {
        if(isDisabled){
            transferSystem.setPower(0);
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
      transferSystem.setPower(motorPower);
    }
    //It sets the direction reverse
    public void spinReverse(){
        motorPower = -constantMotorSpeed;
        transferSystem.setPower(motorPower);
    }
    //It stops the motor
    public void stop(){
        transferSystem.setPower(0);
        motorPower = 0;
    }
    //It gives you the telemetry
    public void postTelemetry(){
        telemetry.addLine("----TRANSFER");
        telemetry.addData("Motor Power",motorPower);
    }
    public double getMotorPower(){
        return motorPower;
    }
}
