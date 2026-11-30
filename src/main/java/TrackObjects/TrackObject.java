/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TrackObjects;
import Vehicles.Vehicle;

/**
 *
 * @author M YOSEF
 */
public abstract class TrackObject {

    public TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true;
    }
private final double x;
private final double y;
private final double width;
private final double height;
private boolean active;

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean contains(double px, double py) { //car touches this object.
        return px >= x && px <= (x + width) && py >= y && py <= (y + height);
    }

    public boolean isActive() {
        return active;
    }
    public void deactivate(){
        active=false;
    }
    public void activate(){
        active=true;
    }
   public abstract void applyEffect(Vehicle v);
       
   
   
}
