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
@SuppressWarnings("unused")
@Config
public class Flywheel implements Subsystem {
    // Telemetry for reporting data to the driver station
    private final Telemetry TELEMETRY;
    // Timer for elapsed time tracking
    private final ElapsedTime INTERVAL_MEASUREMENT_TIMER;
    private final ElapsedTime DETECTION_TIMEOUT_TIMER;
    // Target speed for the flywheel (rotations per minute)
    private double targetSpeed = 0.0;
    // Current speed of the flywheel (rotations per minute)
    private double currentSpeed = 0.0;
    // The flywheel motor (DcMotorEx)
    private final DcMotorEx FLYWHEEL;
    // Acceptable error threshold for speed (rotations per minute)
    private double accuracyThreshold;
    private final double P;
    private final double I;
    private final double D;
    private final double F;
    private boolean isDisabled = false;

    // Launch Detection Attributes
    private final ArrayList<Double> PAST_VELOCITIES = new ArrayList<>();
    private final ArrayList<Double> CURRENT_INTERVAL = new ArrayList<>();
    private final double dropMeasurementInterval; // Seconds
    private final double accelerationThreshold; // RPM/S
    private boolean launching = false;
    private boolean wasLaunching = false;
    private final double MOTOR_CONTROLLER_POWER_AFFECT_ON_ACCELERATION; // Motor power to RPM per second
    private final double LAUNCH_DETECTION_TIMEOUT;

    /**
     * Constructs a Flywheel instance and configures the motor and PIDF coefficients.
     * @param hardwareMap HardwareMap for accessing hardware devices
     * @param telemetry Telemetry for reporting data
     * @param runtime ElapsedTime instance for timing
     * @param hardwareAddress address to access flywheel
     * @param flywheelDirectionForward is it's direction forward?
     * @param motorControllerAffectOnAcceleration setting a coefficient for the calculateExpectedAcceleration() function
     * @param accelerationThreshold sets the acceleration threshold
     * @param dropMeasurementInterval the interval for the time to add a pastVelocities entry
     * @param launchDetectionTimeout the timeout before a drop is treated as over to restart the window so stale samples don't re-trigger.
     * @param p the PIDF P con
     * @param i the PIDF I con
     * @param d the PIDF D con
     * @param f the PIDF F con
     */
    public Flywheel(HardwareMap hardwareMap, Telemetry telemetry, ElapsedTime runtime, String hardwareAddress, boolean flywheelDirectionForward, double motorControllerAffectOnAcceleration, double accelerationThreshold, double dropMeasurementInterval, double launchDetectionTimeout, double p, double i, double d, double f) {
        this.TELEMETRY = telemetry;
        this.INTERVAL_MEASUREMENT_TIMER = runtime;
        this.DETECTION_TIMEOUT_TIMER = new ElapsedTime();
        this.accelerationThreshold = accelerationThreshold;
        this.dropMeasurementInterval = dropMeasurementInterval;
        this.MOTOR_CONTROLLER_POWER_AFFECT_ON_ACCELERATION = motorControllerAffectOnAcceleration;
        this.LAUNCH_DETECTION_TIMEOUT = launchDetectionTimeout;
        P = p;
        I = i;
        D = d;
        F = f;
        //initialize flywheel motor
        if (flywheelDirectionForward){
            FLYWHEEL = hardwareMap.get(DcMotorEx.class, hardwareAddress);
            FLYWHEEL.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            FLYWHEEL.setMotorEnable();
            FLYWHEEL.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            FLYWHEEL.setDirection(DcMotorSimple.Direction.FORWARD);
            FLYWHEEL.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d, f));
        }else {
            FLYWHEEL = hardwareMap.get(DcMotorEx.class, hardwareAddress);
            FLYWHEEL.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            FLYWHEEL.setMotorEnable();
            FLYWHEEL.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            FLYWHEEL.setDirection(DcMotorSimple.Direction.REVERSE);
            FLYWHEEL.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d, f));
        }
    }

    /**
     * Is just required in order for the Flywheel class to run without errors
     * @param disabled {@code true} to disable the subsystem, {@code false} to enable it
     */
    @Override
    public void setDisabled(boolean disabled){
        isDisabled = disabled;
    }

    /**
     * Updates velocity and launch detection logic
     */

    @Override
    public void update(){
        if(isDisabled){
            setTargetSpeed(0);
            return;
        }
        FLYWHEEL.setVelocity(targetSpeed);
        currentSpeed = FLYWHEEL.getVelocity();
        double currentPowerOut = FLYWHEEL.getPower();
        // element launch detection logic
        wasLaunching = launching;

        CURRENT_INTERVAL.add(currentSpeed);
        if (INTERVAL_MEASUREMENT_TIMER.seconds() >= dropMeasurementInterval){
            PAST_VELOCITIES.add(getListAverage(CURRENT_INTERVAL));
            CURRENT_INTERVAL.clear();
            INTERVAL_MEASUREMENT_TIMER.reset();
        }
        int CALCULATION_DEPTH = 8;
        while (PAST_VELOCITIES.size() > CALCULATION_DEPTH){
            PAST_VELOCITIES.remove(PAST_VELOCITIES.get(0));
        }

        double anticipatedAcceleration = calculateExpectedAcceleration(currentPowerOut);
        if (launching && DETECTION_TIMEOUT_TIMER.seconds() >= LAUNCH_DETECTION_TIMEOUT){
            // A drop that outlasts the timeout is treated as over; restart the window so stale samples don't re-trigger.
            launching = false;
            PAST_VELOCITIES.clear();
            DETECTION_TIMEOUT_TIMER.reset();
        }
        if (PAST_VELOCITIES.size() < CALCULATION_DEPTH){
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
     * @param p the PIDF P con
     * @param i the PIDF I con
     * @param d the PIDF D con
     * @param f the PIDF F con
     */
    public void setPIDFCoefficients(double p, double i, double d, double f){
        FLYWHEEL.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p, i, d,f));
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
        TELEMETRY.addLine("----Flywheel Data");
        TELEMETRY.addData("Flywheel velocity", currentSpeed);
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
        return P;
    }
    public double getI(){
        return I;
    }
    public double getD(){
        return D;
    }
    public double getF(){
        return F;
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
        motorPower -= F;
        return motorPower * MOTOR_CONTROLLER_POWER_AFFECT_ON_ACCELERATION;
    }

    /**
     * Least-squares slope of the velocity history, so every sample contributes and endpoint noise is averaged out.
     * @return acceleration (RPM/s) across the window; requires at least two samples
     */
    private double calculateWindowAcceleration(){
        int n = PAST_VELOCITIES.size();
        double meanIndex = (n - 1) / 2.0;
        double meanVelocity = getListAverage(PAST_VELOCITIES);
        double covariance = 0;
        double indexVariance = 0;
        for (int k = 0; k < n; k++){
            double indexOffset = k - meanIndex;
            covariance += indexOffset * (PAST_VELOCITIES.get(k) - meanVelocity);
            indexVariance += indexOffset * indexOffset;
        }
        double slopePerSample = covariance / indexVariance;
        return slopePerSample / dropMeasurementInterval;
    }
}