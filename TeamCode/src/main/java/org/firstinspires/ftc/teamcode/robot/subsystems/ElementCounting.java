package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
@Config
public class ElementCounting {
    public BeamBreakSensor beamBreakSensor;
    private ElapsedTime countingTimer;
    private ColorSensor colorSensor;
    private final ColorSensor.COLORS avoidColor;
    public static double pollenTimeout = 120; //In milliseconds
    public static double nectarTimeout = 650; //In milliseconds
    private int elementCount = 0; //Number of element in robot
    private boolean isPollen;
    private boolean isEjecting = false;
    private boolean counting;

    /**
     * @param hardwareMap gets hardwareMap for the param of BeamBrakeSensor.java
     */
    public ElementCounting(HardwareMap hardwareMap, Robot.Alliance alliance) {
        switch(alliance) {
            case RED:
                avoidColor = ColorSensor.COLORS.BLUE;
                break;
            default:
                avoidColor = ColorSensor.COLORS.RED;
        }
        this.countingTimer = new ElapsedTime();
        String hardwareAddress = "beam";
        beamBreakSensor = new BeamBreakSensor(hardwareAddress,hardwareMap,true);
        colorSensor = new ColorSensor(hardwareMap,"colorSensor");
    }
    
    /**
     * Checks for if the element timeout has passed and then if there's a new element
     */
    public void update(){
        beamBreakSensor.update();

        if (counting){
            if(isPollen && pollenTimeout> countingTimer.milliseconds()){
                return;
            }
            if(!isPollen && nectarTimeout> countingTimer.milliseconds()){
                return;
            }
            counting = false;
        }
        if(isEjecting){return;}
        if (colorSensor.getDetectedColor() == avoidColor){
            eject();
            return;
        }
        if(beamBreakSensor.isBeamBroken()){
            elementCount++;
            isPollen = colorSensor.getDetectedColor() != ColorSensor.COLORS.RED && colorSensor.getDetectedColor() != ColorSensor.COLORS.BLUE                                                                                 ;
            countingTimer.reset();
            counting = true;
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
    public void postTelemetry(Telemetry telemetry){
        if (isPollen){
            telemetry.addData("Beam Broken", 1.0);
        }else{
            telemetry.addData("Beam Broken", 0.0);
        }

        telemetry.addData("Color Sensor Detection", colorSensor.getDetectedColor());
        float[] rawColorValues = colorSensor.getRawData();
        telemetry.addData("H",rawColorValues[0]);
        telemetry.addData("S",rawColorValues[1]);
        telemetry.addData("V", rawColorValues[2]);

        telemetry.addData("CurrentCount", getElementCount());
        telemetry.addData("Ejecting", isEjecting);

    }
}
