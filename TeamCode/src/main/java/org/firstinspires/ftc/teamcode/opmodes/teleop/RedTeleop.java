package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.automation.vision.HiveAprilTagsPortal;

@TeleOp (group = "Competition")
public class RedTeleop extends GeneralCompetitionTeleop {
   public RedTeleop(){
       super(Robot.Alliance.RED);
   }
   @Override
   public void manualCellUpdate(){
       if (inputs.get("leftCell").isPressed()){
           robot.setTargetCell(HiveAprilTagsPortal.CELLS.RED_NEGATIVE);
       }
       if (inputs.get("rightCell").isPressed()){
           robot.setTargetCell(HiveAprilTagsPortal.CELLS.RED_POSITIVE);
       }
   }
}
