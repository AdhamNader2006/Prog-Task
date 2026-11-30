/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vehicles;

public abstract class Vehicle {
    private String name;
    private double Maxspeed;
    private double acc;
    private double handling;
    private double speed;
    private double positionX;
    private double positionY;
    private double heading;

    public Vehicle(String name, double Maxspeed, double acc, double handling, double speed, double positionX, double positionY, double heading) {
        this.name = name;
        this.Maxspeed = Maxspeed;
        this.acc = acc;
        this.handling = handling;
        this.speed = speed;
        this.positionX = positionX;
        this.positionY = positionY;
        this.heading = heading;
        
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMaxspeed() {
        return Maxspeed;
    }

    public void setMaxspeed(double Maxspeed) {
        this.Maxspeed = Maxspeed;
    }
    public double getAcc() {
        return acc;
    }

    public void setAcc(double acc) {
        this.acc = acc;
    }

    public double getHandling() {
        return handling;
    }

    public void setHandling(double handling) {
        this.handling = handling;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getPositionX() {
        return positionX;
    }

    public void setPositionX(double positionX) {
        this.positionX = positionX;
    }

    public double getPositionY() {
        return positionY;
    }

    public void setPositionY(double positionY) {
        this.positionY = positionY;
    }

    public double getHeading() {
        return heading;
    }

    public void setHeading(double heading) {
        this.heading = heading;
    }
    public abstract void oncollision();
    public void accelerate(){
        this.setSpeed(Math.min(this.getSpeed()+this.getAcc(),this.getMaxspeed()));
    }
    public void brake(){
        this.setSpeed(Math.max(this.getSpeed()-this.getAcc(),0));
    }
    public void steer(double direction) {
    setHeading(getHeading() + (direction * getHandling()));
}
    public void move() {
    double radians = Math.toRadians(getHeading());

    setPositionX(getPositionX() + getSpeed() * Math.cos(radians));
    setPositionY(getPositionY() + getSpeed() * Math.sin(radians));
}
}
