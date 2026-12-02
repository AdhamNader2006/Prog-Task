package Game;

import Screens.CarView;
import Screens.CountdownView;
import Screens.HudView;
import Screens.PauseView;
import Screens.RaceSettings;
import Screens.Style;
import Screens.TrackObjectView;
import Screens.VehicleChoice;
import TrackObjects.Boost;
import TrackObjects.TrackObject;
import TrackObjects.oilspill;
import Tracks.Checkpoint;
import Tracks.Track;
import Tracks.TrackLayout;
import Tracks.TrackView;
import Vehicles.Vehicle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/**
 * Runs the race: reads the keyboard, moves the vehicles, applies the track
 * objects, counts the laps and finds the winner.
 */
public class GameController extends AnimationTimer {

    // The race is calculated in equal steps, so it is the same on fast and slow computers
    public static final double STEP = 1.0 / 60;
    private static final double LONGEST_FRAME = 0.25;

    private static final double COUNTDOWN = 3.0;
    private static final double GO_TIME = 0.8;
    private static final double SPEED_SCALE = 1.3;        // pixels per second for each unit of speed
    private static final double STEER_SCALE = 0.6;        // part of the handling used in each step
    private static final double FULL_STEER_SPEED = 40;    // slower cars turn less, standing cars don't turn
    private static final double ROLLING = 0.7;            // speed lost in each step without a key
    private static final double REVERSE_ACCELERATION = 0.5; // part of the acceleration used backwards
    private static final double REVERSE_LIMIT = 0.4;      // part of the max speed allowed backwards
    private static final double CAR_DISTANCE = 30;        // closer than this is a crash
    private static final double RESPAWN = 6.0;            // seconds until a used object comes back

    public enum State { COUNTDOWN, RACING, PAUSED, FINISHED }

    private final RaceSettings settings;
    private final GameListener listener;
    private final KeyboardInput input = new KeyboardInput();
    private final Track track;
    private final List<Player> players = new ArrayList<>();

    private final Pane root;
    private final List<CarView> carViews = new ArrayList<>();
    private final List<TrackObjectView> objectViews = new ArrayList<>();
    private final Map<TrackObject, Double> respawn = new HashMap<>();
    private final HudView hud;
    private final CountdownView countdown = new CountdownView();
    private final PauseView pause = new PauseView();

    private State state = State.COUNTDOWN;
    private State stateBeforePause = State.COUNTDOWN;
    private double countdownTime = COUNTDOWN;
    private double goTime = GO_TIME;
    private double raceTime = 0;
    private double unusedTime = 0;
    private long lastFrame = -1;

    public GameController(RaceSettings settings, GameListener listener) {
        this.settings = settings;
        this.listener = listener;
        track = TrackLayout.createTrack(settings.getLaps());
        players.add(createPlayer(0, KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D));
        players.add(createPlayer(1, KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT));
        hud = new HudView(settings.getVehicle(0).getTitle(), settings.getVehicle(1).getTitle());

        root = new TrackView(track, Style.WIDTH, Style.HEIGHT, false).getRoot();
        root.setPrefSize(Style.WIDTH, Style.HEIGHT);
        root.getChildren().add(hud);
        for (TrackObject object : track.getTrackObjects()) {
            TrackObjectView view = new TrackObjectView(object);
            objectViews.add(view);
            root.getChildren().add(view);
        }
        for (int i = 0; i < players.size(); i++) {
            CarView view = new CarView(players.get(i).getChoice(), Style.playerColor(i));
            carViews.add(view);
            root.getChildren().add(view);
        }
        root.getChildren().addAll(countdown, pause);
        // The race does not start until the countdown is over
        players.forEach(player -> player.getVehicle().pauseEffects());
        draw();
    }

    private Player createPlayer(int number, KeyCode up, KeyCode down, KeyCode left, KeyCode right) {
        VehicleChoice choice = settings.getVehicle(number);
        Vehicle vehicle = choice.create(TrackLayout.getStartX(), TrackLayout.getStartY(number),
                TrackLayout.START_HEADING);
        return new Player(choice, vehicle, up, down, left, right);
    }

    // ------------------------------------------------------------ game loop

    @Override
    public void handle(long now) {
        if (lastFrame >= 0) {
            unusedTime += Math.min(LONGEST_FRAME, (now - lastFrame) / 1_000_000_000.0);
            while (unusedTime >= STEP && state != State.FINISHED) {
                step();
                unusedTime -= STEP;
            }
        }
        lastFrame = now;
        draw();
    }

    // One step of the game
    void step() {
        if (state == State.COUNTDOWN) {
            countdownTime -= STEP;
            if (countdownTime <= 0) {
                state = State.RACING;
                players.forEach(player -> player.getVehicle().resumeEffects());
            }
        } else if (state == State.RACING) {
            raceTime += STEP;
            goTime -= STEP;
            for (Player player : players) {
                updatePlayer(player);
            }
            checkCrash();
            updateRespawn();
            findWinner();
        }
    }

