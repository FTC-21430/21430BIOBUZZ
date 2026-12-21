package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;
@SuppressWarnings("unused")
public class Intake implements Subsystem {
    private final Telemetry TELEMETRY;
    private final DcMotorEx INTAKE;
    private boolean isDisabled = false;
    private final double CONSTANT_INTAKE_SPEED = 1;
    //Current power of the intake motor
    private double motorPower = 0;
    //This sets the time value for the intake so it runs for 3 seconds\
    private final ElapsedTime RUNTIME;
    private double intakeTime = 0;
    private boolean restartQueued = false;
    public Intake(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime){
        this.TELEMETRY = telemetry;
        this.RUNTIME = runtime;
        this.INTAKE = (hardwareMap.get(DcMotorEx.class,"intakeMotor"));
    }
    @Override
    public void update() {
        if(isDisabled){
            stopIntake();
            return;
        }
        if(RUNTIME.seconds()>intakeTime && restartQueued) {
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
        motorPower = CONSTANT_INTAKE_SPEED;
        INTAKE.setPower(motorPower);
        restartQueued = false;
    }

    //Runs the intake backward at a constant speed
    public void goBackward() {
        motorPower = -CONSTANT_INTAKE_SPEED;
        INTAKE.setPower(motorPower);
        restartQueued = false;
    }
    /**
     * Runs intake for a set amount of time
     * @param seconds the amount of time the intake runs
     */
    public void goBackwardFor(double seconds) {
        motorPower = -CONSTANT_INTAKE_SPEED;
        INTAKE.setPower(motorPower);
        RUNTIME.reset();
        intakeTime = seconds;
        restartQueued = true;
    }
    //Is used to stop the intake
    public void stopIntake(){
        INTAKE.setPower(0);
        motorPower = 0;
    }
    //In this telemetry it will tell you what power the intake is sent to
    public void postTelemetry(){
        TELEMETRY.addLine("----INTAKE");
        TELEMETRY.addData("Motor Power",motorPower);
    }
}
