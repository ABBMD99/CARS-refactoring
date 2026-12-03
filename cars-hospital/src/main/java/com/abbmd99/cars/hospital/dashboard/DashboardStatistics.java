package com.abbmd99.cars.hospital.dashboard;

import com.abbmd99.cars.common.enums.Severity;
import com.abbmd99.cars.common.model.Accident;

import java.util.List;

public record DashboardStatistics(int total, int mild, int moderate, int severe) {

    public static DashboardStatistics of(List<Accident> patients) {
        return new DashboardStatistics(patients.size(),
                count(patients, Severity.MILD),
                count(patients, Severity.MODERATE),
                count(patients, Severity.SEVERE));
    }

    private static int count(List<Accident> patients, Severity severity) {
        return (int) patients.stream()
                .filter(patient -> Severity.fromValue(patient.getSeverity()) == severity)
                .count();
    }
}
