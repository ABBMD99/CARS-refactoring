package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contract every {@link HospitalRepository} must respect.
 * The same tests run against the in-memory test double and against MongoDB, which proves
 * the test double can safely stand in for the real implementation in unit tests.
 */
public abstract class HospitalRepositoryContract {

    protected HospitalRepository repository;

    /** Returns a new, empty repository for each test. */
    protected abstract HospitalRepository createEmptyRepository();

    @BeforeEach
    void setUpRepository() {
        repository = createEmptyRepository();
    }

    private static Hospital hospital(int id, HospitalName name) {
        return new Hospital(id, 0, 100, name, List.of());
    }

    @Test
    void startsEmpty() {
        assertEquals(0, repository.count());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void countReflectsInserts() {
        repository.insertAll(List.of(hospital(1, HospitalName.HOSPITAL1), hospital(2, HospitalName.HOSPITAL2)));

        assertEquals(2, repository.count());
    }

    @Test
    void findAllReturnsHospitalsInIdOrder() {
        repository.insertAll(List.of(
                hospital(3, HospitalName.HOSPITAL3),
                hospital(1, HospitalName.HOSPITAL1),
                hospital(2, HospitalName.HOSPITAL2)));

        assertEquals(List.of(1, 2, 3), repository.findAll().stream().map(Hospital::getId).toList());
    }

    @Test
    void saveReplacesHospitalById() {
        repository.insertAll(List.of(hospital(1, HospitalName.HOSPITAL1), hospital(2, HospitalName.HOSPITAL2)));
        Hospital updated = repository.findAll().get(0);
        updated.setNumPatients(5);
        Accident patient = new Accident();
        patient.setPatientName("Amina");
        updated.addAccident(patient);

        repository.save(updated);

        Hospital reloaded = repository.findAll().get(0);
        assertEquals(5, reloaded.getNumPatients());
        assertEquals("Amina", reloaded.getAccidents().get(0).getPatientName());
        assertEquals(0, repository.findAll().get(1).getNumPatients(), "other hospitals are untouched");
        assertEquals(2, repository.count());
    }

    @Test
    void insertAllWithEmptyListDoesNothing() {
        repository.insertAll(List.of());

        assertEquals(0, repository.count());
    }
}
