package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

/**
 * Test double for {@link AdmissionRepository}. Both in-memory stores are updated together;
 * no failure can happen between the two writes, so the operation is trivially atomic.
 * (Real atomicity is checked against MongoDB in AdmissionAtomicityIT.)
 */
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

    /** Test helper: number of admissions recorded. */
    public int count() {
        return admissions;
    }
}
