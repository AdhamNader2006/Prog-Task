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
public class oilspill extends TrackObject {

    private double duration;

    public oilspill(double duration,
                    double x, double y, double width, double height) {

        super(x, y, width, height);
        this.duration = duration;
    }

    public double getDuration() {
        return duration;
    }

    // The oil stays on the track, so it affects every vehicle that touches it
    @Override
    public void applyEffect(Vehicle v) {

        if (isActive()) {

            v.disableSteering(duration);
        }
    }
}
