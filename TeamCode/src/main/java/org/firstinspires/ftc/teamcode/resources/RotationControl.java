package org.firstinspires.ftc.teamcode.resources;

import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import java.util.ArrayList;
import java.util.List;

//This class is used to take the current angle and calculate what turn power you need to get there
@SuppressWarnings("unused")
public class RotationControl {
    //The turn Rate is used to determine the rate of turn you need
    public double turnRate;
    private double joystickPrevious;
    //The Angler Controller gets information from the PID Controller in order to figure out the values
    public PIDController angleController;
    //This function is used to establish the PID controller and setting the target angle

    //links classes
    private final ElapsedTime RUNTIME;
    private final Telemetry TELEMETRY;

    //makes it as an object

    /**
     * @param turnRate -
     * @param P - pCon
     * @param I - iCon
     * @param D -dCon
     * @param targetAngle - Which you are traveling too
     * @param telemetry - telemetry
     */
    public RotationControl(double turnRate, double P, double I, double D, double targetAngle, Telemetry telemetry) {
        this.turnRate = turnRate;
        angleController = new PIDController(P, I, D, new ElapsedTime());
        angleController.setTarget(targetAngle);
        RUNTIME = new ElapsedTime();
        this.TELEMETRY = telemetry;
    }

    //This is used to get the speed it needs to turn
    public double getOutputPower(double currentAngle) {
        angleController.update(currentAngle);

        TELEMETRY.addData("inputted angle", currentAngle);
        TELEMETRY.addData("output power", angleController.getPower());
        TELEMETRY.addData("target angle", angleController.getTarget());
        return angleController.getPower();
    }

    //This is a setter used to set what the PID values would be
    public void setPIDController(double P, double I, double D){
        angleController.updatePIDConstants(P, I, D);
    }

    //This is a getter used to what the actual values of these numbers would be
    public List<Double> getPIDController() {
        List<Double> Constants = new ArrayList<>();
        Constants.add(angleController.powerProportional);
        Constants.add(angleController.powerIntegral);
        Constants.add(angleController.powerDerivative);
        return Constants;
    }

    //This is used ot set the target angle we need to reach
    public void setTargetAngle(double targetAngle) {
        angleController.setTarget(targetAngle);
    }

    //This gets the target angle we need to reach
    public double getTargetAngle() {
        return angleController.getTarget();
    }

    //It changes values based on what the joystick tells it to do
    public void changeTargetByJoystick(double joystickValue, double currentAngle){
        final double REST_THRESHOLD = 0.1;
        if (Math.abs(joystickValue)<REST_THRESHOLD && Math.abs(joystickPrevious)>REST_THRESHOLD){
            angleController.setTarget(currentAngle);
        }else{
        angleController.setTarget(angleController.getTarget()+(-joystickValue*turnRate*getDeltaTime()));
        }
        joystickPrevious = joystickValue;
    }

    private double getDeltaTime() {
        double time = RUNTIME.milliseconds();
        RUNTIME.reset();
        return time;
    }
}