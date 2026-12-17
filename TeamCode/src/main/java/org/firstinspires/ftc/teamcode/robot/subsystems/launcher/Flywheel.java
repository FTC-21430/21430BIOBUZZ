// Flywheel.java
// This class controls the flywheel motor, including PIDF configuration and speed control.
// It provides methods to set and get the flywheel's speed, and to check if the flywheel is at the target speed.

package org.firstinspires.ftc.teamcode.robot.subsystems.launcher;

import com.acmerobotics.dashboard.config.Config;
import com.broombots.sweep.Classes.Subsystem;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;

/**
 * Flywheel subsystem for controlling a shooter or similar mechanism.
 * Handles PIDF configuration and velocity control using a DcMotorEx.
 */
@Config
public class Flywheel implements Subsystem {

    // Hardware map for accessing robot hardware
    private HardwareMap hardwareMap = null;
    // Telemetry for reporting data to the driver station
    private Telemetry telemetry = null;
    // Timer for elapsed time tracking
    private final ElapsedTime INTERVAL_MEASUREMENT_TIMER;
    private final ElapsedTime DETECTION_TIMEOUT_TIMER;
    // Target speed for the flywheel (rotations per minute)
    private double targetSpeed = 0.0;
    // Current speed of the flywheel (rotations per minute)
    private double currentSpeed = 0.0;
    // The flywheel motor (DcMotorEx)
    private DcMotorEx flywheel;
    // Acceptable error threshold for speed (rotations per minute)
    private double accuracyThreshold;
    private double p= 0;
    private double i = 0;
    private double d= 0;
    private double f = 0;
    private boolean isDisabled = false;
    private boolean flywheelDirectionForward = true;

    // Launch Detection Attributes
    private ArrayList<Double> pastVelocities = new ArrayList<>();
    private ArrayList<Double> currentInterval = new ArrayList<>();
    private final double dropMeasurementInterval; // Seconds
    private final double accelerationThreshold; // RPM/S
    private final int CALCULATION_DEPTH = 8;
    private boolean launching = false;
    private boolean wasLaunching = false;
    private final double MOTOR_CONTROLLER_POWER_AFFECT_ON_ACCELERATION; // Motor power to RPM per second
    private final double LAUNCH_DETECTION_TIMEOUT;

