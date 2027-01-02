package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import com.qualcomm.robotcore.hardware.Servo;
@Utility
@Config

public class ServoWigglingTesting extends LinearOpMode {
    public ServoWigglingTesting servoName;
    public ElapsedTime elapsedTime;
    public HardwareMap hardwareMap;
    public Telemetry telemetry;
    public static double positionA = 0.3;
    public static double positionB = 0.7;
    public static double dwellSeconds = 1.0;
    public static double manualPosition = 0.5;
    public boolean wiggleEnabled = true;
    public ServoWigglingTesting(HardwareMap hardwareMap, Telemetry telemetry,ElapsedTime elapsedTime){
        hardwareMap.get(Servo.class, servoName.toString());
    }
    @Override
    public void runOpMode() {
        waitForStart();
        while (opModeIsActive()){
            elapsedTime.
        }

    }
}

