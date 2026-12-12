package org.firstinspires.ftc.teamcode.robot.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferSystem;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class IntakeTest {
    @Mock
    private HardwareMap mockHardwareMap;
    @Mock
    private DcMotorEx mockMotor;
    @Mock
    private Telemetry mockTelemetry;
    @Mock
    private ElapsedTime mockRuntime;
    private Intake intake;
    private final double motorPower = 0;

    //This is the setup for the entire test class
    @Before
    public void setup() {
        when(mockHardwareMap.get(DcMotorEx.class, "intakeMotor")).thenReturn(mockMotor);
        intake = new Intake(mockHardwareMap, mockTelemetry, mockRuntime);
    }
    @Test
    public void go_Forward() throws InterruptedException {
        intake.goForward();
        intake.update();
        verify(mockMotor).setPower(1);
    }

    @Test
    public void go_Backward() throws InterruptedException {
        intake.goBackward();
        intake.update();
        verify(mockMotor).setPower(-1);
    }
    @Test
    public void spin_isItStopped() {
        intake.stopIntake();
        verify(mockMotor).setPower(0);
    }
    @Test
    public void postTelemetry_sendsDirectionToTelemetry(){
        intake.update();
        intake.postTelemetry();
        verify(mockTelemetry).addLine("----INTAKE");
        verify(mockTelemetry).addData("Motor Power",motorPower);
    }
}
