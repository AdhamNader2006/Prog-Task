package Screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Last screen: shows who won and lets the players race again.
 */
public class WinnerScreen {

    private final VBox root = new VBox(18);

    public WinnerScreen(int winner, VehicleChoice vehicle, double seconds, int laps,
                        String otherPlayer, Runnable onAgain, Runnable onMenu) {
        CarView car = new CarView(vehicle, Style.playerColor(winner));
        car.setScaleX(3.2);
        car.setScaleY(3.2);
        StackPane stage = new StackPane(car);
        stage.setMaxWidth(420);
        stage.setPrefHeight(150);
        stage.setStyle("-fx-background-color: #4b5058; -fx-background-radius: 12;");

        VBox panel = new VBox(10,
                Style.text(vehicle.getTitle(), 22, Style.TEXT),
                Style.text(laps + (laps == 1 ? " lap in " : " laps in ") + Style.time(seconds), 22, Style.TEXT),
                Style.text(otherPlayer, 16, Style.MUTED));
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(16));
        panel.setMaxWidth(420);
        panel.setStyle(Style.PANEL);

        HBox buttons = new HBox(16, button("RACE AGAIN", "again", "#2fbf71", onAgain),
                button("CHANGE VEHICLES", "menu", "#ffd166", onMenu));
        buttons.setAlignment(Pos.CENTER);

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle(Style.BACKGROUND);
        root.setPrefSize(Style.WIDTH, Style.HEIGHT);
        root.getChildren().addAll(Style.text("WINNER", 26, Style.GOLD),
                Style.text("PLAYER " + (winner + 1), 64, Style.playerColor(winner)), stage, panel, buttons);
    }

    public Pane getRoot() {
        return root;
    }

    private Button button(String label, String id, String color, Runnable action) {
        Button button = new Button(label);
        button.setId(id);
        button.setPrefSize(202, 48);
        button.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10; -fx-text-fill: #10141a;"
                + " -fx-font-size: 16px; -fx-font-weight: bold; -fx-cursor: hand;");
        button.setOnAction(event -> action.run());
        return button;
    }
}
