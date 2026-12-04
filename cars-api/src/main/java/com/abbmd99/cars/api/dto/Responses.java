package com.abbmd99.cars.api.dto;

import java.util.List;

public final class Responses {

    private Responses() {
    }

    public record Health(String status) {
    }

    public record AccidentCreated(String id, boolean processed, String requestedHospital) {
    }

    public record AccidentStatus(String id, String patientName, boolean processed, String assignedHospital) {
    }

    public record PatientSummary(String patientName, String severity, List<String> injuries, long time) {
    }

    public record HospitalPatients(String hospital, int numPatients, int maxOccupancy, List<PatientSummary> patients) {
    }

    public record Error(List<String> errors) {
    }
}
