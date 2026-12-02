package Screens;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Colors and fonts shared by all screens.
 */
public class Style {

    public static final double WIDTH = 1000;
    public static final double HEIGHT = 640;

    public static final String BACKGROUND = "-fx-background-color: #14181f;";
    public static final String PANEL = "-fx-background-color: #1e2530; -fx-background-radius: 12;";
    public static final Color TEXT = Color.web("#f2f4f8");
    public static final Color MUTED = Color.web("#a9b4c4");
    public static final Color GOLD = Color.web("#ffd166");

    private static final Color[] PLAYER = {Color.web("#ff5d5d"), Color.web("#58b4ff")};

    private Style() {
    }

    public static Color playerColor(int player) {
        return PLAYER[player];
    }

    public static Text text(String value, double size, Color color) {
        Text text = new Text(value);
        text.setFont(Font.font("System", FontWeight.BOLD, size));
        text.setFill(color);
        return text;
    }

    public static String hex(Color color) {
        return String.format("#%02x%02x%02x", (int) Math.round(color.getRed() * 255),
                (int) Math.round(color.getGreen() * 255), (int) Math.round(color.getBlue() * 255));
    }

    public static String time(double seconds) {
        int minutes = (int) (seconds / 60);
        return String.format(java.util.Locale.US, "%d:%05.2f", minutes, seconds - minutes * 60);
    }
}
