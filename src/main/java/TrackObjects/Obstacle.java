/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package TrackObjects;

import Vehicles.Vehicle;

/**
 *
 * @author M YOSEF
 */
public class Obstacle extends TrackObject {

    private double impactStrength;
    private String obstacleType;

    public Obstacle(double impactStrength, String obstacleType,
                    double x, double y, double width, double height) {

        super(x, y, width, height);
        // An obstacle can only slow a vehicle down
        this.impactStrength = impactStrength > 0 ? impactStrength : 0;
        this.obstacleType = obstacleType;
    }

    public double getImpactStrength() {
        return impactStrength;
    }

    public String getObstacleType() {
        return obstacleType;
    }

    @Override
    public void applyEffect(Vehicle v) {

        if (isActive()) {

            double newSpeed = Math.max(0,
                    v.getSpeed() - impactStrength);

            v.setSpeed(newSpeed);

            deactivate();
        }
    }
}

    

