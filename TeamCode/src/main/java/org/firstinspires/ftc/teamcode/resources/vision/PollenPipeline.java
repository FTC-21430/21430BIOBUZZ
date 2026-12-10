package org.firstinspires.ftc.teamcode.resources.vision;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import java.util.ArrayList;
import org.openftc.easyopencv.OpenCvPipeline;

public class PollenPipeline extends OpenCvPipeline {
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
    int pollenDetected = 0;

    private Mat inputCircles = new Mat();

    @Override
    public Mat processFrame(Mat input) {

        // "Convert Color (#177)"
        Imgproc.cvtColor(input, inputHSV, Imgproc.COLOR_RGB2HSV);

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
        for(int x = 0 ; x < houghCirclesMat.cols() ; x++) {
            double[] circle = houghCirclesMat.get(0, x);
            Point p = new Point(((int) (circle[0])), ((int) (circle[1])));
            int c = ((int) (circle[2]));

            houghCirclesList.add(new Circle(p, c));
        }

        // "Draw Circles (#186)"
        input.copyTo(inputCircles);
        for(Circle circle : houghCirclesList) {
            Imgproc.circle(inputCircles, circle.center, ((int) (circle.radius)), lineColor, 3);
        }

        return inputCircles;
    }

    static class Circle {
        final Point center;
        final double radius;

        Circle(Point center, float radius) {
            this.center = center;
            this.radius = radius;
        }
    }
    public int getPollenDetected(){
        return pollenDetected;
    }
}