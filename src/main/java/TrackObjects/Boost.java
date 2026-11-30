package TrackObjects;
import Vehicles.Vehicle;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author M YOSEF
 */

public class Boost extends TrackObject {

      private double boostAmount;
    private double duration;

    public Boost(double boostAmount, double duration,
                 double x, double y, double width, double height) {

        super(x, y, width, height);
        this.boostAmount = boostAmount;
        this.duration = duration;
    }

    public double getBoostAmount() {
        return boostAmount;
    }

    public double getDuration() {
        return duration;
    }

    @Override
    public void applyEffect(Vehicle v) {

        if (isActive()) {

            v.activateBoost(boostAmount, duration);

            deactivate();
        }
    }
}


