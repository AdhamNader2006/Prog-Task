package Game;

import Screens.VehicleChoice;
import TrackObjects.TrackObject;
import Vehicles.Vehicle;
import java.util.HashSet;
import java.util.Set;
import javafx.scene.input.KeyCode;

/**
 * One player in the race: the vehicle, the keys and the progress.
 */
public class Player {

    // Seconds until a vehicle gets its normal handling back after a crash
    private static final double HANDLING_RECOVERY = 3.0;
    private static final double CRASH_PAUSE = 1.0;

    private final VehicleChoice choice;
    private final Vehicle vehicle;
    private final double normalHandling;
    private final KeyCode up;
    private final KeyCode down;
    private final KeyCode left;
    private final KeyCode right;

    private int laps = 0;
    private int nextCheckpoint = 0;
    private double slideTime = 0;
    private double boostTime = 0;
    private double crashTime = 0;
    private double handlingTime = 0;
    private boolean onRoad = true;

    // The objects this car is touching now, so each one works once per visit
    private final Set<TrackObject> touching = new HashSet<>();

    public Player(VehicleChoice choice, Vehicle vehicle, KeyCode up, KeyCode down, KeyCode left, KeyCode right) {
        this.choice = choice;
        this.vehicle = vehicle;
        this.normalHandling = vehicle.getHandling();
        this.up = up;
        this.down = down;
        this.left = left;
        this.right = right;
    }

    // Counts the timers down
    public void update(double seconds) {
        slideTime = Math.max(0, slideTime - seconds);
        boostTime = Math.max(0, boostTime - seconds);
        crashTime = Math.max(0, crashTime - seconds);
        if (handlingTime > 0) {
            handlingTime -= seconds;
            if (handlingTime <= 0) {
                vehicle.setHandling(normalHandling);
            }
        }
    }

    // Every vehicle reacts in its own way (polymorphism)
    public void crash() {
        if (crashTime > 0) {
            return;
        }
        vehicle.oncollision();
        crashTime = CRASH_PAUSE;
        handlingTime = HANDLING_RECOVERY;
    }

    // True only at the moment the car drives onto the object
    public boolean startsTouching(TrackObject object) {
        boolean touches = touches(object);
        if (!touches) {
            touching.remove(object);
            return false;
        }
        return touching.add(object);
    }

    // Checks the middle, the front and the back of the car
    private boolean touches(TrackObject object) {
        double radians = Math.toRadians(vehicle.getHeading());
        double dx = 16 * Math.cos(radians);
        double dy = 16 * Math.sin(radians);
        double x = vehicle.getPositionX();
        double y = vehicle.getPositionY();
        return object.contains(x, y) || object.contains(x + dx, y + dy) || object.contains(x - dx, y - dy);
    }

    public void startSlide(double seconds) {
        slideTime = Math.max(slideTime, seconds);
    }

    public void startBoost(double seconds) {
        boostTime = Math.max(boostTime, seconds);
    }

    public VehicleChoice getChoice() {
        return choice;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public KeyCode getUp() {
        return up;
    }

    public KeyCode getDown() {
        return down;
    }

    public KeyCode getLeft() {
        return left;
    }

    public KeyCode getRight() {
        return right;
    }

    public int getLaps() {
        return laps;
    }

    public void addLap() {
        laps++;
        nextCheckpoint = 0;
    }

    public int getNextCheckpoint() {
        return nextCheckpoint;
    }

    public void setNextCheckpoint(int nextCheckpoint) {
        this.nextCheckpoint = nextCheckpoint;
    }

    public boolean isSliding() {
        return slideTime > 0;
    }

    public boolean isBoosting() {
        return boostTime > 0;
    }

    public boolean isCrashed() {
        return crashTime > 0;
    }

    public boolean isOnRoad() {
        return onRoad;
    }

    public void setOnRoad(boolean onRoad) {
        this.onRoad = onRoad;
    }
}
