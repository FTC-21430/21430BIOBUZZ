package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake implements Subsystem {
    private Telemetry telemetry = null;
    private DcMotorEx intake;
    private boolean isDisabled = false;
    private double constantIntakeSpeed = 1;
    //Current power of the intake motor
    private double motorPower = 0;
    //This sets the time value for the intake so it runs for 3 seconds\
    private ElapsedTime runtime = null;
    private double intakeTime = 0;
    private boolean restartQueued = true;
    public Intake(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime){
        this.telemetry = telemetry;
        this.intake = (hardwareMap.get(DcMotorEx.class,"intakeMotor"));
    }
    @Override
    public void update() {
        if(isDisabled){
            stopIntake();
            return;
        }
        if(runtime.seconds()>intakeTime && restartQueued) {
            stopIntake();
        }
    }
    @Override
    public void setDisabled(boolean disable) {
        isDisabled = disable;
    }
    //Runs the intake forward at a constant speed
    public void goForward() throws InterruptedException {
        motorPower = constantIntakeSpeed;
        intake.setPower(motorPower);
        restartQueued = false;
    }

    /**
     * Runs instake for a set ammount of time
     * @param seconds the ammount of time the intake runs
     * @throws InterruptedException
     */
    public void goForwardFor(double seconds) throws InterruptedException {
        motorPower = constantIntakeSpeed;
        intake.setPower(motorPower);
        intakeTime = seconds;
        restartQueued = true;
    }
    //Runs the intake backward at a constant speed
    public void goBackward() throws InterruptedException {
        motorPower = -constantIntakeSpeed;
        intake.setPower(motorPower);
        restartQueued = false;
    }
    /**
     * Runs instake for a set ammount of time
     * @param seconds the ammount of time the intake runs
     * @throws InterruptedException
     */
    public void goBackwardFor(double seconds) throws InterruptedException {
        motorPower = -constantIntakeSpeed;
        intake.setPower(motorPower);
        intakeTime = seconds;
        restartQueued = true;
    }
    //Is used to stop the intake
    public void stopIntake(){
        intake.setPower(0);
        motorPower = 0;
    }
    //In this telemetry it will tell you what power the intake is sent to
    public void postTelemetry(){
        telemetry.addLine("----INTAKE");
        telemetry.addData("Motor Power",motorPower);
    }
}
