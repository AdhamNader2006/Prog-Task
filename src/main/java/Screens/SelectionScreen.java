package Screens;

import Vehicles.Vehicle;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

/**
 * First screen: each player chooses a vehicle and sees its stats, then the
 * number of laps is chosen and the race is started.
 */
public class SelectionScreen {

    // Highest value of each stat, so the bars can be compared
    private static final double TOP_SPEED = 220;
    private static final double TOP_ACCELERATION = 4;
    private static final double TOP_HANDLING = 8;
    private static final int[] LAPS = {1, 3, 5};

    private final VBox root = new VBox(16);
    private final VehicleChoice[] chosen = new VehicleChoice[2];
    private final StackPane[] previews = {new StackPane(), new StackPane()};
    private final GridPane[] stats = {new GridPane(), new GridPane()};
    private int laps;

    public SelectionScreen(RaceSettings last, Consumer<RaceSettings> onStart) {
        chosen[0] = last.getVehicle(0);
        chosen[1] = last.getVehicle(1);
        laps = last.getLaps();

        Text title = Style.text("TOP DOWN RACING", 38, Style.TEXT);
        HBox players = new HBox(20, playerPanel(0, "W A S D"), playerPanel(1, "Arrow keys"));
        players.setAlignment(Pos.CENTER);

        Button start = new Button("START RACE");
        start.setId("start");
        start.setDefaultButton(true);
        start.setPrefSize(240, 50);
        start.setStyle("-fx-background-color: #2fbf71; -fx-background-radius: 10; -fx-text-fill: #08140d;"
                + " -fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: hand;");
        start.setOnAction(event -> onStart.accept(new RaceSettings(chosen[0], chosen[1], laps)));

        HBox bottom = new HBox(40, lapsBox(), start);
        bottom.setAlignment(Pos.CENTER);
        Text help = Style.text("In the race:  P = pause    Esc = back to this screen", 14, Style.MUTED);

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(16));
        root.setStyle(Style.BACKGROUND);
        root.setPrefSize(Style.WIDTH, Style.HEIGHT);
        root.getChildren().addAll(title, players, bottom, help);
    }

    public Pane getRoot() {
        return root;
    }

    private VBox playerPanel(int player, String keys) {
        Color color = Style.playerColor(player);
        Text name = Style.text("PLAYER " + (player + 1), 22, color);
        Text controls = Style.text("Keys: " + keys, 14, Style.MUTED);

        ToggleGroup group = new ToggleGroup();
        HBox buttons = new HBox(8);
        buttons.setAlignment(Pos.CENTER);
        for (VehicleChoice choice : VehicleChoice.values()) {
            ToggleButton button = toggle(choice.getTitle(), 120, color, group, chosen[player] == choice);
            button.setId("p" + (player + 1) + choice.name());
            button.selectedProperty().addListener((property, before, selected) -> {
                if (selected) {
                    chosen[player] = choice;
                    showVehicle(player);
                }
            });
            buttons.getChildren().add(button);
        }

        previews[player].setPrefHeight(96);
        previews[player].setStyle("-fx-background-color: #4b5058; -fx-background-radius: 10;");
        stats[player].setHgap(12);
        stats[player].setVgap(8);
        stats[player].setAlignment(Pos.CENTER);
        showVehicle(player);

        VBox panel = new VBox(12, name, controls, buttons, previews[player], stats[player]);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(460);
        panel.setStyle(Style.PANEL);
        return panel;
    }

    private void showVehicle(int player) {
        CarView car = new CarView(chosen[player], Style.playerColor(player));
        car.setScaleX(2);
        car.setScaleY(2);
        previews[player].getChildren().setAll(car);

        Vehicle vehicle = chosen[player].create(0, 0, 0);
        stats[player].getChildren().clear();
        addStat(player, 0, "Max speed", vehicle.getMaxspeed(), TOP_SPEED);
        addStat(player, 1, "Acceleration", vehicle.getAcc(), TOP_ACCELERATION);
        addStat(player, 2, "Handling", vehicle.getHandling(), TOP_HANDLING);
    }

    private void addStat(int player, int row, String label, double value, double top) {
        ProgressBar bar = new ProgressBar(value / top);
        bar.setPrefSize(220, 16);
        bar.setStyle("-fx-accent: " + Style.hex(Style.playerColor(player)) + ";");
        stats[player].add(Style.text(label, 15, Style.TEXT), 0, row);
        stats[player].add(bar, 1, row);
        stats[player].add(Style.text(String.valueOf(Math.round(value)), 15, Style.TEXT), 2, row);
    }

    private HBox lapsBox() {
        ToggleGroup group = new ToggleGroup();
        HBox box = new HBox(8, Style.text("Laps", 18, Style.TEXT));
        box.setAlignment(Pos.CENTER);
        for (int count : LAPS) {
            ToggleButton button = toggle(String.valueOf(count), 56, Style.GOLD, group, laps == count);
            button.setId("laps" + count);
            button.selectedProperty().addListener((property, before, selected) -> {
                if (selected) {
                    laps = count;
                }
            });
            box.getChildren().add(button);
        }
        return box;
    }

    // A button of a group in which exactly one is always selected
    private ToggleButton toggle(String label, double width, Color color, ToggleGroup group, boolean selected) {
        String on = "-fx-background-color: " + Style.hex(color) + "; -fx-text-fill: #10141a;";
        String off = "-fx-background-color: #323c4b; -fx-text-fill: #f2f4f8;";
        String base = " -fx-background-radius: 8; -fx-font-size: 15px; -fx-font-weight: bold; -fx-cursor: hand;";
        ToggleButton button = new ToggleButton(label);
        button.setPrefSize(width, 40);
        button.setToggleGroup(group);
        button.setSelected(selected);
        button.setStyle((selected ? on : off) + base);
        button.selectedProperty().addListener((property, before, now) -> button.setStyle((now ? on : off) + base));
        button.setOnAction(event -> button.setSelected(true));
        return button;
    }
}
