package com.abbmd99.cars.common.persistence;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public final class HospitalDocumentMapper {

    public static final String ID = "id";
    public static final String NUM_PATIENTS = "numPatients";
    public static final String MAX_OCCUPANCY = "maxOccupancy";
    public static final String HOSPITAL_NAME = "hospitalName";
    public static final String ACCIDENTS = "accidents";

    public static final int DEFAULT_MAX_OCCUPANCY = 100;

    private HospitalDocumentMapper() {
    }

    public static Document toDocument(Hospital hospital) {
        List<Document> accidentDocuments = new ArrayList<>();
        if (hospital.getAccidents() != null) {
            for (Accident accident : hospital.getAccidents()) {
                if (accident != null) {
                    accidentDocuments.add(AccidentDocumentMapper.toDocument(accident));
                }
            }
        }

        return new Document()
                .append(ID, hospital.getId())
                .append(NUM_PATIENTS, hospital.getNumPatients())
                .append(MAX_OCCUPANCY, hospital.getMaxOccupancy())
                .append(HOSPITAL_NAME, hospital.getHospitalName() != null ? hospital.getHospitalName().name() : null)
                .append(ACCIDENTS, accidentDocuments);
    }

    public static Hospital fromDocument(Document document) {
        if (document == null) {
            return null;
        }

        Hospital hospital = new Hospital();
        Integer id = DocumentValues.intOrNull(document, ID);
        hospital.setId(id != null ? id : 0);

        Integer patients = DocumentValues.intOrNull(document, NUM_PATIENTS);
        hospital.setNumPatients(patients != null ? patients : 0);

        Integer maxOccupancy = DocumentValues.intOrNull(document, MAX_OCCUPANCY);
        hospital.setMaxOccupancy(maxOccupancy != null ? maxOccupancy : DEFAULT_MAX_OCCUPANCY);

        DocumentValues.hospitalNameOf(document, HOSPITAL_NAME).ifPresent(hospital::setHospitalName);

        List<?> rawAccidents = document.get(ACCIDENTS, List.class);
        List<Accident> accidents = new ArrayList<>();
        if (rawAccidents != null) {
            for (Object rawAccident : rawAccidents) {
                if (rawAccident instanceof Document accidentDocument) {
                    accidents.add(AccidentDocumentMapper.fromDocument(accidentDocument));
                }
            }
        }
        hospital.setAccidents(accidents);

        return hospital;
    }
}
