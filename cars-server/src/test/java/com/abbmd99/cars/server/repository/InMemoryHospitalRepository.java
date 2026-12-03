package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Test double: a hospital "database" in memory.
 * It stores copies, like a real database would, so a test cannot pass by accidentally
 * sharing the same object between the code under test and the storage.
 */
public class InMemoryHospitalRepository implements HospitalRepository {

    private final Map<Integer, Hospital> hospitalsById = new TreeMap<>();
    private int saveCount;

    @Override
    public long count() {
        return hospitalsById.size();
    }

    @Override
    public List<Hospital> findAll() {
        return hospitalsById.values().stream()
                .sorted(Comparator.comparingInt(Hospital::getId))
                .map(InMemoryHospitalRepository::copy)
                .toList();
    }

    @Override
    public void save(Hospital hospital) {
        if (hospitalsById.containsKey(hospital.getId())) {
            hospitalsById.put(hospital.getId(), copy(hospital));
            saveCount++;
        }
    }

    @Override
    public void insertAll(List<Hospital> hospitals) {
        hospitals.forEach(hospital -> hospitalsById.put(hospital.getId(), copy(hospital)));
    }

    /** Test helper: number of successful {@link #save} calls. */
    public int saveCount() {
        return saveCount;
    }

    static Hospital copy(Hospital source) {
        List<Accident> accidents = new ArrayList<>();
        source.getAccidents().forEach(accident -> accidents.add(InMemoryAccidentRepository.copy(accident)));
        return new Hospital(source.getId(), source.getNumPatients(), source.getMaxOccupancy(),
                source.getHospitalName(), accidents);
    }
}
