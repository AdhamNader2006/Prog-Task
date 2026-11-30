package Tracks;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
import TrackObjects.TrackObject;
import java.util.ArrayList;
import java.util.List;

public class Track {
    private final List<Checkpoint> checkpoints = new ArrayList<>();

    // Obstacles, boosts and oil spills placed on the road
    private final List<TrackObject> trackObjects = new ArrayList<>();

    // Start / Finish line rectangle
    private double finishX;
    private double finishY;
    private double finishWidth;
    private double finishHeight;

    // Required laps to win the race (e.g., 1, 3, or 5)
    private int targetLaps;

    // Screen dimensions
    private double screenWidth;
    private double screenHeight;

    // Loop track bounds (outer road and inner grass island)
    private double outerX;
    private double outerY;
    private double outerWidth;
    private double outerHeight;
    private double cornerArc = 140;

    private double innerX;
    private double innerY;
    private double innerWidth;
    private double innerHeight;

    private double offTrackMultiplier = 0.5; // 0.5 = slow on grass, 0.0 = stop

    public Track(double finishX, double finishY, double finishWidth, double finishHeight, int targetLaps) {
        this.finishX = finishX;
        this.finishY = finishY;
        this.finishWidth = finishWidth;
        this.finishHeight = finishHeight;
        this.targetLaps = targetLaps;
    }

    public void addCheckpoint(Checkpoint cp) {
        checkpoints.add(cp);
    }

    public List<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public void addTrackObject(TrackObject object) {
        trackObjects.add(object);
    }

    public List<TrackObject> getTrackObjects() {
        return trackObjects;
    }

    public double getFinishX() {
        return finishX;
    }

    public double getFinishY() {
        return finishY;
    }

    public double getFinishWidth() {
        return finishWidth;
    }

    public double getFinishHeight() {
        return finishHeight;
    }

    public int getTargetLaps() {
        return targetLaps;
    }

    public void setTargetLaps(int targetLaps) {
        this.targetLaps = targetLaps;
    }

    public void setScreenBounds(double screenWidth, double screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    public void setLoopBounds(double outerX, double outerY, double outerWidth, double outerHeight,
                              double roadThickness, double cornerArc) {
        this.outerX = outerX;
        this.outerY = outerY;
        this.outerWidth = outerWidth;
        this.outerHeight = outerHeight;
        this.cornerArc = cornerArc;

        this.innerX = outerX + roadThickness;
        this.innerY = outerY + roadThickness;
        this.innerWidth = outerWidth - (2 * roadThickness);
        this.innerHeight = outerHeight - (2 * roadThickness);
    }

    public double getOuterX() { return outerX; }
    public double getOuterY() { return outerY; }
    public double getOuterWidth() { return outerWidth; }
    public double getOuterHeight() { return outerHeight; }
    public double getCornerArc() { return cornerArc; }
    public double getInnerCornerArc() { return Math.max(20, cornerArc - 60); }

    public double getInnerX() { return innerX; }
    public double getInnerY() { return innerY; }
    public double getInnerWidth() { return innerWidth; }
    public double getInnerHeight() { return innerHeight; }

    public void setOffTrackMultiplier(double offTrackMultiplier) {
        this.offTrackMultiplier = offTrackMultiplier;
    }

    public double clampX(double px) {
        if (px < 0) return 0;
        if (px > screenWidth) return screenWidth;
        return px;
    }

    public double clampY(double py) {
        if (py < 0) return 0;
        if (py > screenHeight) return screenHeight;
        return py;
    }

    private boolean insideRect(double px, double py, double x, double y, double w, double h) {
        return px >= x && px <= (x + w) && py >= y && py <= (y + h);
    }

    // Same rounded corners as the drawing in TrackView
    private boolean insideRoundedRect(double px, double py, double x, double y, double w, double h, double radius) {
        if (!insideRect(px, py, x, y, w, h)) {
            return false;
        }
        double r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        double nearestX = Math.max(x + r, Math.min(px, x + w - r));
        double nearestY = Math.max(y + r, Math.min(py, y + h - r));
        double dx = px - nearestX;
        double dy = py - nearestY;
        return dx * dx + dy * dy <= r * r;
    }

    // True if inside the outer loop and outside the inner grass island
    public boolean isOnRoad(double px, double py) {
        boolean insideOuter = insideRoundedRect(px, py, outerX, outerY, outerWidth, outerHeight, cornerArc / 2);
        boolean insideInner = insideRoundedRect(px, py, innerX, innerY, innerWidth, innerHeight, getInnerCornerArc() / 2);
        return insideOuter && !insideInner;
    }

    public double getTerrainSpeedMultiplier(double px, double py) {
        return isOnRoad(px, py) ? 1.0 : offTrackMultiplier;
    }

    public boolean isAtFinishLine(double px, double py) {
        return insideRect(px, py, finishX, finishY, finishWidth, finishHeight);
    }

    private boolean overlapsFinish(Checkpoint cp) {
        return cp.getX() <= finishX + finishWidth && cp.getX() + cp.getWidth() >= finishX
                && cp.getY() <= finishY + finishHeight && cp.getY() + cp.getHeight() >= finishY;
    }

    public int updateNextCheckpoint(double px, double py, int currentNextCheckpoint) {
        if (currentNextCheckpoint >= 0 && currentNextCheckpoint < checkpoints.size()) {
            Checkpoint target = checkpoints.get(currentNextCheckpoint);
            if (target.contains(px, py)) {
                return currentNextCheckpoint + 1;
            }
            // Crossing the finish line with checkpoints missing restarts the lap,
            // so driving backwards can not build up progress
            // (a checkpoint placed on the finish line itself keeps its progress)
            boolean lastIsOnFinish = currentNextCheckpoint > 0
                    && overlapsFinish(checkpoints.get(currentNextCheckpoint - 1));
            if (isAtFinishLine(px, py) && !lastIsOnFinish) {
                return 0;
            }
        }
        return currentNextCheckpoint;
    }

    public boolean hasCompletedLap(double px, double py, int nextCheckpointIndex) {
        return nextCheckpointIndex == checkpoints.size() && isAtFinishLine(px, py);
    }

    public boolean hasFinishedRace(int lapsCompleted) {
        return lapsCompleted >= targetLaps;
    }

    public double getScreenWidth() {
        return screenWidth;
    }

    public double getScreenHeight() {
        return screenHeight;
    }

    public double getOffTrackMultiplier() {
        return offTrackMultiplier;
    }
    
}