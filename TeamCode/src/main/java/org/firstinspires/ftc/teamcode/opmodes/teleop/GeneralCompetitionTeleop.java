package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.BioBuzzInputManager;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;

public abstract class GeneralCompetitionTeleop extends LinearOpMode {

    final Robot.Alliance alliance;

    public GeneralCompetitionTeleop(Robot.Alliance alliance){
        this.alliance = alliance;
    }

    @Override
    public void runOpMode(){
        BioBuzzInputManager inputs = new BioBuzzInputManager(gamepad1,gamepad2);
        BioBuzzRobot robot = new BioBuzzRobot(hardwareMap, telemetry, alliance);
        robot.initialize();
        robot.getDrivetrain().enableFieldCentricDriving(true);
        if (blackboard.containsKey("localization")){
            LocalizationPacket packet = (LocalizationPacket) blackboard.remove("localization");
            assert packet != null;
            robot.localization.overrideLocalization(packet.getX(),packet.getY(),packet.getYaw());
        }

        waitForStart();
        while (opModeIsActive()){
            // action / robot state control

            // drive control
            if (inputs.get("slow").getState()) {
                inputs.setDriveScalar(0.6);
            } else {
                inputs.setDriveScalar(1);
            }
            robot.getDrivetrain().updateMovementVector(inputs.getAnalog("drive forward").getValue(), inputs.getAnalog("drive strafe").getValue(), inputs.getAnalog("drive turn").getValue(),robot.localization.getLocalizationPacket().getYaw());

            // wrap up
            robot.teleopUpdate();
        }
    }
}
