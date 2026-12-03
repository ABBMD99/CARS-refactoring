package com.abbmd99.cars.server.seed;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.server.repository.HospitalRepository;

import java.util.List;

/**
 * Creates the initial hospitals when the database is empty.
 * HOSPITAL1 starts at 99/100 and HOSPITAL2 is already full, which makes the
 * "requested hospital is full" path easy to demonstrate.
 */
public class HospitalSeeder {

    public static List<Hospital> defaultHospitals() {
        return List.of(
                new Hospital(1, 99, 100, HospitalName.HOSPITAL1, List.of()),
                new Hospital(2, 100, 100, HospitalName.HOSPITAL2, List.of()),
                new Hospital(3, 0, 100, HospitalName.HOSPITAL3, List.of()),
                new Hospital(4, 0, 100, HospitalName.HOSPITAL4, List.of()),
                new Hospital(5, 0, 100, HospitalName.HOSPITAL5, List.of()),
                new Hospital(6, 0, 100, HospitalName.HOSPITAL6, List.of()));
    }

    /** @return {@code true} if the hospitals were created, {@code false} if some already existed */
    public boolean seedIfEmpty(HospitalRepository hospitals) {
        if (hospitals.count() > 0) {
            return false;
        }
        hospitals.insertAll(defaultHospitals());
        return true;
    }
}
