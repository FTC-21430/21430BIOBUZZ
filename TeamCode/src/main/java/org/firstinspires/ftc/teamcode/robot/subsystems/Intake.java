package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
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
    private ElapsedTime runtime = new ElapsedTime();
    private double intakeTime = 0;
    private boolean restartQueued = false;
    public Intake(HardwareMap hardwareMap, Telemetry telemetry){
        this.telemetry = telemetry;
        this.runtime = runtime;
        this.intake = (hardwareMap.get(DcMotorEx.class,"intakeMotor"));
        //This is the correct direction of the intake
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
    }
    @Override
    public void update() {
        if(isDisabled){
            stopIntake();
            return;
        }
        if(runtime.seconds()>intakeTime && restartQueued) {
            restartQueued = false;
            goForward();
        }
    }
    @Override
    public void setDisabled(boolean disable) {
        isDisabled = disable;
    }
    //Runs the intake forward at a constant speed
    public void goForward() {
        motorPower = constantIntakeSpeed;
        intake.setPower(motorPower);
        restartQueued = false;
    }

    //Runs the intake backward at a constant speed
    public void goBackward() {
        motorPower = -constantIntakeSpeed;
        intake.setPower(motorPower);
        restartQueued = false;
    }
    /**
     * Runs instake for a set ammount of time
     * @param seconds the ammount of time the intake runs
     * @throws InterruptedException
     */
    public void goBackwardFor(double seconds) {
        motorPower = -constantIntakeSpeed;
        intake.setPower(motorPower);
        runtime.reset();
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
