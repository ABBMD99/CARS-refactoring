package com.abbmd99.cars.client.report;

import com.abbmd99.cars.common.enums.HospitalName;

import java.util.Optional;

public final class DestinationMessage {

    static final String PENDING = "Your report was received. The destination hospital is not assigned yet: "
            + "please keep the patient stable and contact the dispatch center.";

    private DestinationMessage() {
    }

    public static String of(Optional<HospitalName> assignedHospital) {
        return assignedHospital.map(hospital -> "Your Destination: " + hospital).orElse(PENDING);
    }
}
