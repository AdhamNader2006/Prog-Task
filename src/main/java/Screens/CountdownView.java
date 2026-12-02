package Screens;

import javafx.animation.ScaleTransition;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * The 3 - 2 - 1 - GO before the race.
 */
public class CountdownView extends StackPane {

    private final Text number = Style.text("", 150, Style.GOLD);

    public CountdownView() {
        setPrefSize(Style.WIDTH, Style.HEIGHT);
        setMouseTransparent(true);
        number.setStroke(Color.web("#10141a"));
        number.setStrokeWidth(4);
        getChildren().add(number);
    }

    public void show(String value) {
        if (value.equals(number.getText())) {
            return;
        }
        number.setText(value);
        ScaleTransition grow = new ScaleTransition(Duration.millis(250), number);
        grow.setFromX(0.4);
        grow.setFromY(0.4);
        grow.setToX(1);
        grow.setToY(1);
        grow.play();
    }

    public String getValue() {
        return number.getText();
    }
}
