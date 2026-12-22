package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.automation.vision.HiveAprilTagsPortal;

@TeleOp (group = "Competition")
public class BlueTeleop extends GeneralCompetitionTeleop {
   public BlueTeleop(){
       super(Robot.Alliance.BLUE);
   }
    @Override
    public void manualCellUpdate(){
        if (inputs.get("leftCell").isPressed()){
            robot.setTargetCell(HiveAprilTagsPortal.CELLS.BLUE_POSITIVE);
        }
        if (inputs.get("rightCell").isPressed()){
            robot.setTargetCell(HiveAprilTagsPortal.CELLS.BLUE_NEGATIVE);
        }
    }
}
