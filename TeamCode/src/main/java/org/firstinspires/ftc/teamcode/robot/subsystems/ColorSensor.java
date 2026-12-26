package org.firstinspires.ftc.teamcode.robot.subsystems;

import android.graphics.Color;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import java.util.ArrayList;

public class ColorSensor {

    //    ColorSensor class used in example op modes from the FIRST SDK
    private final NormalizedColorSensor colorSensor;

    // constants for color ranges. At the moment the difference is calculated based on the Hue value in the HSV color space. One tuning set for each potential color we are searching for

    public static float[] blueLowValues = new float[]{
            200,
            0.4f,
            0.05f
    };
    public static float[] blueHighValues = new float[]{
            270,
            0.4f,
            0.0f
    };
    public static float[] blueHighValues = new float[]{
            290,
            1.0f,
            1.0f
    };
    public static float[] redLowValues = new float[]{
            0,
            0.4f,
            0.0f
    };
    public static float[] redHighValues = new float[]{
            38,
            0.8f,
            1.0f
    };
    public static float[] yellowLowValues = new float[]{
            35,
            0.3f,
            0.6f
    };
    public static float[] yellowHighValues = new float[]{
            80,
            0.7f,
            1.0f
    };

    // Enum return value for all colors we are detecting
    public enum COLORS{
        NONE,
        BLUE,
        RED,
        YELLOW,
    }

    /**
     * Constructor for this class, uses hardwareMap to get sensor object and sets the gain of the sensor
     * @param hardwareMap hardwareMap instance from the opMode that we are currently running
     * @param configName the name that the sensor is saved under in the robot controller app configuration file - CASE SENSITIVE!
     */
    public ColorSensor(HardwareMap hardwareMap, String configName){
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, configName);

//        constant value for gain of the sensor. for gain: higher the number, higher the values / the difference between different colors.
        final float sensorGain = 14;
        colorSensor.setGain(sensorGain);
    }

    /**
     * reads sensor values, identifies the difference between the colors we are searching for and the current readings.
     * @return Color ENUM of the color that is the closest match to readings.
     */
    public COLORS getDetectedColor(){
      float[] hsv = getRawData();
      if (isYellow(hsv)){return COLORS.YELLOW;}
      if (isBlue(hsv)){return COLORS.BLUE;}
      if (isRed(hsv)){return COLORS.RED;}
      return COLORS.NONE;
    }

    /**
     * Setter for the sensors gain, must be within values of 0-15
     * @param gain the amount the sensor takes in: higher the value, larger the difference between different colors
     */
    public void setGain(float gain){
        if (gain < 0 || gain > 15){
            return;
        }
        colorSensor.setGain(gain);
    }
    public boolean isYellow(float[] hsv) {
        for (int i = 0; i < 3; i++) {
            if(yellowLowValues[i] > hsv[i] || hsv[i] > yellowHighValues[i]) {
                return false;
            }
        }
        return true;
    }
    public boolean isBlue(float[] hsv) {
        for (int i = 0; i < 3; i++) {
            if(blueLowValues[i] > hsv[i] || hsv[i] > blueHighValues[i]) {
                return false;
            }
        }
        return true;
    }
    public boolean isRed(float[] hsv) {
        for (int i = 0; i < 3; i++) {
            if(redLowValues[i] > hsv[i] || hsv[i] > redHighValues[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * gets value from the sensor and converts from RGBA to HSV
     * @return returns color in HSV
     */
    public float[] getRawData(){
        float[] hsvValues = new float[3];
        NormalizedRGBA colors = colorSensor.getNormalizedColors();

        Color.colorToHSV(colors.toColor(), hsvValues);

                return hsvValues;
    }
}