package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

public class InMemoryAdmissionRepository implements AdmissionRepository {

    private final InMemoryAccidentRepository accidents;
    private final InMemoryHospitalRepository hospitals;
    private int admissions;

    public InMemoryAdmissionRepository(InMemoryAccidentRepository accidents, InMemoryHospitalRepository hospitals) {
        this.accidents = accidents;
        this.hospitals = hospitals;
    }

    @Override
    public void admit(Accident processedAccident, Hospital updatedHospital) {
        hospitals.replace(updatedHospital);
        accidents.replace(processedAccident);
        admissions++;
    }

    public int count() {
        return admissions;
    }
}
