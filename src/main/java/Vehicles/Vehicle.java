/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vehicles;

import java.util.ArrayList;
import java.util.List;

public abstract class Vehicle {
    private String name;
    private double Maxspeed;
    private double acc;
    private double handling;
    private double speed;
    private double positionX;
    private double positionY;
    private double heading;
    private final List<ActiveBoost> boosts = new ArrayList<>();
    private long steeringDisabledUntil = 0;

    // Effect clock: starts at 0 for every vehicle and stops while the game is paused
    private final long clockStart = System.nanoTime();
    private long pausedTime = 0;
    private long pauseStart = 0;
    private boolean effectsPaused = false;

    // One active boost. Every boost keeps its own amount and end time
    private static class ActiveBoost {
        private final double amount;
        private final long endTime;

        private ActiveBoost(double amount, long endTime) {
            this.amount = amount;
            this.endTime = endTime;
        }
    }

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

    // amount = extra speed, duration = seconds. Invalid values are ignored
    public void activateBoost(double amount, double duration) {
        if (!(amount > 0) || Double.isInfinite(amount) || !(duration > 0)) {
            return;
        }
        updateEffects();
        long endTime = endTimeAfter(duration);
        // A weaker boost that ends sooner is no longer needed
        boosts.removeIf(boost -> boost.amount <= amount && boost.endTime <= endTime);
        boosts.add(new ActiveBoost(amount, endTime));
        double boostedSpeed = Math.min(getSpeed() + amount, getMaxspeed() + currentBoost());
        setSpeed(Math.max(getSpeed(), boostedSpeed)); // a boost never slows the car
    }

    public void setHeading(double heading) {
        this.heading = heading;
    }

    // Ends the boosts whose time is up. Also called by accelerate, brake and move
    public void updateEffects() {
        long now = effectClock();
        boolean boostEnded = boosts.removeIf(boost -> now >= boost.endTime);
        if (boostEnded) {
            setSpeed(Math.min(getSpeed(), getMaxspeed() + currentBoost()));
        }
    }

    // Call when the game is paused, so boosts and steering locks don't run out
    public void pauseEffects() {
        if (!effectsPaused) {
            pauseStart = System.nanoTime();
            effectsPaused = true;
        }
    }

    // Call when the game continues
    public void resumeEffects() {
        if (effectsPaused) {
            pausedTime += System.nanoTime() - pauseStart;
            effectsPaused = false;
        }
    }

    private long effectClock() {
        long realTime = effectsPaused ? pauseStart : System.nanoTime();
        return realTime - clockStart - pausedTime;
    }

    private long endTimeAfter(double seconds) {
        long now = effectClock();
        double length = seconds * 1_000_000_000.0;
        return length >= Long.MAX_VALUE - now ? Long.MAX_VALUE : now + (long) length;
    }

    // The strongest boost that is still active
    private double currentBoost() {
        long now = effectClock();
        double strongest = 0;
        for (ActiveBoost boost : boosts) {
            if (now < boost.endTime) {
                strongest = Math.max(strongest, boost.amount);
            }
        }
        return strongest;
    }

    public abstract void oncollision();

    public void accelerate() {
        updateEffects();
        setSpeed(Math.min(getSpeed() + getAcc(), getMaxspeed() + currentBoost()));
    }

    // duration = seconds. A shorter lock never cuts a longer one
    public void disableSteering(double duration) {
        if (!(duration > 0)) {
            return;
        }
        steeringDisabledUntil = Math.max(steeringDisabledUntil, endTimeAfter(duration));
    }

    public void brake(){
        updateEffects();
        this.setSpeed(Math.max(this.getSpeed()-this.getAcc(),0));
    }

    public void steer(double direction) {
        if (effectClock() < steeringDisabledUntil) {
            return;
        }
        setHeading(getHeading() + (direction * getHandling()));
    }

    public void move() {
    updateEffects();
    double radians = Math.toRadians(getHeading());

    setPositionX(getPositionX() + getSpeed() * Math.cos(radians));
    setPositionY(getPositionY() + getSpeed() * Math.sin(radians));
}
}
