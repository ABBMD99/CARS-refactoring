package com.abbmd99.cars.common.model;

import com.abbmd99.cars.common.enums.HospitalName;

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
