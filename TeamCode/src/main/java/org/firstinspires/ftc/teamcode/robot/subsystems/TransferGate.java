package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Class written by Sam Iros
 */
@SuppressWarnings("unused")
public class TransferGate implements Subsystem {
    private double minPose;
    private double maxPose;
    private final Servo SERVO;

    /**
     * Constructor for the class
     * @param hardwareMap hardware map object
     * @param hardwareKey string key on robot config file
     * @param minPose open position PWM
     * @param maxPose closed position PWM
     */
    public TransferGate(HardwareMap hardwareMap, String hardwareKey, double minPose, double maxPose){
        this.minPose=minPose;
        this.maxPose=maxPose;
        SERVO =hardwareMap.get(Servo.class, hardwareKey);
    }

    /**
     * Overrides the update method on Subsystem, no logic needed
     */
    @Override
    public void update(){

    }

    /**
     * @param disabled {@code true} to disable the subsystem, {@code false} to enable it
     */
    @Override
    public void setDisabled(boolean disabled){
        if(disabled){
            close();
        }
    }

    /**
     * Close the gate
     */
    public void close(){
        SERVO.setPosition(maxPose);
    }

    /**
     * Open the gate
     */
    public void open(){
        SERVO.setPosition(minPose);
    }

    /**
     * updates the positions the gate will go to.
     * @param minPose open position PWM
     * @param maxPose closed position PWM
     */
    public void updatePositions(double minPose, double maxPose){
        this.minPose=minPose;
        this.maxPose=maxPose;
    }
}
