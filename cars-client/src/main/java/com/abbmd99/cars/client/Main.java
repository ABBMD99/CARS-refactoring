package com.abbmd99.cars.client;

import com.abbmd99.cars.client.report.AccidentReportFactory;
import com.abbmd99.cars.client.report.AssignmentPoller;
import com.abbmd99.cars.client.repository.AccidentReportRepository;
import com.abbmd99.cars.client.repository.mongo.MongoAccidentReportRepository;
import com.abbmd99.cars.common.persistence.MongoSettings;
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
import java.time.Duration;

public class Main extends Application {

   private MongoClient mongoClient;
   private AccidentReportRepository repository;

   public static void main(String[] args) {
      launch(args);
   }

   @Override
   public void init() {
      mongoClient = MongoClients.create(MongoSettings.resolveUri(System.getenv()));
      repository = new MongoAccidentReportRepository(
            mongoClient.getDatabase(MongoSettings.DATABASE).getCollection(MongoSettings.ACCIDENTS));
   }

   @Override
   public void start(Stage primaryStage) throws IOException {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
      loader.setControllerFactory(type -> new Controller(repository, new AccidentReportFactory(),
            new AssignmentPoller(repository, Duration.ofMillis(500), 20)));
      Parent root = loader.load();

      try (InputStream icon = getClass().getResourceAsStream("/img/Icon (1).png")) {
         if (icon != null) {
            primaryStage.getIcons().add(new Image(icon));
         }
      }
      primaryStage.setTitle("CARS: Client");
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
