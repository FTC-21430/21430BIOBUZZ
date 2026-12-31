package org.firstinspires.ftc.teamcode.resources;

public class Vector2D {
    private final double x, y;
    public Vector2D(double x, double y){
        this.x = x;
        this.y = y;
    }
    public double getX(){
        return x;
    }
    public double getY(){
        return y;
    }
    public double getAngleDegrees(){
        return Math.toDegrees(Math.atan2(y,x));
    }
    public double getAngleRadians(){
        return Math.atan2(y,x);
    }
    public double getMagnitude(){
        // Distance formula with zero offset
        return Math.sqrt(Math.pow(x,2.0)+Math.pow(y,2.0));
    }
    public void rotateBy(double degrees){
        double resultingX = getMagnitude() * Math.cos(Math.toRadians(getAngleDegrees() + degrees));
        double resultingY = getMagnitude() * Math.sin(Math.toRadians(getAngleDegrees() + degrees));
    }
}
