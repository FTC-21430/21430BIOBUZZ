package org.firstinspires.ftc.teamcode.opmodes.utilities;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.subsystems.ElementCounting;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;

@Utility
public class ElementCountingTesting extends LinearOpMode {
    ElementCounting counter;
    Intake intake;
    TransferSystem transferSystem;

    @Override
    public void runOpMode(){

        ElapsedTime timer = new ElapsedTime();

        intake = new Intake(hardwareMap, telemetry);
        transferSystem = new TransferSystem(hardwareMap, telemetry);
        counter = new ElementCounting(hardwareMap, Robot.Alliance.RED);
        waitForStart();
        transferSystem.spinForward();
        intake.goForward();
        double millisecondsSinceLastElement = 0;

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        while(opModeIsActive()){




            transferSystem.update();
            intake.update();
            counter.update();
            counter.postTelemetry(telemetry);

            if (counter.isEjecting()){
                intake.goBackwardFor(0.5);
                counter.stopEjecting();
            }

            if (counter.beamBreakSensor.isRisen()){
                millisecondsSinceLastElement = timer.milliseconds();
                timer.reset();
            }
            telemetry.addData("%%MillisecondsSinceLast%%", millisecondsSinceLastElement);
            telemetry.update();
        }
    }
}
