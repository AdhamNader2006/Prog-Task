package Screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

/**
 * Race information on the grass in the middle of the track.
 */
public class HudView extends VBox {

    private final Text time = Style.text("0:00.00", 34, Style.TEXT);
    private final Text[] places = new Text[2];
    private final Text[] laps = new Text[2];
    private final Text[] checkpoints = new Text[2];
    private final Text[] speeds = new Text[2];
    private final Text[] states = new Text[2];
    private final ProgressBar[] bars = new ProgressBar[2];

    public HudView(String vehicle1, String vehicle2) {
        super(14);
        setAlignment(Pos.CENTER);
        setPrefSize(640, 300);
        setLayoutX(180);
        setLayoutY(170);
        setMouseTransparent(true);
        HBox players = new HBox(20, panel(0, vehicle1), panel(1, vehicle2));
        players.setAlignment(Pos.CENTER);
        Text help = Style.text("P = pause     Esc = menu", 13, Color.web("#d8f5d8"));
        getChildren().addAll(time, players, help);
    }

    private VBox panel(int player, String vehicle) {
        places[player] = Style.text("", 18, Style.GOLD);
        laps[player] = Style.text("", 18, Style.TEXT);
        checkpoints[player] = Style.text("", 15, Style.MUTED);
        speeds[player] = Style.text("", 15, Style.TEXT);
        states[player] = Style.text("", 16, Style.GOLD);
        bars[player] = new ProgressBar(0);
        bars[player].setPrefSize(250, 14);
        bars[player].setStyle("-fx-accent: " + Style.hex(Style.playerColor(player)) + ";");
        HBox top = new HBox(12, Style.text("PLAYER " + (player + 1), 18, Style.playerColor(player)), places[player]);
        VBox panel = new VBox(6, top, Style.text(vehicle, 14, Style.MUTED), laps[player], checkpoints[player],
                bars[player], speeds[player], states[player]);
        panel.setPadding(new Insets(12));
        panel.setPrefSize(290, 190);
        panel.setStyle("-fx-background-color: rgba(16,20,26,0.82); -fx-background-radius: 12;");
        return panel;
    }

    public void setTime(double seconds) {
        time.setText(Style.time(seconds));
    }

    public void setPlayer(int player, int lap, int totalLaps, int checkpoint, int totalCheckpoints,
                          double speed, double maxSpeed, String place, String state) {
        places[player].setText(place);
        laps[player].setText("Lap " + lap + " / " + totalLaps);
        checkpoints[player].setText("Checkpoint " + checkpoint + " / " + totalCheckpoints);
        speeds[player].setText("Speed " + Math.round(speed));
        bars[player].setProgress(Math.min(1, speed / maxSpeed));
        states[player].setText(state);
    }

    public String getState(int player) {
        return states[player].getText();
    }

    public String getLap(int player) {
        return laps[player].getText();
    }
}