    /**
     * Constructs a Flywheel instance and configures the motor and PIDF coefficients.
     * @param hardwareMap HardwareMap for accessing hardware devices
     * @param telemetry Telemetry for reporting data
     * @param runtime ElapsedTime instance for timing
     */
    public Flywheel(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime, String hardwareAddress,boolean flywheelDirectionForward, double motorControllerAffectOnAcceleration, double accelerationThreshold, double dropMeasurementInterval, double launchDetectionTimeout, double p, double i, double d, double f) {
        this.telemetry = telemetry;
        this.INTERVAL_MEASUREMENT_TIMER = runtime;
        this.DETECTION_TIMEOUT_TIMER = new ElapsedTime();
        this.accelerationThreshold = accelerationThreshold;
        this.dropMeasurementInterval = dropMeasurementInterval;
        this.MOTOR_CONTROLLER_POWER_AFFECT_ON_ACCELERATION = motorControllerAffectOnAcceleration;
        this.LAUNCH_DETECTION_TIMEOUT = launchDetectionTimeout;
        this.p = p;
        this.i = i;
        this.d = d;
        this.f = f;
        //inatlize flywheel motor
        if (flywheelDirectionForward){
            flywheel = hardwareMap.get(DcMotorEx.class, hardwareAddress);
            flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            flywheel.setMotorEnable();
            flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            flywheel.setDirection(DcMotorSimple.Direction.FORWARD);
            flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d, f));
        }else {
            flywheel = hardwareMap.get(DcMotorEx.class, hardwareAddress);
            flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            flywheel.setMotorEnable();
            flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
            flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d, f));
        }
    }

    /**
     * Is just required in order for the Flywheel class to run without errors
     * @param disabled {@code true} to disable the subsystem, {@code false} to enable it
     */
    @Override
    public void setDisabled(boolean disabled){
        if(disabled){setTargetSpeed(0);}
        isDisabled = disabled;
    }

    /**
     * Updates velocity and launch detection logic
     */

    @Override
    public void update(){
        flywheel.setVelocity(targetSpeed);
        currentSpeed = flywheel.getVelocity();
        double currentPowerOut = flywheel.getPower();
        // element launch detection logic
        wasLaunching = launching;

        currentInterval.add(currentSpeed);
        if (INTERVAL_MEASUREMENT_TIMER.seconds() >= dropMeasurementInterval){
            pastVelocities.add(getListAverage(currentInterval));
            currentInterval.clear();
            INTERVAL_MEASUREMENT_TIMER.reset();
        }
        while (pastVelocities.size() > CALCULATION_DEPTH){
            pastVelocities.remove(pastVelocities.get(0));
        }

        double anticipatedAcceleration = calculateExpectedAcceleration(currentPowerOut);
        if (launching && DETECTION_TIMEOUT_TIMER.seconds() >= LAUNCH_DETECTION_TIMEOUT){
            // A drop that outlasts the timeout is treated as over; restart the window so stale samples don't re-trigger.
            launching = false;
            pastVelocities.clear();
            DETECTION_TIMEOUT_TIMER.reset();
        }
        if (pastVelocities.size() < CALCULATION_DEPTH){
            launching = false;
        }else{
            double acceleration = calculateWindowAcceleration();
            launching = acceleration - anticipatedAcceleration <= accelerationThreshold;
            if (launching && !wasLaunching){
                DETECTION_TIMEOUT_TIMER.reset();
            }
        }
      }


    /**
     * Sets the accuracy threshold for determining if the flywheel is at speed.
     * @param threshold Acceptable error in rotations per minute
     */
    public void setAccuracyThreshold(double threshold){
        accuracyThreshold = threshold;
    }

    /**
     * Gets the current speed of the flywheel.
     * @return Current speed in rotations per minute
     */
    public double getCurrentSpeed(){
        return currentSpeed;
    }

    /**
     * Gets the target speed of the flywheel.
     * @return Target speed in rotations per minute
     */
    public double getTargetSpeed()
    {
        return targetSpeed;
    }

    /**
     * Sets the target speed for the flywheel and updates the motor velocity.
     * @param rotationsPerMinute Target speed in rotations per minute
     */
    public void setTargetSpeed(double rotationsPerMinute){
        //This is the conversion factor for angular rate so you can change it from rotations per minute into encoder ticks per minute
        targetSpeed = 28*rotationsPerMinute*60;
    }

    /**
     * This just sets the different PIDF coefficients
     * @param p
     * @param i
     * @param d
     * @param f
     */
    public void setPIDFCoefficients(double p, double i, double d, double f){
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d,f));
    }

    /**
     * Checks if the flywheel is within the accuracy threshold of the target speed.
     * @return True if at speed, false otherwise
     */
    public boolean isAtSpeed(){
        return Math.abs(currentSpeed - targetSpeed)<accuracyThreshold;
    }

    /**
     * Just adds the telemetry line
     */
    public void postTelemetry(){
        telemetry.addLine("----Flywheel Data");
        telemetry.addData("Flywheel velocity", currentSpeed);
    }

    /**
     * an unexpected drop in velocity started
     * @return true if there was a perceived launch
     */
    public boolean launchedElement(){
        return launching && !wasLaunching;
    }

    /**
     * An unexpected drop in velocity is happening
     * @return true if actively launching
     */
    public boolean launchingElement(){
        return launching;
    }

    /**
     * An unexpected drop in velocity just finished
     * @return true if just completed
     */
    public boolean wasLaunchingElement(){
        return !launching && wasLaunching;
    }
    //The next 4 get what the PID values are and then tells you what they are
    public double getP() {
        return p;
    }
    public double getI(){
        return i;
    }
    public double getD(){
        return d;
    }
    public double getF(){
        return f;
    }

    /**
     * Calculates the average of an array list of doubles
     * @param list the list of doubles
     * @return the average value
     */
    private double getListAverage(ArrayList<Double> list){
        if (list.isEmpty()) return 0.0;
        double sum = 0;
        for (double measurement : list) {
            sum += measurement;
        }
        return sum / list.size();
    }

    /**
     * Calculates the approximate expected value for the change in RPM
     * Used for Launch Detection calculations, ensuring that false positives from expected acceleration are disregarded
     * @param motorPower current output from PIDF controller
     * @return the expected acceleration (RPM/s)
     */
    private double calculateExpectedAcceleration(double motorPower) {
        // subtract holding power
        motorPower -= f;
        return motorPower * MOTOR_CONTROLLER_POWER_AFFECT_ON_ACCELERATION;
    }

    /**
     * Least-squares slope of the velocity history, so every sample contributes and endpoint noise is averaged out.
     * @return acceleration (RPM/s) across the window; requires at least two samples
     */
    private double calculateWindowAcceleration(){
        int n = pastVelocities.size();
        double meanIndex = (n - 1) / 2.0;
        double meanVelocity = getListAverage(pastVelocities);
        double covariance = 0;
        double indexVariance = 0;
        for (int k = 0; k < n; k++){
            double indexOffset = k - meanIndex;
            covariance += indexOffset * (pastVelocities.get(k) - meanVelocity);
            indexVariance += indexOffset * indexOffset;
        }
        double slopePerSample = covariance / indexVariance;
        return slopePerSample / dropMeasurementInterval;
    }
}