package com.abbmd99.cars.common.model;

import com.abbmd99.cars.common.enums.HospitalName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HospitalTest {

    @ParameterizedTest(name = "{0}/{1} patients -> full={2}")
    @CsvSource({
            "99, 100, false",   // just below capacity
            "100, 100, true",   // exactly at capacity
            "101, 100, true",   // over capacity
            "0, 100, false",    // empty
            "5, 0, false",      // capacity 0 means 'no limit' (never full)
            "5, -1, false"      // negative capacity also means 'no limit'
    })
    void isFullComparesPatientsWithCapacity(int patients, int capacity, boolean expectedFull) {
        Hospital hospital = new Hospital(1, patients, capacity, HospitalName.HOSPITAL1, List.of());

        assertEquals(expectedFull, hospital.isFull());
    }

    @Test
    void constructorCopiesAccidentList() {
        List<Accident> source = new ArrayList<>();
        Hospital hospital = new Hospital(1, 0, 10, HospitalName.HOSPITAL1, source);

        source.add(new Accident());

        assertTrue(hospital.getAccidents().isEmpty());
    }

    @Test
    void nullAccidentsBecomeEmptyList() {
        Hospital hospital = new Hospital(1, 0, 10, HospitalName.HOSPITAL1, null);

        assertTrue(hospital.getAccidents().isEmpty());
    }

    @Test
    void addAccidentAppends() {
        Hospital hospital = new Hospital(1, 0, 10, HospitalName.HOSPITAL1, List.of());
        Accident accident = new Accident();

        hospital.addAccident(accident);

        assertEquals(List.of(accident), hospital.getAccidents());
    }
}
