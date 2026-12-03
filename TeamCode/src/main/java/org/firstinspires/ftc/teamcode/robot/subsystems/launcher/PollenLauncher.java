package org.firstinspires.ftc.teamcode.robot.subsystems.launcher;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class PollenLauncher extends TurretLauncher{
    public PollenLauncher(HardwareMap hardwareMap, Telemetry telemetry){
        //TODO still need to tune these PID values once we start testing with actual robot
        super(new LauncherRamp(hardwareMap,"launcher_ramp",20.0,30.0,40.0),new PollenFlywheel(hardwareMap,telemetry,new ElapsedTime()),new Turret(hardwareMap,"turret_servo","turret_encoder","beambreaker_servo",20.0,30.0,5.0,8.0,12.0,14.0,12.0));
    }
}
