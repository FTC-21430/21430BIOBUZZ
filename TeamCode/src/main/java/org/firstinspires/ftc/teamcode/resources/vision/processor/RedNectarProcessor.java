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

public class RedNectarProcessor implements VisionProcessor {
    public Scalar lineColor = new Scalar(65, 255.0, 255, 0.0);

    private Mat inputHSV = new Mat();

    private Mat inputHSVRoi = null;

    public Scalar lowerHSV = new Scalar(148.0, 65.0, 136.0, 0.0);
    public Scalar upperHSV = new Scalar(190.0, 255.0, 255.0, 0.0);
    private Mat hsvThreshold = new Mat();

    private Mat houghCirclesMat = new Mat();
    private ArrayList<Circle> houghCirclesList = new ArrayList<>();
    public double houghCirclesMinDistance = 40.0;
    public int houghCirclesMinRadius = 10;
    public int houghCirclesMaxRadius = 42;
    public double houghCirclesParam1 = 100.0;
    public double houghCirclesParam2 = 42.0;
    public double houghCirclesDownscale = 3.0;
    private int redNectarDetected;
    private boolean isRedNectarDetected;

    private Mat inputCircles = new Mat();

    @Override
    public void init(int width, int height, CameraCalibration calibration) {
    }

    @Override
    public Mat processFrame(Mat frame, long captureTimeNanos) {

        // "Convert Color (#183)"
        Imgproc.cvtColor(frame, inputHSV, Imgproc.COLOR_RGB2HSV);

        // "Extract Region (#182)"
        if(inputHSVRoi != null) {
            inputHSVRoi.release();
        }

        Rect regionRect = new Rect(94, 120, 184, 60);
        if(regionRect != null) {
            this.inputHSVRoi = inputHSV.submat(regionRect);
        } else {
            this.inputHSVRoi = inputHSV;
        }

        // "Color Threshold (#177)"
        inputHSVRoi.copyTo(hsvThreshold);
        Core.inRange(hsvThreshold, lowerHSV, upperHSV, hsvThreshold);

        // "Hough Circles (#184)"
        houghCirclesMat.release();
        houghCirclesList.clear();

        Imgproc.HoughCircles(hsvThreshold, houghCirclesMat, Imgproc.HOUGH_GRADIENT, houghCirclesDownscale, houghCirclesMinDistance, houghCirclesParam1, houghCirclesParam2, houghCirclesMinRadius, houghCirclesMaxRadius);
        redNectarDetected = houghCirclesMat.cols();
        isRedNectarDetected = 0 != houghCirclesMat.cols();

        for(int x = 0 ; x < houghCirclesMat.cols() ; x++) {
            double[] circle = houghCirclesMat.get(0, x);

            Point p = new Point(((int) (circle[0])), ((int) (circle[1])));
            int c = ((int) (circle[2]));

            houghCirclesList.add(new Circle(p, c));
        }

        // "Draw Circles (#185)"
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

    public int getRedNectarDetectedDetected() {
        return redNectarDetected;
    }
    public boolean isRedNectarDetected() {
        return isRedNectarDetected;
    }
}