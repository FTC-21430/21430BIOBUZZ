package org.firstinspires.ftc.teamcode.resources.vision.processor;

import android.graphics.Canvas;

import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.firstinspires.ftc.teamcode.resources.vision.PollenPipeline;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.opencv.core.Mat;

public class TestingProcessor implements VisionProcessor {
    private final PollenPipeline pollenPipeline = new PollenPipeline();
    private volatile int pollenDetected = 0;

    @Override
    public void init(int width, int height, CameraCalibration calibration) {
    }

    @Override
    public Object processFrame(Mat frame, long captureTimeNanos) {
        Mat output = pollenPipeline.processFrame(frame);
        pollenDetected = pollenPipeline.getPollenDetected();
        output.copyTo(frame);
        return pollenDetected;
    }

    @Override
    public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight,
                            float scaleBmpPxToCanvasPx, float scaleCanvasDensity, Object userContext) {
    }

    public int getPollenDetected() {
        return pollenDetected;
    }
}