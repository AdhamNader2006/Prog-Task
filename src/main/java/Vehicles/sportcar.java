/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vehicles;

/**
 *
 * @author omark
 */
public class sportcar extends Vehicle {

    public sportcar(String name, double Maxspeed, double acc, double handling, double speed, double positionX, double positionY, double heading) {
        super("SPORTCAR", 220, 4, 5, 0, positionX, positionY, heading);
    }
    @Override
           public void oncollision(){
       this.setHandling(this.getHandling()*0.4);
       
   }
}
