package com.mycompany.myfirstjavafx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


public class HelloFX extends Application {
  @Override
  public void start(Stage stage){
      Button btn =new Button("CLICK ME");
      btn.setOnAction(e->btn.setText("clicked"));
      stage.setScene(new Scene(new StackPane(btn),400,300));
      stage.setTitle("HEllo Javafx");
      stage.show();
  }
  public static void main(String[] args){
      launch(args);
  }
}
