package com.abbmd99.cars.common.model;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure domain model representing an accident report.
 * It has no dependency on the database: see AccidentDocumentMapper for the storage format.
 */
public class Accident {

    private String id;
    private String patientName;
    private boolean processed;
    private List<String> injuries;
    private long time;
    private String description;
    private HospitalName hospitalName;
    private Sex sex;
    private int severity;

    public Accident() {
        this.injuries = new ArrayList<>();
    }

    public Accident(String patientName, boolean processed, List<String> injuries, long time,
                    String description, HospitalName hospitalName, Sex sex, int severity) {
        this.patientName = patientName;
        this.processed = processed;
        this.injuries = injuries != null ? new ArrayList<>(injuries) : new ArrayList<>();
        this.time = time;
        this.description = description;
        this.hospitalName = hospitalName;
        this.sex = sex;
        this.severity = severity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }

    public List<String> getInjuries() {
        return injuries;
    }

    public void setInjuries(List<String> injuries) {
        this.injuries = injuries != null ? new ArrayList<>(injuries) : new ArrayList<>();
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public HospitalName getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(HospitalName hospitalName) {
        this.hospitalName = hospitalName;
    }

    public Sex getSex() {
        return sex;
    }

    public void setSex(Sex sex) {
        this.sex = sex;
    }

    public int getSeverity() {
        return severity;
    }

    public void setSeverity(int severity) {
        this.severity = severity;
    }

    @Override
    public String toString() {
        return "Accident{" +
                "id='" + id + '\'' +
                ", patientName='" + patientName + '\'' +
                ", processed=" + processed +
                ", injuries=" + injuries +
                ", time=" + time +
                ", hospitalName=" + hospitalName +
                ", sex=" + sex +
                ", severity=" + severity +
                '}';
    }
}
