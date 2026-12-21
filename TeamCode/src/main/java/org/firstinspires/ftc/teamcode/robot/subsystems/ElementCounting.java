package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.Objects;
@SuppressWarnings("unused")
public class ElementCounting {
    private final BeamBreakSensor BEAM_BREAK_SENSOR;
    private final ElapsedTime RUNTIME;
    private ColorSensor colorSensor;
    private final ColorSensor.COLORS avoidColor;
    public static double pollenTimeout = 200; //In milliseconds
    public static double nectarTimeout = 250; //In milliseconds
    private int elementCount = 0; //Number of element in robot
    private boolean isPollen;
    private boolean isEjecting = false;

    /**
     * @param hardwareMap gets hardwareMap for the param of BeamBrakeSensor.java
     */
    public ElementCounting(HardwareMap hardwareMap, ElapsedTime runtime, Robot.Alliance alliance) {
        if (Objects.requireNonNull(alliance) == Robot.Alliance.RED) {
            avoidColor = ColorSensor.COLORS.BLUE;
        } else {
            avoidColor = ColorSensor.COLORS.RED;
        }
        this.RUNTIME =runtime;
        String hardwareAddress = "beamBreak";
        BEAM_BREAK_SENSOR = new BeamBreakSensor(hardwareAddress,hardwareMap);
    }
    
    /**
     * Checks for if the element timeout has passed and then if there's a new element
     */
    public void update(){
        if(isPollen && pollenTimeout> RUNTIME.milliseconds()){
            return;
        }
        if(!isPollen && nectarTimeout> RUNTIME.milliseconds()){
            return;
        }
        if(BEAM_BREAK_SENSOR.isBeamBroken()){
            if(isEjecting){return;}
            elementCount++;
            if(colorSensor.getDetectedColor()== ColorSensor.COLORS.YELLOW){return;}
            if (colorSensor.getDetectedColor() == avoidColor){
                eject();
                return;
            }
            isPollen = colorSensor.getDetectedColor() == ColorSensor.COLORS.YELLOW                                                                                      ;
            RUNTIME.reset();
        }
    }

    /**
     * Sets element count, mostly for autos
     * @param newElementCount the new and correct quantity of element in the robot
     */
    public void setElementCount(int newElementCount) {
        elementCount = newElementCount;
        if(elementCount<0) {
            elementCount=0;
        }
    }
    
    /**
     * Used for launching, or other situations where a change of element is reliant on the element quantity
     * @param elementChange the change in element
     */
    public void changeElement(int elementChange) {
        elementCount+=elementChange;
        if(elementCount<0) {
            elementCount=0;
        }
    }
    
    /**
     * Is the getter for number of element
     * @return returns the number of element in the robot
     */
    public int getElementCount(){
        return elementCount;
    }

    /**
     * Used to stop confusing color sensor and robot while ejecting
     */
    public void eject(){
        isEjecting = true;
    }
    public boolean isEjecting(){
        return isEjecting;
    }
    public void stopEjecting(){
        isEjecting = false;
    }
}
