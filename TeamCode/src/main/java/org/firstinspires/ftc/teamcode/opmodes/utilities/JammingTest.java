package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.subsystems.ElementCounting;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;
@Utility
public class JammingTest extends LinearOpMode {
    Intake intake;
    TransferSystem transferSystem;
    ElementCounting elementCounting;
    Telemetry telemetry;
    BioBuzzRobot robot;
    private boolean isEjecting = false;
    public void runOpMode() {
        intake = new Intake(hardwareMap, telemetry);
        transferSystem = new TransferSystem(hardwareMap, telemetry);
        elementCounting = new ElementCounting(hardwareMap, Robot.Alliance.RED);
        robot = new BioBuzzRobot(hardwareMap,telemetry, Robot.Alliance.RED);

        waitForStart();
        while (opModeIsActive()) {
            if (elementCounting.getElementCount() > 4) {
                intake.goBackward();
            }
        }
    }
}