package com.abbmd99.cars.hospital.dashboard;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DashboardModel {

    private final List<Accident> patients = new ArrayList<>();
    private final Map<String, Accident> patientsByName = new LinkedHashMap<>();

    public DashboardModel(Hospital hospital) {
        if (hospital == null) {
            return;
        }
        for (Accident accident : hospital.getAccidents()) {
            if (accident != null && accident.getPatientName() != null) {
                patients.add(accident);
                patientsByName.put(accident.getPatientName(), accident);
            }
        }
    }

    public DashboardStatistics statistics() {
        return DashboardStatistics.of(patients);
    }

    public List<String> patientNames() {
        return List.copyOf(patientsByName.keySet());
    }

    public Optional<Accident> findByName(String name) {
        return Optional.ofNullable(patientsByName.get(name));
    }
}
