package org.firstinspires.ftc.teamcode.robot.subsystems;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.Assert.assertEquals;

import com.broombots.sweep.Classes.Robot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DrivetrainTest {

    @Mock
    private HardwareMap hardwareMap;
    @Mock
    private DcMotor FLMotor;
    @Mock
    private DcMotor FRMotor;
    @Mock
    private DcMotor BLMotor;
    @Mock
    private DcMotor BRMotor;
    @Mock
    private Telemetry telemetry;
    private Drivetrain drivetrain;
    private DcMotor[] MOTORS;

    @Before
    public void setUp() {
        MOTORS = new DcMotor[]{FLMotor, FRMotor, BLMotor, BRMotor};
        when(hardwareMap.get(DcMotor.class, "fl")).thenReturn(FLMotor);
        when(hardwareMap.get(DcMotor.class, "fr")).thenReturn(FRMotor);
        when(hardwareMap.get(DcMotor.class, "bl")).thenReturn(BLMotor);
        when(hardwareMap.get(DcMotor.class, "br")).thenReturn(BRMotor);

        drivetrain = new Drivetrain(hardwareMap, telemetry, Robot.Alliance.RED, true);
    }

    @Test
    public void constructorGetsAllFourMotorsByName() {
        verify(hardwareMap).get(DcMotor.class, "fl");
        verify(hardwareMap).get(DcMotor.class, "fr");
        verify(hardwareMap).get(DcMotor.class, "bl");
        verify(hardwareMap).get(DcMotor.class, "br");
    }

    @Test
    public void constructorSetsZeroPowerBehaviorToBrake() {
        for (DcMotor motor : MOTORS) {
            verify(motor).setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
    }

    @Test
    public void updateSetsEqualPowerForForwardInput() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(1, 0, 0);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            verify(motor).setPower(1);
        }
        drivetrain.updateMovementVector(-1, 0, 0);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            verify(motor).setPower(-1);
        }
    }

    @Test
    public void updateAppliesMecanumSignsForStrafeInput() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(0, 1, 0);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            if (motor == FLMotor || motor == BRMotor) {
                verify(motor).setPower(1);
            } else {
                verify(motor).setPower(-1);

            }
        }
        drivetrain.updateMovementVector(0, -1, 0);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            if (motor == FLMotor || motor == BRMotor) {
                verify(motor).setPower(-1);
            } else {
                verify(motor).setPower(1);
            }
        }
    }

    @Test
    public void updateAppliesMecanumSignsForRotationInput() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(0, 0, 1);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            if (motor == FLMotor || motor == BLMotor) {
                verify(motor).setPower(1);
            } else {
                verify(motor).setPower(-1);
            }
        }
        drivetrain.updateMovementVector(0, 0, -1);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            if (motor == FLMotor || motor == BLMotor) {
                verify(motor).setPower(-1);
            } else {
                verify(motor).setPower(1);
            }
        }
    }

    @Test
    public void updateNormalizesCombinedInputs() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(1, 1, 1);
        drivetrain.update();
        verify(FLMotor).setPower(1);
        verify(FRMotor).setPower(-1 / 3.0);
        verify(BLMotor).setPower(1 / 3.0);
        verify(BRMotor).setPower(1 / 3.0);
        drivetrain.updateMovementVector(-1, -1, -1);
        drivetrain.update();
        verify(FLMotor).setPower(-1);
        verify(FRMotor).setPower(1 / 3.0);
        verify(BLMotor).setPower(-1 / 3.0);
        verify(BRMotor).setPower(-1 / 3.0);
    }

    @Test
    public void updatePreservesPowerForInputsBelowMaximum() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(0.25, 0.25, 0.25);
        drivetrain.update();
        verify(FLMotor).setPower(0.75);
        verify(FRMotor).setPower(-0.25);
        verify(BLMotor).setPower(0.25);
        verify(BRMotor).setPower(0.25);
        drivetrain.updateMovementVector(-0.25, -0.25, -0.25);
        drivetrain.update();
        verify(FLMotor).setPower(-0.75);
        verify(FRMotor).setPower(0.25);
        verify(BLMotor).setPower(-0.25);
        verify(BRMotor).setPower(-0.25);
    }

    @Test
    public void updateSetsZeroPowerForZeroInput() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(0, 0, 0);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            verify(motor).setPower(0);
        }
    }

    @Test
    public void updateTransformsInputWhenFieldCentricDrivingIsEnabled() {
        drivetrain.enableFieldCentricDriving(true);
        drivetrain.updateMovementVector(1, 0, 0, 45);

        drivetrain.update();

        assertMotorPower(FLMotor, 1);
        assertMotorPower(FRMotor, 0);
        assertMotorPower(BLMotor, 0);
        assertMotorPower(BRMotor, 1);
    }

    private void assertMotorPower(DcMotor motor, double expectedPower) {
        ArgumentCaptor<Double> powerCaptor = ArgumentCaptor.forClass(Double.class);
        verify(motor).setPower(powerCaptor.capture());
        assertEquals(expectedPower, powerCaptor.getValue(), 1e-9);
    }

    @Test
    public void setDisabledStopsAllMotorsWhenDisabled() {
        drivetrain.setDisabled(true);
        drivetrain.updateMovementVector(1, 1, 1);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            verify(motor).setPower(0);
        }
    }

    @Test
    public void updateResumesDrivingAfterReenabled() {

        drivetrain.setDisabled(true);
        drivetrain.updateMovementVector(1, 1, 1);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            verify(motor).setPower(0);
        }
        drivetrain.setDisabled(false);
        drivetrain.updateMovementVector(1, 0, 0);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            verify(motor).setPower(1);
        }
    }

    @Test
    public void rotationInputIsUsedDirectlyWithoutRotationControl() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(0, 0, 0.5, 30);
        drivetrain.update();
        assertMotorPower(FLMotor, 0.5);
        assertMotorPower(FRMotor, -0.5);
        assertMotorPower(BLMotor, 0.5);
        assertMotorPower(BRMotor, -0.5);
    }

    @Test
    public void initRotationControlMakesRotationInputTargetAnAngleInsteadOfAPower() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.updateMovementVector(0, 0, 1, 0);
        drivetrain.update();
        // Target moves to 10 degrees; with the robot at 0 the P-only output is 0.1, not the raw input of 1.
        assertMotorPower(FLMotor, 0.1);
        assertMotorPower(FRMotor, -0.1);
        assertMotorPower(BLMotor, 0.1);
        assertMotorPower(BRMotor, -0.1);
    }

    @Test
    public void rotationControlOutputIsZeroWhenRobotIsAtTarget() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.updateMovementVector(0, 0, 1, 0);
        drivetrain.updateMovementVector(0, 0, 0, 10);
        drivetrain.update();
        for (DcMotor motor : MOTORS) {
            assertEquals(0, lastPowerSet(motor), 1e-9);
        }
    }

    @Test
    public void rotationControlAccumulatesTargetAcrossUpdates() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.updateMovementVector(0, 0, 0.5, 0);
        drivetrain.update();
        assertEquals(0.05, lastPowerSet(FLMotor), 1e-9);
        drivetrain.updateMovementVector(0, 0, 0.5, 0);
        drivetrain.update();
        assertEquals(0.1, lastPowerSet(FLMotor), 1e-9);
    }

    @Test
    public void rotationControlHoldsTargetWhenNoRotationInputIsGiven() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.updateMovementVector(0, 0, 1, 0);
        drivetrain.updateMovementVector(0, 0, 0, 0);
        drivetrain.update();
        // Target stays at 10 degrees while the robot is at 0, so power is still 0.1.
        assertEquals(0.1, lastPowerSet(FLMotor), 1e-9);
    }

    @Test
    public void disableAutomatedRotationControlRestoresRawRotationInput() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.disableAutomatedRotationControl();
        drivetrain.updateMovementVector(0, 0, 0.5, 0);
        drivetrain.update();
        assertMotorPower(FLMotor, 0.5);
    }

    @Test
    public void enableAutomatedRotationControlReactivatesAfterDisable() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.disableAutomatedRotationControl();
        drivetrain.enableAutomatedRotationControl();
        drivetrain.updateMovementVector(0, 0, 1, 0);
        drivetrain.update();
        assertMotorPower(FLMotor, 0.1);
    }

    @Test
    public void enableAutomatedRotationControlDoesNothingBeforeInit() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.enableAutomatedRotationControl();
        drivetrain.updateMovementVector(0, 0, 0.5, 0);
        drivetrain.update();
        assertMotorPower(FLMotor, 0.5);
    }

    @Test
    public void updatePIDConstantsChangesRotationControlOutput() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.updatePIDConstants(0.02, 0, 0);
        drivetrain.updateMovementVector(0, 0, 1, 0);
        drivetrain.update();
        assertMotorPower(FLMotor, 0.2);
    }

    @Test
    public void setTargetAngleSetsTheAngleTheControllerHolds() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.setTargetAngle(10);
        drivetrain.updateMovementVector(0, 0, 0, 0);
        drivetrain.update();
        assertMotorPower(FLMotor, 0.1);
    }

    @Test
    public void setTargetAngleIsUsedAsBaseForRotationInput() {
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.initRotationControl(0.01, 0, 0, 10);
        drivetrain.setTargetAngle(10);
        drivetrain.updateMovementVector(0, 0, 1, 0);
        drivetrain.update();
        // Target moves from 10 to 20 degrees, so the robot at 0 gives a P-only output of 0.2.
        assertMotorPower(FLMotor, 0.2);
    }

    @Test
    public void setTargetAngleBeforeInitDoesNotThrow() {
        drivetrain.setTargetAngle(10);
        drivetrain.enableFieldCentricDriving(false);
        drivetrain.updateMovementVector(0, 0, 0.5, 0);
        drivetrain.update();
        assertMotorPower(FLMotor, 0.5);
    }

    private double lastPowerSet(DcMotor motor) {
        ArgumentCaptor<Double> powerCaptor = ArgumentCaptor.forClass(Double.class);
        verify(motor, atLeastOnce()).setPower(powerCaptor.capture());
        return powerCaptor.getValue();
    }
}
