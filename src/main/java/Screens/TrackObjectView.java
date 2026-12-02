package Screens;

import TrackObjects.Boost;
import TrackObjects.Obstacle;
import TrackObjects.TrackObject;
import TrackObjects.oilspill;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Draws an obstacle, a boost or an oil spill at its place on the track.
 */
public class TrackObjectView extends Group {

    private final TrackObject object;

    public TrackObjectView(TrackObject object) {
        this.object = object;
        if (object instanceof oilspill) {
            drawOil();
        } else if (object instanceof Boost) {
            drawBoost();
        } else if (object instanceof Obstacle && "rock".equals(((Obstacle) object).getObstacleType())) {
            drawRock();
        } else {
            drawCone();
        }
        update();
    }

    // A used object is faded until it comes back
    public final void update() {
        setOpacity(object.isActive() ? 1.0 : 0.18);
    }

    private double centerX() {
        return object.getX() + object.getWidth() / 2;
    }

    private double centerY() {
        return object.getY() + object.getHeight() / 2;
    }

    private void drawOil() {
        double w = object.getWidth();
        double h = object.getHeight();
        ellipse(0, 0, w / 2, h / 2, Color.web("#0b0c10", 0.92));
        ellipse(-w * 0.12, -h * 0.1, w * 0.25, h * 0.2, Color.web("#4a3f7a", 0.75));
        ellipse(w * 0.14, h * 0.12, w * 0.16, h * 0.13, Color.web("#1f6f74", 0.75));
    }

    private void drawBoost() {
        Rectangle pad = new Rectangle(object.getX(), object.getY(), object.getWidth(), object.getHeight());
        pad.setArcWidth(10);
        pad.setArcHeight(10);
        pad.setFill(Color.web("#12b5a6"));
        pad.setStroke(Color.web("#c9fff8"));
        pad.setStrokeWidth(2);
        getChildren().add(pad);
        // A lightning bolt, the same for every driving direction
        Polygon bolt = new Polygon(3, -14, -8, 2, -1, 2, -4, 14, 8, -3, 1, -3);
        bolt.setTranslateX(centerX());
        bolt.setTranslateY(centerY());
        bolt.setFill(Color.web("#fff3b0"));
        getChildren().add(bolt);
    }

    private void drawRock() {
        double r = object.getWidth() / 2;
        Polygon rock = new Polygon(-r, r * 0.3, -r * 0.7, -r * 0.7, 0, -r, r * 0.8, -r * 0.6, r, r * 0.4, r * 0.3, r, -r * 0.6, r * 0.8);
        rock.setTranslateX(centerX());
        rock.setTranslateY(centerY());
        rock.setFill(Color.web("#8d8478"));
        rock.setStroke(Color.web("#4d463d"));
        rock.setStrokeWidth(2);
        getChildren().add(rock);
        ellipse(-r * 0.2, -r * 0.3, r * 0.35, r * 0.2, Color.web("#b5ac9f"));
    }

    private void drawCone() {
        double r = object.getWidth() / 2;
        Rectangle base = new Rectangle(object.getX(), object.getY(), object.getWidth(), object.getHeight());
        base.setArcWidth(6);
        base.setArcHeight(6);
        base.setFill(Color.web("#d9480f"));
        getChildren().add(base);
        ellipse(0, 0, r * 0.8, r * 0.8, Color.web("#ff7b29"));
        ellipse(0, 0, r * 0.55, r * 0.55, Color.WHITE);
        ellipse(0, 0, r * 0.3, r * 0.3, Color.web("#ff7b29"));
    }

    private void ellipse(double dx, double dy, double radiusX, double radiusY, Color color) {
        Ellipse ellipse = new Ellipse(centerX() + dx, centerY() + dy, radiusX, radiusY);
        ellipse.setFill(color);
        getChildren().add(ellipse);
    }
}
