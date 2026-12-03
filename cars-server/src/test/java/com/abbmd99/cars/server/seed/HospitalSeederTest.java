package com.abbmd99.cars.server.seed;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.server.repository.InMemoryHospitalRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HospitalSeederTest {

    private final InMemoryHospitalRepository hospitals = new InMemoryHospitalRepository();
    private final HospitalSeeder seeder = new HospitalSeeder();

    @Test
    void seedsSixDefaultHospitalsWhenEmpty() {
        assertTrue(seeder.seedIfEmpty(hospitals));

        List<Hospital> seeded = hospitals.findAll();
        assertEquals(6, seeded.size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6), seeded.stream().map(Hospital::getId).toList());
        assertEquals(HospitalName.HOSPITAL1, seeded.get(0).getHospitalName());
        assertEquals(99, seeded.get(0).getNumPatients());
        assertTrue(seeded.get(1).isFull(), "HOSPITAL2 starts full (100/100)");
        assertEquals(0, seeded.get(2).getNumPatients());
        seeded.forEach(hospital -> assertEquals(100, hospital.getMaxOccupancy()));
    }

    @Test
    void doesNothingWhenHospitalsExist() {
        hospitals.insertAll(List.of(new Hospital(9, 1, 5, HospitalName.HOSPITAL4, List.of())));

        assertFalse(seeder.seedIfEmpty(hospitals));
        assertEquals(1, hospitals.count());
    }
}
