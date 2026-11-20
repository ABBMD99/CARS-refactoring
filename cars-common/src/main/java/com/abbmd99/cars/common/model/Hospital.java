package com.abbmd99.cars.common.model;

import com.abbmd99.cars.common.enums.HospitalName;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure domain model representing a hospital and its capacity.
 */
public class Hospital {

    private int id;
    private int numPatients;
    private int maxOccupancy;
    private HospitalName hospitalName;
    private List<Accident> accidents;

    public Hospital() {
        this.accidents = new ArrayList<>();
    }

    public Hospital(int id, int numPatients, int maxOccupancy, HospitalName hospitalName, List<Accident> accidents) {
        this.id = id;
        this.numPatients = numPatients;
        this.maxOccupancy = maxOccupancy;
        this.hospitalName = hospitalName;
        this.accidents = accidents != null ? new ArrayList<>(accidents) : new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNumPatients() {
        return numPatients;
    }

    public void setNumPatients(int numPatients) {
        this.numPatients = numPatients;
    }

    public int getMaxOccupancy() {
        return maxOccupancy;
    }

    public void setMaxOccupancy(int maxOccupancy) {
        this.maxOccupancy = maxOccupancy;
    }

    public HospitalName getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(HospitalName hospitalName) {
        this.hospitalName = hospitalName;
    }

    public List<Accident> getAccidents() {
        return accidents;
    }

    public void setAccidents(List<Accident> accidents) {
        this.accidents = accidents != null ? new ArrayList<>(accidents) : new ArrayList<>();
    }

    public void addAccident(Accident accident) {
        if (this.accidents == null) {
            this.accidents = new ArrayList<>();
        }
        this.accidents.add(accident);
    }

    /**
     * Checks if hospital has reached capacity.
     */
    public boolean isFull() {
        if (maxOccupancy <= 0) {
            return false;
        }
        return numPatients >= maxOccupancy;
    }

    /**
     * Backward-compatibility alias for legacy code calling isfull().
     */
    public boolean isfull() {
        return isFull();
    }

    public Document toDocument() {
        List<Document> accidentDocs = new ArrayList<>();
        if (accidents != null) {
            for (Accident a : accidents) {
                if (a != null) {
                    accidentDocs.add(a.toDocument());
                }
            }
        }

        Document doc = new Document();
        doc.append("id", id)
           .append("numPatients", numPatients)
           .append("maxOccupancy", maxOccupancy)
           .append("hospitalName", hospitalName != null ? hospitalName.name() : null)
           .append("accidents", accidentDocs);
        return doc;
    }

    public Document toDBObject() {
        return toDocument();
    }

    public static Hospital fromDocument(Document doc) {
        if (doc == null) {
            return null;
        }

        Hospital hospital = new Hospital();
        Integer idVal = doc.getInteger("id");
        hospital.setId(idVal != null ? idVal : 0);

        Integer patientsVal = doc.getInteger("numPatients");
        hospital.setNumPatients(patientsVal != null ? patientsVal : 0);

        Integer maxOccVal = doc.getInteger("maxOccupancy");
        hospital.setMaxOccupancy(maxOccVal != null ? maxOccVal : 100);

        String hospStr = doc.getString("hospitalName");
        if (hospStr != null) {
            try {
                hospital.setHospitalName(HospitalName.valueOf(hospStr));
            } catch (IllegalArgumentException ignored) {}
        }

        List<?> rawAccidents = doc.get("accidents", List.class);
        List<Accident> accidentList = new ArrayList<>();
        if (rawAccidents != null) {
            for (Object obj : rawAccidents) {
                if (obj instanceof Document) {
                    accidentList.add(Accident.fromDocument((Document) obj));
                }
            }
        }
        hospital.setAccidents(accidentList);

        return hospital;
    }

    @Override
    public String toString() {
        return "Hospital{" +
                "id=" + id +
                ", numPatients=" + numPatients +
                ", maxOccupancy=" + maxOccupancy +
                ", hospitalName=" + hospitalName +
                ", accidentsCount=" + (accidents != null ? accidents.size() : 0) +
                '}';
    }
}
