package com.abbmd99.cars.client.report;

import com.abbmd99.cars.client.repository.AccidentReportRepository;
import com.abbmd99.cars.common.enums.HospitalName;

import java.time.Duration;
import java.util.Optional;

public class AssignmentPoller {

    private final AccidentReportRepository repository;
    private final Duration interval;
    private final int maxAttempts;

    public AssignmentPoller(AccidentReportRepository repository, Duration interval, int maxAttempts) {
        this.repository = repository;
        this.interval = interval;
        this.maxAttempts = maxAttempts;
    }

    public Optional<HospitalName> waitForAssignment(String accidentId) {
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            try {
                Thread.sleep(interval.toMillis());
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return Optional.empty();
            }
            Optional<HospitalName> assigned = repository.findAssignedHospital(accidentId);
            if (assigned.isPresent()) {
                return assigned;
            }
        }
        return Optional.empty();
    }
}
