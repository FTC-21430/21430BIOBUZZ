package org.firstinspires.ftc.teamcode.resources;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class ServoWigglingTesting extends LinearOpMode {
    @Utility
    @Config
    public ServoWigglingTesting servoName;
    public double positionA = 0.3;
    public double positionB = 0.7;
    public double dwellSeconds = 1.0;
    public double manualPosition = 0.5;
    public boolean wiggleEnabled = true;
    public ElapsedTime = new ElapsedTime();
    public ServoWigglingTesting(HardwareMap hardwareMap, Telemetry telemetry){}
    @Override
    public void update(){
        
    }
    @Override
    public void setDisabled(){

    }
    }

