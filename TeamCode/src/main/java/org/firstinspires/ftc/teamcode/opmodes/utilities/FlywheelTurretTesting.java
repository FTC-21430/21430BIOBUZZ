package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;
import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.Flywheel;
import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.NectarTurretLauncher;
import org.firstinspires.ftc.teamcode.robot.subsystems.launcher.PollenTurretLauncher;
@Utility
@Config
public class FlywheelTurretTesting extends LinearOpMode {
    TransferSystem transferSystem;
    Intake intake;
    PollenTurretLauncher pollenTurretLauncher;
    NectarTurretLauncher nectarTurretLauncher;
    Drivetrain drivetrain;
    public static double RPMPollen = 3160;
    public static double RPMNectar = 3160;
    public static double TurretPollen = 0;
    public static double TurretNectar = 0;

    @Override
    public void runOpMode() {
        transferSystem = new TransferSystem(hardwareMap,telemetry);
        intake = new Intake(hardwareMap,telemetry);
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        drivetrain = new Drivetrain(hardwareMap, telemetry, Robot.Alliance.RED, false);
        pollenTurretLauncher = new PollenTurretLauncher(hardwareMap,telemetry, new ElapsedTime());
        nectarTurretLauncher = new NectarTurretLauncher(hardwareMap,telemetry,new ElapsedTime());
        waitForStart();
        pollenTurretLauncher.home();
        nectarTurretLauncher.home();
        while (opModeIsActive()){
            if (gamepad1.right_trigger_pressed) {
                intake.goForward();
                transferSystem.spinForward();
            }
            if (gamepad1.left_trigger_pressed) {
                intake.stopIntake();
                transferSystem.stop();
            }
            pollenTurretLauncher.setFlywheelSpeed(RPMPollen);
            nectarTurretLauncher.setFlywheelSpeed(RPMNectar);

            pollenTurretLauncher.setTurretAngle(TurretPollen);
            nectarTurretLauncher.setTurretAngle(TurretPollen);

            pollenTurretLauncher.updatePIDFCoeffs();
            nectarTurretLauncher.updatePIDFCoeffs();
            pollenTurretLauncher.update();
            nectarTurretLauncher.update();
            transferSystem.update();
            intake.update();
            drivetrain.update();
            telemetry.update();
            telemetry.addData("PollenSpeed",pollenTurretLauncher.getFlywheelSpeed());
            telemetry.addData("NectarSpeed",nectarTurretLauncher.getFlywheelSpeed());
            telemetry.addData("PollenAngle",pollenTurretLauncher.getTurretAngle());
            telemetry.addData("NectarAngel",nectarTurretLauncher.getTurretAngle());
        }
    }
}

