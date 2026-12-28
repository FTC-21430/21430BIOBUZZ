package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.broombots.sweep.Classes.LocalizationPacket;
import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.opmodes.inputmanagement.BioBuzzInputManager;
import org.firstinspires.ftc.teamcode.robot.BioBuzzRobot;
import org.firstinspires.ftc.teamcode.robot.ShootingControl;

import java.util.ArrayList;

public abstract class GeneralCompetitionTeleop extends LinearOpMode {

    final Robot.Alliance alliance;

    // Driver alert state
    private final ElapsedTime driverAlertTimer = new ElapsedTime(); // measures time since the current rumble pulse started
    private final ArrayList<Double> driverAlertQueue = new ArrayList<>(); // pending rumble pulses, each stored as its duration in seconds
    private double driverAlertTimeout = 0.0; // seconds to wait before starting the next queued pulse (twice the current pulse length)
    private int alertsTriggered = 0; // number of alert stages fired so far; used to make sure each stage fires only once

    // Match-time thresholds for driver alerts (match is 120 seconds, measured by getRuntime())
    private static final double flowerOpenAlertTime = 120-62; // seconds, or with 62 seconds left in the match
    private static final double endOfMatchAlertTime1 = 120-15; // seconds, 15 seconds left
    private static final double endOfMatchAlertTime2 = 120-10; // seconds, 10 seconds left
    private static final double endOfMatchAlertTime3 = 120-5; //seconds, 5 seconds left
    public BioBuzzInputManager inputs;
    public BioBuzzRobot robot;
    public GeneralCompetitionTeleop(Robot.Alliance alliance){
        this.alliance = alliance;
    }

    @Override
    public void runOpMode(){
        inputs = new BioBuzzInputManager(gamepad1,gamepad2);
        robot = new BioBuzzRobot(hardwareMap, telemetry, alliance);
        driverAlertQueue.clear();
        robot.initialize(true);
        robot.getDrivetrain().enableFieldCentricDriving(true);
        if (blackboard.containsKey("localization")){
            LocalizationPacket packet = (LocalizationPacket) blackboard.remove("localization");
            assert packet != null;
            robot.localization.overrideLocalization(packet.getX(),packet.getY(),packet.getYaw());
        }

        waitForStart();
        resetRuntime();
        while (opModeIsActive()){
//            // Driver alert triggers: each stage fires once, in order, based on alertsTriggered
//            if (getRuntime() >= flowerOpenAlertTime && alertsTriggered == 0){
//                createDriverAlert(0.7,2); // flower open: two 0.7s rumbles
//            }
//            if (getRuntime() >= endOfMatchAlertTime1 && alertsTriggered == 1){
//                createDriverAlert(0.5,1); // 15s left: one 0.5s rumble
//            }
//            if (getRuntime() >= endOfMatchAlertTime2 && alertsTriggered == 2){
//                createDriverAlert(0.8,2); // 10s left: two 0.8s rumbles
//            }
//            if (getRuntime() >= endOfMatchAlertTime3 && alertsTriggered == 3){
//                createDriverAlert(1, 5); // 5s left: five 1s rumbles
//            }
//            // Plays the next queued rumble when the previous one has finished
//            updateDriverAlerts();
            checkManualOdometryOverride();

            // action / robot state control
            robot.getBallControl().intaking = inputs.get("intake").getState();
            robot.getBallControl().launching = inputs.get("launch").getState();

            if (gamepad1.crossWasPressed()){
                robot.getBallControl().setBallCount(0);
            }

            if(inputs.get("resetHeading").isPressed()){
                robot.resetYaw();
            }

            // Choose which turret stream to have enabled

            if (inputs.get("launchPollen").getState() && !inputs.get("launchNectar").getState()){
                robot.getBallControl().shootingControl.selectShootingMode(ShootingControl.ShootingMode.ACTIVE_POLLEN);
            } else if (!inputs.get("launchPollen").getState() && inputs.get("launchNectar").getState()) {
                robot.getBallControl().shootingControl.selectShootingMode(ShootingControl.ShootingMode.ACTIVE_NECTAR);
            } else {
                robot.getBallControl().shootingControl.selectShootingMode(ShootingControl.ShootingMode.ACTIVE_ALL);
            }


            if (gamepad1.x){
                robot.getBallControl().setBallCount(0);
            }

            // Select target cell
            manualCellUpdate();


            // drive control
            if (inputs.get("slow").getState()) {
                inputs.setDriveScalar(0.6);
            } else {
                inputs.setDriveScalar(1);
            }
            robot.getDrivetrain().updateMovementVector(-inputs.getAnalog("driveForward").getValue(), inputs.getAnalog("driveStrafe").getValue(), inputs.getAnalog("driveTurn").getValue(),robot.localization.getLocalizationPacket().getYaw());

            robot.getBallControl().elementCounting.postTelemetry(telemetry);

            // wrap up
            robot.teleopUpdate();
        }
    }
    public abstract void manualCellUpdate();

    /**
     * Queues a driver alert to be played on both gamepads rumble motors.
     * Invalid (non-finite or non-positive) times are ignored and do not advance the alert stage.
     *
     * @param time rumble length of each pulse, in seconds
     * @param repeats number of pulses to queue
     */
    public void createDriverAlert(double time, int repeats){
        if (!Double.isFinite(time) || time <= 0) return;

        for (int i =0; i < repeats; i++){
            driverAlertQueue.add(time);
        }
        alertsTriggered++;
        driverAlertTimer.reset();
    }

    /**
     * Updates and cycles through the queued driver alerts made by createDriverAlert().
     * Call once per loop. Starts the next queued pulse only after the previous pulse's wait has elapsed.
     */
    public void updateDriverAlerts(){
        if (!driverAlertQueue.isEmpty() && driverAlertTimer.seconds() >= driverAlertTimeout){
            double time = driverAlertQueue.remove(0);
            driverAlertTimeout = time*2;
            driverAlertTimer.reset();

            time *= 1e3; // convert to milliseconds
            gamepad1.rumble((int)time); // start effect on 1
            gamepad2.rumble((int)time); // start effect on 2
        }
    }

    public abstract void checkManualOdometryOverride();
}
