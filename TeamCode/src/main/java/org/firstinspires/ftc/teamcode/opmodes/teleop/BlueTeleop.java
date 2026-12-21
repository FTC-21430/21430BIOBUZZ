package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
@SuppressWarnings("unused")
@TeleOp (group = "Competition")
public class BlueTeleop extends GeneralCompetitionTeleop {
   public BlueTeleop(){
       super(Robot.Alliance.BLUE);
   }
}
