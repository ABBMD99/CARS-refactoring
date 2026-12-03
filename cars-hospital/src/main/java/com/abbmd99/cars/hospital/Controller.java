package com.abbmd99.cars.hospital;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.hospital.dashboard.DashboardModel;
import com.abbmd99.cars.hospital.dashboard.DashboardStatistics;
import com.abbmd99.cars.hospital.dashboard.PatientDetails;
import com.abbmd99.cars.hospital.repository.HospitalDashboardRepository;
import com.jfoenix.controls.JFXListView;
import com.jfoenix.controls.JFXTextArea;
import com.jfoenix.controls.JFXTextField;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Optional;

public class Controller {

    private static final Logger LOG = System.getLogger(Controller.class.getName());

    private final HospitalDashboardRepository repository;
    private final HospitalName hospitalName;
    private DashboardModel model = new DashboardModel(null);

    @FXML
    public JFXTextField nameField, sevField, injField, timeField, totalField, mildField, moderateField, severeField;
    @FXML
    public JFXTextArea descField;
    @FXML
    public JFXListView<Label> patientList;

    public Controller(HospitalDashboardRepository repository, HospitalName hospitalName) {
        this.repository = repository;
        this.hospitalName = hospitalName;
    }

    @FXML
    public void onRefresh() {
        var hospital = repository.findByName(hospitalName);
        if (hospital.isEmpty()) {
            LOG.log(Level.WARNING, "No hospital data found for {0}", hospitalName);
            return;
        }
        model = new DashboardModel(hospital.get());

        DashboardStatistics statistics = model.statistics();
        totalField.setText(statistics.total() + " people");
        mildField.setText(statistics.mild() + " people");
        moderateField.setText(statistics.moderate() + " people");
        severeField.setText(statistics.severe() + " people");

        patientList.getItems().setAll(model.patientNames().stream().map(Label::new).toList());
    }

    @FXML
    public void onInfo() {
        Label selected = patientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Optional<Accident> patient = model.findByName(selected.getText());
        patient.ifPresent(this::showDetails);
    }

    private void showDetails(Accident accident) {
        nameField.setText(accident.getPatientName());
        sevField.setText(PatientDetails.severityText(accident.getSeverity()));
        injField.setText(PatientDetails.injuriesText(accident.getInjuries()));
        timeField.setText(PatientDetails.timeText(accident.getTime()));
        descField.setText(accident.getDescription());
    }
}
