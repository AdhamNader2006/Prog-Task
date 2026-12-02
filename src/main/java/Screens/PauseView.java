package Screens;

import javafx.geometry.Pos;
import javafx.scene.layout.VBox;

/**
 * Covers the race while it is paused.
 */
public class PauseView extends VBox {

    public PauseView() {
        super(14);
        setAlignment(Pos.CENTER);
        setPrefSize(Style.WIDTH, Style.HEIGHT);
        setStyle("-fx-background-color: rgba(10,13,18,0.72);");
        getChildren().addAll(Style.text("PAUSED", 64, Style.TEXT),
                Style.text("P = continue     Esc = menu", 18, Style.MUTED));
        setVisible(false);
    }
}
