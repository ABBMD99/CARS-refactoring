package com.abbmd99.cars.hospital;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.jfoenix.controls.JFXListView;
import com.jfoenix.controls.JFXTextArea;
import com.jfoenix.controls.JFXTextField;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.bson.Document;

import java.text.SimpleDateFormat;
import java.util.*;

public class Controller {

    private HospitalName hospitalName = HospitalName.HOSPITAL5;
    private final Map<String, Accident> accidentHashMap = new HashMap<>();
    private int total, mild, moderate, severe;

    @FXML
    public JFXTextField nameField, sevField, injField, timeField, totalField, mildField, moderateField, severeField;
    @FXML
    public JFXTextArea descField;
    @FXML
    public JFXListView<Label> patientList;

    @FXML
    public void onRefresh() {
        total = 0;
        mild = 0;
        moderate = 0;
        severe = 0;
        accidentHashMap.clear();

        MongoDBBridge mongoDBBridge = new MongoDBBridge();
        Document hospitalDoc = mongoDBBridge.get(hospitalName);
        if (hospitalDoc == null) {
            System.out.println("No hospital data found for " + hospitalName);
            return;
        }

        Hospital hospital = HospitalDocumentMapper.fromDocument(hospitalDoc);
        List<Accident> accidentList = hospital != null ? hospital.getAccidents() : Collections.emptyList();

        for (Accident accident : accidentList) {
            if (accident == null || accident.getPatientName() == null) {
                continue;
            }
            total++;
            accidentHashMap.put(accident.getPatientName(), accident);
            int severityVal = accident.getSeverity();
            switch (severityVal) {
                case 1:
                    mild++;
                    break;
                case 2:
                    moderate++;
                    break;
                case 3:
                    severe++;
                    break;
                default:
                    break;
            }
        }

        if (totalField != null) totalField.setText(total + " people");
        if (mildField != null) mildField.setText(mild + " people");
        if (moderateField != null) moderateField.setText(moderate + " people");
        if (severeField != null) severeField.setText(severe + " people");

        if (patientList != null) {
            patientList.getItems().clear();
            for (String key : accidentHashMap.keySet()) {
                patientList.getItems().add(new Label(key));
            }
        }
    }

    @FXML
    public void onInfo() {
        if (patientList == null || patientList.getItems().isEmpty() || patientList.getSelectionModel().getSelectedItem() == null) {
            return;
        }

        String name = patientList.getSelectionModel().getSelectedItem().getText();
        Accident accident = accidentHashMap.get(name);
        if (accident == null) {
            return;
        }

        if (nameField != null) nameField.setText(name);

        String sevString = "";
        switch (accident.getSeverity()) {
            case 1:
                sevString = "Mild";
                break;
            case 2:
                sevString = "Moderate";
                break;
            case 3:
                sevString = "Severe";
                break;
            default:
                sevString = "Normal";
                break;
        }
        if (sevField != null) sevField.setText(sevString);

        StringBuilder injuriesBuilder = new StringBuilder();
        if (accident.getInjuries() != null) {
            for (String injury : accident.getInjuries()) {
                injuriesBuilder.append(injury).append(", ");
            }
        }
        if (injField != null) injField.setText(injuriesBuilder.toString());

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss,SSS", Locale.US);
        GregorianCalendar calendar = new GregorianCalendar(TimeZone.getTimeZone("US/Central"));
        calendar.setTimeInMillis(accident.getTime());

        if (timeField != null) timeField.setText(sdf.format(calendar.getTime()));
        if (descField != null) descField.setText(accident.getDescription());
    }
}
