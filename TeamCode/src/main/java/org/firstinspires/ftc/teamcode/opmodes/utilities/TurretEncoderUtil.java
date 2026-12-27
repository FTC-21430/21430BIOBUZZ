package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.Turret;
@Config
@Utility
public class TurretEncoderUtil extends LinearOpMode {
    public static String hardwareAddress = "pollenFlywheel";
    public static double unitConversion = Turret.ENCODER_TICKS_TO_DEGREES_RATIO;

    @Override
    public void runOpMode() {
        DcMotor motor = hardwareMap.get(DcMotor.class,hardwareAddress);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        waitForStart();
        while ((opModeIsActive())){
            telemetry.addData("Pos",motor.getCurrentPosition()*unitConversion);
            telemetry.update();
        }
    }
}
