package com.abbmd99.cars.hospital.config;

import com.abbmd99.cars.common.enums.HospitalName;

import java.util.Arrays;
import java.util.Map;

public record DashboardConfig(HospitalName hospital) {

    public static final HospitalName DEFAULT_HOSPITAL = HospitalName.HOSPITAL5;

    public static DashboardConfig from(Map<String, String> namedArguments, Map<String, String> environment) {
        String raw = namedArguments.get("hospital");
        if (raw == null || raw.isBlank()) {
            raw = environment.get("CARS_HOSPITAL");
        }
        if (raw == null || raw.isBlank()) {
            return new DashboardConfig(DEFAULT_HOSPITAL);
        }
        try {
            return new DashboardConfig(HospitalName.valueOf(raw.trim().toUpperCase()));
        } catch (IllegalArgumentException unknown) {
            throw new IllegalArgumentException("Unknown hospital '" + raw + "', expected one of "
                    + Arrays.toString(HospitalName.values()), unknown);
        }
    }
}
