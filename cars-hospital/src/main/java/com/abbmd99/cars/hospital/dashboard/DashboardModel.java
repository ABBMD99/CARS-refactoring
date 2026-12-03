package com.abbmd99.cars.hospital.dashboard;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DashboardModel {

    private final List<Accident> patients = new ArrayList<>();

    public DashboardModel(Hospital hospital) {
        if (hospital == null) {
            return;
        }
        for (Accident accident : hospital.getAccidents()) {
            if (accident != null && accident.getPatientName() != null) {
                patients.add(accident);
            }
        }
    }

    public DashboardStatistics statistics() {
        return DashboardStatistics.of(patients);
    }

    public List<String> patientNames() {
        return patients.stream().map(Accident::getPatientName).toList();
    }

    public Optional<Accident> patientAt(int index) {
        return index >= 0 && index < patients.size() ? Optional.of(patients.get(index)) : Optional.empty();
    }
}
