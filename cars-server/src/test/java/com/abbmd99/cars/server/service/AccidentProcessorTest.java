package com.abbmd99.cars.server.service;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.server.repository.InMemoryAccidentRepository;
import com.abbmd99.cars.server.repository.InMemoryAdmissionRepository;
import com.abbmd99.cars.server.repository.InMemoryHospitalRepository;
import com.abbmd99.cars.server.routing.HospitalSelector;
import com.abbmd99.cars.server.seed.HospitalSeeder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The routing service, tested with in-memory repositories (fast, no database). */
class AccidentProcessorTest {

    private final InMemoryAccidentRepository accidents = new InMemoryAccidentRepository();
    private final InMemoryHospitalRepository hospitals = new InMemoryHospitalRepository();
    private final InMemoryAdmissionRepository admissions = new InMemoryAdmissionRepository(accidents, hospitals);
    private final AccidentProcessor processor =
            new AccidentProcessor(accidents, hospitals, admissions, new HospitalSelector());

    private static Accident report(String name, HospitalName requested) {
        return new Accident(name, false, List.of("HEAD"), 1_700_000_000_000L, "desc", requested, Sex.MALE, 1);
    }

    private Hospital storedHospital(HospitalName name) {
        return hospitals.findAll().stream().filter(h -> h.getHospitalName() == name).findFirst().orElseThrow();
    }

    @Test
    void routesPendingAccidentToRequestedHospital() {
        hospitals.insertAll(List.of(new Hospital(3, 0, 10, HospitalName.HOSPITAL3, List.of())));
        String id = accidents.store(report("Amina", HospitalName.HOSPITAL3));

        assertEquals(1, processor.processPending());

        Accident stored = accidents.load(id).orElseThrow();
        assertTrue(stored.isProcessed());
        assertEquals(HospitalName.HOSPITAL3, stored.getHospitalName());
    }

    @Test
    void savesHospitalWithIncrementedCountAndEmbeddedPatient() {
        hospitals.insertAll(List.of(new Hospital(3, 4, 10, HospitalName.HOSPITAL3, List.of())));
        accidents.store(report("Amina", HospitalName.HOSPITAL3));

        processor.processPending();

        Hospital hospital = storedHospital(HospitalName.HOSPITAL3);
        assertEquals(5, hospital.getNumPatients());
        assertEquals(List.of("Amina"), hospital.getAccidents().stream().map(Accident::getPatientName).toList());
    }

    @Test
    void leavesAccidentPendingWhenNoHospitalsExist() {
        String id = accidents.store(report("Amina", HospitalName.HOSPITAL3));

        assertEquals(0, processor.processPending());

        assertFalse(accidents.load(id).orElseThrow().isProcessed());
        assertEquals(0, admissions.count());
    }

    @Test
    void processPendingRoutesEveryPendingAccidentOnce() {
        hospitals.insertAll(List.of(new Hospital(3, 0, 10, HospitalName.HOSPITAL3, List.of())));
        accidents.store(report("Amina", HospitalName.HOSPITAL3));
        accidents.store(report("Youssef", HospitalName.HOSPITAL3));

        assertEquals(2, processor.processPending());
        assertEquals(0, processor.processPending(), "nothing is left to process the second time");
        assertEquals(2, storedHospital(HospitalName.HOSPITAL3).getNumPatients());
    }

    /** End-to-end scenario on the seeded data: HOSPITAL1 starts at 99/100 and HOSPITAL2 is full. */
    @Test
    void secondPatientGoesToNextHospitalOnceRequestedHospitalIsFull() {
        new HospitalSeeder().seedIfEmpty(hospitals);
        String first = accidents.store(report("First", HospitalName.HOSPITAL1));
        processor.processPending();
        String second = accidents.store(report("Second", HospitalName.HOSPITAL1));
        processor.processPending();

        assertEquals(HospitalName.HOSPITAL1, accidents.load(first).orElseThrow().getHospitalName());
        assertEquals(HospitalName.HOSPITAL3, accidents.load(second).orElseThrow().getHospitalName(),
                "HOSPITAL1 is now 100/100 and HOSPITAL2 is full, so the next with space is HOSPITAL3");
    }
}
