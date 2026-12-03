package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake implements Subsystem {
    private Telemetry telemetry = null;
    private DcMotorEx intake;
    private boolean isDisabled = false;
    private double constantIntakeSpeed = 1;
    private double motorPower = 0;
    private long time = 3;
    public Intake(Telemetry telemetry, HardwareMap hardwareMap){
        this.telemetry = telemetry;
        this.intake = (hardwareMap.get(DcMotorEx.class,"intake"));
    }
    @Override
    public void update() {
    }
    @Override
    public void setDisabled(boolean disable) {
    }
    public void goForward() throws InterruptedException {
        motorPower = constantIntakeSpeed;
        intake.setPower(motorPower);
        intake.wait(time);
    }
    public void goBackward() throws InterruptedException {
        motorPower = constantIntakeSpeed;
        intake.setPower(motorPower);
        intake.wait(time);
    }
    public void stopIntake(){
        motorPower = 0;
        constantIntakeSpeed = motorPower;
    }
}
