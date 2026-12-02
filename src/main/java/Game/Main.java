package Game;

import Screens.RaceSettings;
import Screens.SelectionScreen;
import Screens.Style;
import Screens.VehicleChoice;
import Screens.WinnerScreen;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

/**
 * Starts the game and changes between the screens:
 * selection -> race -> winner -> race again or selection.
 */
public class Main extends Application implements GameListener {

    private Scene scene;
    private GameController game;
    private RaceSettings settings = new RaceSettings(VehicleChoice.SPORTCAR, VehicleChoice.BIKE, 3);

    @Override
    public void start(Stage stage) {
        scene = new Scene(new javafx.scene.Group(), Style.WIDTH, Style.HEIGHT);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (game != null) {
                game.keyPressed(event.getCode());
                event.consume();
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
            if (game != null) {
                game.keyReleased(event.getCode());
                event.consume();
            }
        });
        stage.focusedProperty().addListener((property, before, focused) -> {
            if (!focused && game != null) {
                game.focusLost();
            }
        });
        showSelection();
        stage.setTitle("Top Down Racing");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void showSelection() {
        game = null;
        show(new SelectionScreen(settings, chosen -> {
            settings = chosen;
            startRace();
        }).getRoot());
    }

    private void startRace() {
        game = new GameController(settings, this);
        show(game.getRoot());
        game.start();
    }

    @Override
    public void raceFinished(int winner, double seconds, String otherPlayer) {
        game = null;
        show(new WinnerScreen(winner, settings.getVehicle(winner), seconds, settings.getLaps(),
                otherPlayer, this::startRace, this::showSelection).getRoot());
    }

    @Override
    public void raceLeft() {
        showSelection();
    }

    private void show(Parent screen) {
        scene.setRoot(screen);
        screen.requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
