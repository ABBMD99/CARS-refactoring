package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public abstract class AdmissionRepositoryContract {

    protected AccidentRepository accidents;
    protected HospitalRepository hospitals;
    protected AdmissionRepository admissions;

    protected abstract void createEmptyRepositories();

    protected abstract String store(Accident accident);

    protected abstract Accident load(String id);

    @BeforeEach
    void setUpRepositories() {
        createEmptyRepositories();
        hospitals.insertAll(List.of(
                new Hospital(1, 0, 100, HospitalName.HOSPITAL1, List.of()),
                new Hospital(3, 4, 100, HospitalName.HOSPITAL3, List.of())));
    }

    @Test
    void admitStoresTheProcessedAccidentAndTheUpdatedHospital() {
        String id = store(new Accident("Amina", false, List.of("HEAD"), 1L, "desc", HospitalName.HOSPITAL3, Sex.FEMALE, 2));
        Accident accident = accidents.findUnprocessed().get(0);
        Hospital hospital = hospitals.findAll().get(1);
        accident.setProcessed(true);
        hospital.setNumPatients(5);
        hospital.addAccident(accident);

        admissions.admit(accident, hospital);

        assertTrue(accidents.findUnprocessed().isEmpty());
        Accident stored = load(id);
        assertTrue(stored.isProcessed());
        assertEquals(List.of("HEAD"), stored.getInjuries());
        Hospital storedHospital = hospitals.findAll().get(1);
        assertEquals(5, storedHospital.getNumPatients());
        assertEquals("Amina", storedHospital.getAccidents().get(0).getPatientName());
        assertEquals(0, hospitals.findAll().get(0).getNumPatients(), "other hospitals are untouched");
    }
}
