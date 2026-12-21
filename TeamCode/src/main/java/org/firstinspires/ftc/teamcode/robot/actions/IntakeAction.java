package org.firstinspires.ftc.teamcode.robot.actions;

import com.broombots.sweep.Classes.Pos2D;
import com.broombots.sweep.Classes.SWEEPAction;

import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
@SuppressWarnings("unused")
public class IntakeAction extends SWEEPAction {
    public IntakeAction(BioBuzzRobot robot, Pos2D pos2D, double time, double range, double waitTime){
        super(robot, pos2D, time, range, waitTime);
    }
    /**
     * Standard Action, Triggers without condition, used in Teleop
     * @param robot the robot that the action will be triggered on
     */
    public IntakeAction(BioBuzzRobot robot){
        super(robot);
    }

    @Override
    public void execute() {
        // This is where you would put the code that you want to run when this action is executed
    }
    @Override
    public void process(){
        // double check position of the target hive
        // use localization packet to set the angle of the turrets
        // have gates closed, but launchers are ready to go at moments notice
        // continue to intake and transfer, ensuring we stay within the 4 ball limit
    }
    @Override public boolean completion(){
        // This is where you would put the code that you want to run to check if this action is complete
        return true; // Action is complete
    }
    @Override
    public boolean interrupt(){
        // nothing
        return true;
    }
    @Override public void end(){
        // This is where you would put the code that you want to run when this action is completed
    }
}
