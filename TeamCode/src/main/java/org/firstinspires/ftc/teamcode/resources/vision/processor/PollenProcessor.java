package org.firstinspires.ftc.teamcode.resources.vision.processor;

import android.graphics.Canvas;

import org.firstinspires.ftc.robotcore.internal.camera.calibration.CameraCalibration;
import org.firstinspires.ftc.vision.VisionProcessor;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Point;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.imgproc.Imgproc;

import java.util.ArrayList;

public class PollenProcessor implements VisionProcessor {
    private int pollenDetected = 0;
    public Scalar lineColor = new Scalar(65.0, 255.0, 255.0, 0.0);
    private Mat inputHSV = new Mat();

    private Mat inputHSVRoi = null;

    public Scalar lowerHSV = new Scalar(19.0, 26.0, 165.0, 0.0);
    public Scalar upperHSV = new Scalar(45.0, 255.0, 255.0, 0.0);
    private Mat hsvThreshold = new Mat();

    private Mat houghCirclesMat = new Mat();
    private ArrayList<Circle> houghCirclesList = new ArrayList<>();
    public double houghCirclesMinDistance = 20.0;
    public int houghCirclesMinRadius = 11;
    public int houghCirclesMaxRadius = 19;
    public double houghCirclesParam1 = 100.0;
    public double houghCirclesParam2 = 24.0;
    public double houghCirclesDownscale = 2.0;
    private boolean isPollenDetected;
    private Mat inputCircles = new Mat();

    @Override
    public void init(int width, int height, CameraCalibration calibration) {
    }

    @Override
    public Object processFrame(Mat frame, long captureTimeNanos) {
        // "Convert Color (#177)"
        Imgproc.cvtColor(frame, inputHSV, Imgproc.COLOR_RGB2HSV);

        // "Extract Region (#178)"
        if(inputHSVRoi != null) {
            inputHSVRoi.release();
        }

        Rect regionRect = new Rect(94, 120, 184, 60);
        if(regionRect != null) {
            this.inputHSVRoi = inputHSV.submat(regionRect);
        } else {
            this.inputHSVRoi = inputHSV;
        }

        // "Color Threshold (#176)"
        inputHSVRoi.copyTo(hsvThreshold);
        Core.inRange(hsvThreshold, lowerHSV, upperHSV, hsvThreshold);

        // "Hough Circles (#179)"
        houghCirclesMat.release();
        houghCirclesList.clear();

        Imgproc.HoughCircles(hsvThreshold, houghCirclesMat, Imgproc.HOUGH_GRADIENT, houghCirclesDownscale, houghCirclesMinDistance, houghCirclesParam1, houghCirclesParam2, houghCirclesMinRadius, houghCirclesMaxRadius);
        pollenDetected = houghCirclesMat.cols();
        isPollenDetected = 0 != houghCirclesMat.cols();
        for(int x = 0 ; x < houghCirclesMat.cols() ; x++) {
            double[] circle = houghCirclesMat.get(0, x);
            Point p = new Point(((int) (circle[0])), ((int) (circle[1])));
            int c = ((int) (circle[2]));

            houghCirclesList.add(new Circle(p, c));
        }

        // "Draw Circles (#186)"
        frame.copyTo(inputCircles);
        for(Circle circle : houghCirclesList) {
            Imgproc.circle(inputCircles, circle.center, ((int) (circle.radius)), lineColor, 3);
        }

        return inputCircles;
    }

    @Override
    public void onDrawFrame(Canvas canvas, int onscreenWidth, int onscreenHeight,
                            float scaleBmpPxToCanvasPx, float scaleCanvasDensity, Object userContext) {
    }
    static class Circle {
        final Point center;
        final double radius;

        Circle(Point center, float radius) {
            this.center = center;
            this.radius = radius;
        }
    }

    public int getPollenDetected() {
        return pollenDetected;
    }
    public boolean isPollenDetected(){
        return isPollenDetected;
    }
}