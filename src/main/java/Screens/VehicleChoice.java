package Screens;

import Vehicles.Vehicle;
import Vehicles.bike;
import Vehicles.sportcar;
import Vehicles.truck;

/**
 * The vehicles a player can choose on the selection screen.
 */
public enum VehicleChoice {
    SPORTCAR("Sport Car"),
    BIKE("Bike"),
    TRUCK("Truck");

    private final String title;

    VehicleChoice(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    // Creates the real vehicle (polymorphism: the game only sees a Vehicle)
    public Vehicle create(double positionX, double positionY, double heading) {
        switch (this) {
            case SPORTCAR:
                return new sportcar(title, 0, 0, 0, 0, positionX, positionY, heading);
            case BIKE:
                return new bike(title, 0, 0, 0, 0, positionX, positionY, heading);
            default:
                return new truck(title, 0, 0, 0, 0, positionX, positionY, heading);
        }
    }
}
