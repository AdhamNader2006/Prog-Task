  /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vehicles;

/**
 *
 * @author omark
 */
public class bike extends Vehicle{

    public bike(String name, double Maxspeed, double acc, double handling, double speed, double positionX, double positionY, double heading) {
        super("7lawa BIKE", 150, 2, 8, 0, positionX, positionY, heading);
    }
    @Override
   public void oncollision(){
       this.setSpeed(this.getSpeed()*0.5);
   }
           
}
