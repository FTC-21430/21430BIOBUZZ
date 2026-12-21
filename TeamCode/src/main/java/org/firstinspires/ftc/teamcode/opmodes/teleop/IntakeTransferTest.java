package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;

@Utility
public class IntakeTransferTest extends LinearOpMode {
    TransferSystem transferSystem;
    Intake intake;

    @Override
    public void runOpMode() {
        intake = new Intake(hardwareMap, telemetry);
        transferSystem = new TransferSystem(hardwareMap, telemetry);
        waitForStart();
        while (opModeIsActive()) {
            if (gamepad1.crossWasPressed()) {
                transferSystem.spinForward();
            }
            if (gamepad1.squareWasPressed()) {
                transferSystem.spinReverse();
                if (gamepad1.circleWasPressed()) {
                    intake.goForward();
                }
                if (gamepad1.dpadUpWasPressed()) {
                    intake.goBackward();
                }
                if (gamepad1.left_trigger_pressed) {
                    intake.stopIntake();
                    transferSystem.stop();
                }
                if (gamepad1.right_trigger_pressed) {
                    intake.goForward();
                    transferSystem.spinForward();
                }
                if (gamepad1.rightBumperWasPressed()) {
                    intake.goBackward();
                    transferSystem.spinReverse();
                }
                intake.update();
                transferSystem.update();
            }
        }
    }
}
