package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Utility;

import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;

//@Utility
@Config
@TeleOp
public class TransferSystemTest extends LinearOpMode {
    private TransferSystem transferSystem;
    private final double constantMotorSpeed = 1;
    private double motorPower = 0;

    public void initTransferSystem(){
        transferSystem = new TransferSystem(hardwareMap,telemetry);
    }
    @Override
    public void runOpMode() throws InterruptedException {
        initTransferSystem();
        waitForStart();
        while (opModeIsActive()){
            transferSystem.update();
            if(gamepad1.squareWasPressed()){
                transferSystem.spinForward();
            }
            if(gamepad1.circleWasPressed()){
                transferSystem.spinReverse();
            }
            if(gamepad1.triangleWasPressed()){
                transferSystem.stop();
            }
            transferSystem.postTelemetry();
        }
    }
}
