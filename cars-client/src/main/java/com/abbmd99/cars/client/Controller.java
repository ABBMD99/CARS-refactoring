package com.abbmd99.cars.client;

import com.abbmd99.cars.client.report.AccidentReportFactory;
import com.abbmd99.cars.client.report.AssignmentPoller;
import com.abbmd99.cars.client.repository.AccidentReportRepository;
import com.abbmd99.cars.client.ui.BodyPartImages;
import com.abbmd99.cars.client.util.Body;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXSlider;
import com.jfoenix.controls.JFXTextArea;
import com.jfoenix.controls.JFXTextField;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Window;

import java.io.File;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public class Controller {

   private static final String SELECTED_STYLE = "-fx-background-color: #27ae60; -fx-background-radius: 10;";
   private static final String UNSELECTED_STYLE = "-fx-background-color:  #0984e3; -fx-background-radius: 10;";

   private final AccidentReportRepository repository;
   private final AccidentReportFactory factory;
   private final AssignmentPoller poller;
   private final Set<Body> selectedParts = EnumSet.noneOf(Body.class);

   @FXML
   public AnchorPane pageOne, pageTwo, pageThree;
   public JFXButton descNextButton, infoNextButton;
   public Button submitButton;
   public JFXTextField nameDescTextField, injuryTextField, nameInfoTextField, locationTextField;
   public JFXSlider levelSlider;
   public JFXTextArea descriptionTextArea;
   public ToggleButton femaleToggle, maleToggle;
   public ImageView headButton, chestButton, leftArmButton, rightArmButton, rightLegButton, leftLegButton, waistButton;

   public Controller(AccidentReportRepository repository, AccidentReportFactory factory, AssignmentPoller poller) {
      this.repository = repository;
      this.factory = factory;
      this.poller = poller;
   }

   @FXML
   public void initialize() {
      bindBodyPart(headButton, Body.HEAD);
      bindBodyPart(chestButton, Body.CHEST);
      bindBodyPart(waistButton, Body.WAIST);
      bindBodyPart(leftArmButton, Body.LEFTARM);
      bindBodyPart(rightArmButton, Body.RIGHTARM);
      bindBodyPart(rightLegButton, Body.RIGHTLEG);
      bindBodyPart(leftLegButton, Body.LEFTLEG);
   }

   private void bindBodyPart(ImageView view, Body part) {
      view.setOnMouseClicked(event -> {
         boolean selected = !selectedParts.contains(part);
         if (selected) {
            selectedParts.add(part);
         } else {
            selectedParts.remove(part);
         }
         view.setImage(new Image(new File(BodyPartImages.path(part, selected)).getPath()));
      });
   }

   @FXML
   public void toggleClicked() {
      maleToggle.setStyle(maleToggle.isSelected() ? SELECTED_STYLE : UNSELECTED_STYLE);
      femaleToggle.setStyle(femaleToggle.isSelected() ? SELECTED_STYLE : UNSELECTED_STYLE);
   }

   public void onInfoNextClick() {
      showPage(pageTwo);
   }

   public void onDescNextClick() {
      showPage(pageThree);
   }

   private void showPage(AnchorPane page) {
      for (AnchorPane each : new AnchorPane[]{pageOne, pageTwo, pageThree}) {
         each.setOpacity(each == page ? 1 : 0);
      }
      page.toFront();
   }

   public void onSubmitButtonClick() {
      Accident accident = factory.create(
            nameInfoTextField.getText(),
            descriptionTextArea.getText(),
            (int) levelSlider.getValue(),
            maleToggle.isSelected(),
            femaleToggle.isSelected(),
            selectedParts,
            System.currentTimeMillis());

      Task<Optional<HospitalName>> submission = new Task<>() {
         @Override
         protected Optional<HospitalName> call() {
            String id = repository.submit(accident);
            return poller.waitForAssignment(id);
         }
      };
      submission.setOnSucceeded(event -> {
         HospitalName destination = submission.getValue().orElse(accident.getHospitalName());
         showAlert(Alert.AlertType.INFORMATION, "Report Dispatched Successfully", "Your Destination: " + destination);
         window().hide();
      });
      submission.setOnFailed(event -> {
         submitButton.setDisable(false);
         showAlert(Alert.AlertType.ERROR, "The report could not be sent",
               "Please check the connection and try again.\n" + submission.getException().getMessage());
      });

      submitButton.setDisable(true);
      Thread worker = new Thread(submission, "submit-report");
      worker.setDaemon(true);
      worker.start();
   }

   private void showAlert(Alert.AlertType type, String header, String content) {
      Alert alert = new Alert(type);
      alert.setTitle("Accident Destination");
      alert.setHeaderText(header);
      alert.setContentText(content);
      alert.showAndWait();
   }

   private Window window() {
      return submitButton.getScene().getWindow();
   }
}
