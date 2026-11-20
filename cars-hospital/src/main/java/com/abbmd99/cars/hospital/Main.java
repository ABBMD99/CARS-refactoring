package com.abbmd99.cars.hospital;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {

   public static void main(String[] args) {
      launch(args);
   }

   @Override
   public void start(Stage primaryStage) throws Exception {
      primaryStage.setTitle("CARS: Hospital Client");
      Parent root = FXMLLoader.load(getClass().getResource("/main.fxml"));
      if (getClass().getResourceAsStream("/LogoHackathonsmall.png") != null) {
         primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/LogoHackathonsmall.png")));
      }
      primaryStage.setResizable(false);
      primaryStage.setScene(new Scene(root));
      primaryStage.show();
   }
}
