package com.abbmd99.cars.hospital;

import com.abbmd99.cars.common.persistence.MongoSettings;
import com.abbmd99.cars.hospital.config.DashboardConfig;
import com.abbmd99.cars.hospital.repository.HospitalDashboardRepository;
import com.abbmd99.cars.hospital.repository.mongo.MongoHospitalDashboardRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

public class Main extends Application {

   private DashboardConfig config;
   private MongoClient mongoClient;
   private HospitalDashboardRepository repository;

   public static void main(String[] args) {
      launch(args);
   }

   @Override
   public void init() {
      config = DashboardConfig.from(getParameters().getNamed(), System.getenv());
      mongoClient = MongoClients.create(MongoSettings.resolveUri(System.getenv()));
      repository = new MongoHospitalDashboardRepository(
            mongoClient.getDatabase(MongoSettings.DATABASE).getCollection(MongoSettings.HOSPITALS));
   }

   @Override
   public void start(Stage primaryStage) throws IOException {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
      loader.setControllerFactory(type -> new Controller(repository, config.hospital()));
      Parent root = loader.load();

      try (InputStream icon = getClass().getResourceAsStream("/LogoHackathonsmall.png")) {
         if (icon != null) {
            primaryStage.getIcons().add(new Image(icon));
         }
      }
      primaryStage.setTitle("CARS: Hospital Client - " + config.hospital());
      primaryStage.setResizable(false);
      primaryStage.setScene(new Scene(root));
      primaryStage.show();
   }

   @Override
   public void stop() {
      if (mongoClient != null) {
         mongoClient.close();
      }
   }
}
