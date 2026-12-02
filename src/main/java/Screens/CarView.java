package Screens;

import Vehicles.Vehicle;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Draws a vehicle. The shape faces right (heading 0) and is rotated
 * with setRotate() to follow the heading of the vehicle.
 */
public class CarView extends Group {

    // All shapes stay inside this box, so the car turns around its own center
    private static final double BOX_WIDTH = 64;
    private static final double BOX_HEIGHT = 34;

    private final Polygon flame;

    public CarView(VehicleChoice choice, Color color) {
        Rectangle box = new Rectangle(-BOX_WIDTH / 2, -BOX_HEIGHT / 2, BOX_WIDTH, BOX_HEIGHT);
        box.setFill(Color.TRANSPARENT);
        getChildren().add(box);

        switch (choice) {
            case SPORTCAR:
                flame = drawSportCar(color);
                break;
            case BIKE:
                flame = drawBike(color);
                break;
            default:
                flame = drawTruck(color);
                break;
        }
        flame.setFill(Color.ORANGE);
        flame.setVisible(false);
        getChildren().add(flame);
    }

    // BONUS: the picture follows the position and the heading angle of the vehicle
    public void update(Vehicle vehicle) {
        setTranslateX(vehicle.getPositionX());
        setTranslateY(vehicle.getPositionY());
        setRotate(vehicle.getHeading());
    }

    public void setBoosting(boolean boosting) {
        flame.setVisible(boosting);
    }

    private Polygon drawSportCar(Color color) {
        wheels(12, -13, 8, 4);
        rect(-21, -10, 42, 20, 9, color);
        rect(-8, -8, 14, 16, 5, Color.web("#1b2430"));
        rect(-21, -2, 40, 4, 0, Color.web("#ffffff", 0.75));
        rect(-23, -11, 4, 22, 2, color.darker());
        lights(19, 7);
        return new Polygon(-22, -5, -31, 0, -22, 5);
    }

    private Polygon drawBike(Color color) {
        rect(8, -2, 11, 4, 3, Color.web("#15181d"));
        rect(-19, -2, 11, 4, 3, Color.web("#15181d"));
        rect(-11, -4, 22, 8, 5, color);
        rect(7, -9, 3, 18, 2, Color.web("#c9d1dc"));
        Ellipse rider = new Ellipse(-2, 0, 5, 6);
        rider.setFill(Color.web("#2b3442"));
        Ellipse helmet = new Ellipse(1, 0, 4, 4);
        helmet.setFill(color.brighter());
        getChildren().addAll(rider, helmet);
        return new Polygon(-19, -3, -28, 0, -19, 3);
    }

    private Polygon drawTruck(Color color) {
        wheels(14, -15, 9, 4);
        rect(-26, -13, 36, 26, 3, color.darker());
        rect(-23, -10, 30, 20, 2, color);
        rect(11, -11, 14, 22, 4, color.brighter());
        rect(17, -9, 4, 18, 2, Color.web("#1b2430"));
        lights(24, 8);
        return new Polygon(-26, -6, -31, 0, -26, 6);
    }

    private void wheels(double x, double y, double width, double height) {
        for (double wheelX : new double[]{-x - width / 2, x - width / 2}) {
            rect(wheelX, y, width, height, 2, Color.web("#15181d"));
            rect(wheelX, -y - height, width, height, 2, Color.web("#15181d"));
        }
    }

    private void lights(double x, double y) {
        rect(x - 2, -y - 1.5, 3, 4, 1, Color.web("#fff3b0"));
        rect(x - 2, y - 2.5, 3, 4, 1, Color.web("#fff3b0"));
    }

    private void rect(double x, double y, double width, double height, double arc, Color color) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setArcWidth(arc);
        rectangle.setArcHeight(arc);
        rectangle.setFill(color);
        getChildren().add(rectangle);
    }
}