    private void updatePlayer(Player player) {
        player.update(STEP);
        drive(player);
        move(player);
        useTrackObjects(player);
        updateProgress(player);
    }

    private void drive(Player player) {
        Vehicle vehicle = player.getVehicle();
        vehicle.updateEffects();
        boolean forward = input.isPressed(player.getUp());
        boolean backward = input.isPressed(player.getDown());
        if (backward && !forward) {
            reverse(vehicle);
        } else if (forward && !backward) {
            vehicle.accelerate();
        } else {
            // No key: the car rolls out to a stop, forwards or backwards
            double speed = vehicle.getSpeed();
            vehicle.setSpeed(speed > 0 ? Math.max(0, speed - ROLLING) : Math.min(0, speed + ROLLING));
        }

        double direction = 0;
        if (input.isPressed(player.getLeft())) {
            direction -= 1;
        }
        if (input.isPressed(player.getRight())) {
            direction += 1;
        }
        // BONUS: realistic steering. On an oil spill the vehicle ignores steer() and slides straight on
        double grip = Math.min(1, Math.abs(vehicle.getSpeed()) / FULL_STEER_SPEED);
        if (direction != 0 && grip > 0) {
            // When driving backwards the car turns the other way, like a real car
            double gear = vehicle.getSpeed() > 0 ? 1 : -1;
            vehicle.steer(direction * gear * STEER_SCALE * grip);
        }
    }

    // S / Down arrow: the car slows down, and when it stands still it drives backwards
    private void reverse(Vehicle vehicle) {
        if (vehicle.getSpeed() > 0) {
            vehicle.brake();
        } else {
            double slowest = -vehicle.getMaxspeed() * REVERSE_LIMIT;
            vehicle.setSpeed(Math.max(slowest, vehicle.getSpeed() - vehicle.getAcc() * REVERSE_ACCELERATION));
        }
    }

    private void move(Player player) {
        Vehicle vehicle = player.getVehicle();
        double x = vehicle.getPositionX();
        double y = vehicle.getPositionY();
        vehicle.move();
        // move() goes one full speed unit, the game needs the part that belongs to this step
        double part = SPEED_SCALE * STEP * track.getTerrainSpeedMultiplier(x, y);
        double newX = x + (vehicle.getPositionX() - x) * part;
        double newY = y + (vehicle.getPositionY() - y) * part;
        vehicle.setPositionX(track.clampX(newX));
        vehicle.setPositionY(track.clampY(newY));
        if (track.clampX(newX) != newX || track.clampY(newY) != newY) {
            vehicle.setSpeed(vehicle.getSpeed() * 0.9);
        }
        player.setOnRoad(track.isOnRoad(vehicle.getPositionX(), vehicle.getPositionY()));
    }

    private void useTrackObjects(Player player) {
        // The track checks the whole car and calls applyEffect on what it touches
        List<TrackObject> applied = track.checkTrackObjects(player.getVehicle(),
                player.getCarLength(), player.getCarWidth());
        for (TrackObject object : applied) {
            if (object instanceof oilspill) {
                player.startSlide(((oilspill) object).getDuration());
            } else if (object instanceof Boost) {
                player.startBoost(((Boost) object).getDuration());
            }
            if (!object.isActive()) {
                respawn.put(object, RESPAWN);
            }
        }
    }

    private void updateProgress(Player player) {
        double x = player.getVehicle().getPositionX();
        double y = player.getVehicle().getPositionY();
        player.setNextCheckpoint(track.updateNextCheckpoint(x, y, player.getNextCheckpoint()));
        if (track.hasCompletedLap(x, y, player.getNextCheckpoint())) {
            player.addLap();
        }
    }

    // Two cars that touch are pushed apart and both crash
    private void checkCrash() {
        Vehicle a = players.get(0).getVehicle();
        Vehicle b = players.get(1).getVehicle();
        double dx = b.getPositionX() - a.getPositionX();
        double dy = b.getPositionY() - a.getPositionY();
        double distance = Math.hypot(dx, dy);
        if (distance >= CAR_DISTANCE) {
            return;
        }
        if (distance == 0) {
            dy = 1;
            distance = 1;
        }
        double push = (CAR_DISTANCE - distance) / 2 / distance;
        a.setPositionX(track.clampX(a.getPositionX() - dx * push));
        a.setPositionY(track.clampY(a.getPositionY() - dy * push));
        b.setPositionX(track.clampX(b.getPositionX() + dx * push));
        b.setPositionY(track.clampY(b.getPositionY() + dy * push));
        if (a.getSpeed() != 0 || b.getSpeed() != 0) {
            players.forEach(Player::crash);
        }
    }

