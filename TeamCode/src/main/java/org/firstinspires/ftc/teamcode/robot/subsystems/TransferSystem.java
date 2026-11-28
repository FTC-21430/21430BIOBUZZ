package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class TransferSystem implements Subsystem {
    private HardwareMap hardwareMap = null;
    private Telemetry telemetry = null;
    private DcMotorEx transferSystem;
    private final double constantMotorSpeedForward = 1;
    private final double constantMotorSpeedBackwards = -1;
    private double motorPower = 0;
    private DcMotorSimple.Direction direction = DcMotorSimple.Direction.FORWARD;
    private DcMotorSimple.Direction directionReverse = DcMotorSimple.Direction.REVERSE;
    private boolean isDisabled  = false;

    public TransferSystem(HardwareMap hardwareMap, Telemetry telemetry){
        this.telemetry = telemetry;
        this.hardwareMap = hardwareMap;
        this.transferSystem = hardwareMap.get(DcMotorEx.class, "transfer_system");
        this.transferSystem.setDirection(DcMotorSimple.Direction.FORWARD);
    }

    @Override
    //This sets the motor power when it is not disabled
    public void update() {
        if(isDisabled){
            transferSystem.setPower(0);
        }else
            transferSystem.setPower(motorPower);
    }
//This tells it what to happend when it is disabled
    @Override
    public void setDisabled(boolean disabled) {
        isDisabled = disabled;
        if(isDisabled){motorPower = 0;}
    }
    //It sets the direction forward
    public void spinForward(){
      motorPower = constantMotorSpeedForward;
    }
    //It sets the direction reverse
    public void spinReverse(){
        motorPower = constantMotorSpeedBackwards;
    }
    //It stops the motor
    public void directionStop(){
        transferSystem.setPower(0);
        motorPower = 0;
    }
    //It gives you the telemetry
    public void postTelemetry(){
        telemetry.addLine("----TRANSFER");
        telemetry.addData("Motor Power",motorPower);
    }
}
