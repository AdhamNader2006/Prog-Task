package Tracks;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
public class Checkpoint {
    private int index;
    private double x;
    private double y;
    private double width;
    private double height;

    public Checkpoint(int index, double x, double y, double width, double height) {
        this.index = index; //checkpoint number
        this.x = x; 
        this.y = y;
        this.width = width;
        this.height = height;
    }
public boolean contains(double px, double py) { //car in checkpoint.
        return px >= x && px <= (x + width) && py >= y && py <= (y + height);
    }
    public int getIndex() {
        return index;
    }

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
    
}


