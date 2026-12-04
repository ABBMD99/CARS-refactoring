package com.abbmd99.cars.common.triage;

import com.abbmd99.cars.common.enums.HospitalName;

public final class TriagePolicy {

    public static final int MIN_SEVERITY = 0;
    public static final int MAX_SEVERITY = 3;

    private TriagePolicy() {
    }

    public static HospitalName requestedHospitalFor(int severity) {
        return switch (severity) {
            case 1 -> HospitalName.HOSPITAL1;
            case 2 -> HospitalName.HOSPITAL3;
            case 3 -> HospitalName.HOSPITAL5;
            default -> HospitalName.HOSPITAL6;
        };
    }
}
