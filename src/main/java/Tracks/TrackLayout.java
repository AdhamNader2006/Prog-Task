package Tracks;

import TrackObjects.Boost;
import TrackObjects.Obstacle;
import TrackObjects.TrackObject;
import TrackObjects.oilspill;

/**
 * The race track of the game: the road, the start / finish line, 6 checkpoints
 * and the places of the obstacles, boosts and oil spills.
 */
public class TrackLayout {

    public static final double SCREEN_WIDTH = 1000;
    public static final double SCREEN_HEIGHT = 640;

    // Both cars start behind the finish line and face right
    public static final double START_HEADING = 0;
    private static final double START_X = 425;
    private static final double[] START_Y = {55, 105};

    private TrackLayout() {
    }

    public static double getStartX() {
        return START_X;
    }

    // player = 0 for player 1, 1 for player 2
    public static double getStartY(int player) {
        return START_Y[player];
    }

    public static Track createTrack(int laps) {
        Track track = new Track(480, 20, 40, 120, laps);
        track.setScreenBounds(SCREEN_WIDTH, SCREEN_HEIGHT);
        track.setLoopBounds(20, 20, 960, 600, 120, 240);
        addCheckpoints(track);
        addOilSpills(track);
        addBoosts(track);
        addObstacles(track);
        return track;
    }

    // In driving order, clockwise from the finish line
    private static void addCheckpoints(Track track) {
        double[][] places = {
            {760, 20, 40, 120},   // top right
            {860, 300, 120, 40},  // right
            {720, 500, 40, 120},  // bottom right
            {240, 500, 40, 120},  // bottom left
            {20, 300, 120, 40},   // left
            {230, 20, 40, 120}    // top left
        };
        for (int i = 0; i < places.length; i++) {
            track.addCheckpoint(new Checkpoint(i, places[i][0], places[i][1], places[i][2], places[i][3]));
        }
    }

    // BONUS: no steering for 1 second, the car keeps sliding straight
    private static void addOilSpills(Track track) {
        place(track, new oilspill(1.0, 912, 225, 60, 46));
        place(track, new oilspill(1.0, 560, 515, 64, 46));
        place(track, new oilspill(1.0, 28, 385, 60, 46));
    }

    private static void addBoosts(Track track) {
        place(track, new Boost(60, 2.0, 620, 45, 56, 36));
        place(track, new Boost(60, 2.0, 400, 565, 56, 36));
        place(track, new Boost(60, 2.0, 90, 215, 36, 56));
    }

    private static void addObstacles(Track track) {
        place(track, new Obstacle(50, "cone", 700, 100, 26, 26));
        place(track, new Obstacle(70, "rock", 875, 400, 30, 30));
        place(track, new Obstacle(50, "cone", 665, 580, 26, 26));
        place(track, new Obstacle(70, "rock", 330, 515, 30, 30));
    }

    private static void place(Track track, TrackObject object) {
        track.addTrackObject(object);
    }
}
