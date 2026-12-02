package Game;

import Screens.VehicleChoice;
import Vehicles.Vehicle;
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

    // Size of the car in pixels, the same as its drawing in CarView
    public double getCarLength() {
        switch (choice) {
            case SPORTCAR:
                return 44;
            case BIKE:
                return 38;
            default:
                return 51;
        }
    }

    public double getCarWidth() {
        switch (choice) {
            case SPORTCAR:
                return 26;
            case BIKE:
                return 18;
            default:
                return 30;
        }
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