    private void updateRespawn() {
        respawn.replaceAll((object, time) -> time - STEP);
        respawn.forEach((object, time) -> {
            if (time <= 0) {
                object.activate();
            }
        });
        respawn.values().removeIf(time -> time <= 0);
    }

    private void findWinner() {
        Player first = players.get(0);
        Player second = players.get(1);
        boolean firstDone = track.hasFinishedRace(first.getLaps());
        boolean secondDone = track.hasFinishedRace(second.getLaps());
        if (!firstDone && !secondDone) {
            return;
        }
        // Both in the same step: the car that is further past the line wins
        int winner = firstDone ? 0 : 1;
        if (firstDone && secondDone && second.getVehicle().getPositionX() > first.getVehicle().getPositionX()) {
            winner = 1;
        }
        state = State.FINISHED;
        stop();
        Player other = players.get(1 - winner);
        int lap = Math.min(settings.getLaps(), other.getLaps() + 1);
        listener.raceFinished(winner, raceTime,
                "Player " + (2 - winner) + " was on lap " + lap + " of " + settings.getLaps());
    }

    // ------------------------------------------------------------ keyboard

    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ESCAPE) {
            stop();
            state = State.FINISHED;
            listener.raceLeft();
        } else if (key == KeyCode.P) {
            if (!input.isPressed(KeyCode.P)) {
                setPaused(state != State.PAUSED);
            }
            input.press(key);
        } else {
            input.press(key);
        }
    }

    public void keyReleased(KeyCode key) {
        input.release(key);
    }

    // When the window is left, no key may stay pressed
    public void focusLost() {
        input.clear();
        setPaused(true);
    }

    private void setPaused(boolean paused) {
        if (state == State.FINISHED || paused == (state == State.PAUSED)) {
            return;
        }
        if (paused) {
            stateBeforePause = state;
            state = State.PAUSED;
            players.forEach(player -> player.getVehicle().pauseEffects());
        } else {
            state = stateBeforePause;
            if (state == State.RACING) {
                players.forEach(player -> player.getVehicle().resumeEffects());
            }
        }
        pause.setVisible(paused);
    }

    // ------------------------------------------------------------ drawing

    private void draw() {
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            carViews.get(i).update(player.getVehicle());
            carViews.get(i).setBoosting(player.isBoosting());
            hud.setPlayer(i, Math.min(settings.getLaps(), player.getLaps() + 1), settings.getLaps(),
                    player.getNextCheckpoint(), track.getCheckpoints().size(), Math.abs(player.getVehicle().getSpeed()),
                    player.getVehicle().getMaxspeed(), isAhead(i) ? "1st" : "2nd", stateText(player));
        }
        objectViews.forEach(TrackObjectView::update);
        hud.setTime(raceTime);
        if (countdownTime > 0) {
            countdown.show(String.valueOf((int) Math.ceil(countdownTime)));
        } else {
            countdown.show(goTime > 0 ? "GO!" : "");
        }
    }

    private String stateText(Player player) {
        if (player.isSliding()) {
            return "OIL! NO STEERING";
        }
        if (player.isCrashed()) {
            return "CRASH!";
        }
        if (player.isBoosting()) {
            return "BOOST!";
        }
        if (player.getVehicle().getSpeed() < 0) {
            return "REVERSE";
        }
        return player.isOnRoad() ? "" : "ON THE GRASS: SLOW";
    }

    private boolean isAhead(int number) {
        Player player = players.get(number);
        Player other = players.get(1 - number);
        int mine = progress(player);
        int theirs = progress(other);
        if (mine != theirs) {
            return mine > theirs;
        }
        double difference = distanceToNext(player) - distanceToNext(other);
        return difference == 0 ? number == 0 : difference < 0;
    }

    private int progress(Player player) {
        return player.getLaps() * (track.getCheckpoints().size() + 1) + player.getNextCheckpoint();
    }

    private double distanceToNext(Player player) {
        double x;
        double y;
        if (player.getNextCheckpoint() < track.getCheckpoints().size()) {
            Checkpoint next = track.getCheckpoints().get(player.getNextCheckpoint());
            x = next.getX() + next.getWidth() / 2;
            y = next.getY() + next.getHeight() / 2;
        } else {
            x = track.getFinishX() + track.getFinishWidth() / 2;
            y = track.getFinishY() + track.getFinishHeight() / 2;
        }
        return Math.hypot(x - player.getVehicle().getPositionX(), y - player.getVehicle().getPositionY());
    }

    public Pane getRoot() {
        return root;
    }

    public State getState() {
        return state;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Track getTrack() {
        return track;
    }
}
