package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.resources.ServoPlus;

public class FlowerWedge implements Subsystem {
    ServoPlus wedgeServo;
    // Servo range of motion in degrees; angles below are in the same units
    public static double servoROM = 120;
    public static double retractedAngle = 0.0;
    public static double extendedAngle = 50.0;
    private final double EPSILON = 1e-7; // small amount for double comparison
    private boolean disabled = false;

    public FlowerWedge(HardwareMap hardwareMap, Telemetry telemetry){
        wedgeServo = new ServoPlus(hardwareMap.get(Servo.class,"wedgeServo"),servoROM,retractedAngle,extendedAngle);
        retract();
    }
    @Override
    public void update(){
        // nothing to check
    }
    @Override
    public void setDisabled(boolean disabled){
        this.disabled = disabled;
        // check in later, I but not much to do right now
    }
    // Commands are ignored while disabled; the servo holds its last position
    public void extend(){
        if (disabled) return;
        wedgeServo.setServoPos(extendedAngle);
    }
    public void retract(){
        if (disabled) return;
        wedgeServo.setServoPos(retractedAngle);
    }
    public boolean isExtended(){
        return Math.abs(wedgeServo.getServoPos() - extendedAngle) <= EPSILON;
    }

}
