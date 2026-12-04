package com.abbmd99.cars.api.service;

import com.abbmd99.cars.api.dto.AccidentRequest;
import com.abbmd99.cars.api.dto.Responses.AccidentCreated;
import com.abbmd99.cars.api.dto.Responses.AccidentStatus;
import com.abbmd99.cars.api.dto.Responses.HospitalPatients;
import com.abbmd99.cars.api.dto.Responses.PatientSummary;
import com.abbmd99.cars.api.store.AccidentStore;
import com.abbmd99.cars.api.store.HospitalStore;
import com.abbmd99.cars.api.validation.AccidentRequestValidator;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Severity;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.triage.TriagePolicy;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

public class AccidentReportService {

    private final AccidentStore accidents;
    private final HospitalStore hospitals;
    private final AccidentRequestValidator validator;
    private final Clock clock;

    public AccidentReportService(AccidentStore accidents, HospitalStore hospitals,
                                 AccidentRequestValidator validator, Clock clock) {
        this.accidents = accidents;
        this.hospitals = hospitals;
        this.validator = validator;
        this.clock = clock;
    }

    public AccidentCreated submit(AccidentRequest request) {
        List<String> errors = validator.validate(request);
        if (!errors.isEmpty()) {
            throw new InvalidRequestException(errors);
        }
        HospitalName requested = TriagePolicy.requestedHospitalFor(request.severity());
        List<String> injuries = request.injuries() == null ? List.of()
                : request.injuries().stream().map(injury -> injury.trim().toUpperCase()).toList();
        Accident accident = new Accident(request.patientName().trim(), false, injuries, clock.millis(),
                request.description(), requested, Sex.fromString(request.sex()), request.severity());

        String id = accidents.insert(accident);
        return new AccidentCreated(id, false, requested.name());
    }

    public Optional<AccidentStatus> status(String accidentId) {
        return accidents.findById(accidentId).map(accident -> new AccidentStatus(
                accident.getId(),
                accident.getPatientName(),
                accident.isProcessed(),
                accident.isProcessed() && accident.getHospitalName() != null ? accident.getHospitalName().name() : null));
    }

    public Optional<HospitalPatients> patients(String hospitalName) {
        HospitalName name;
        try {
            name = HospitalName.valueOf(hospitalName.trim().toUpperCase());
        } catch (IllegalArgumentException unknown) {
            return Optional.empty();
        }
        return hospitals.findByName(name).map(AccidentReportService::toPatients);
    }

    private static HospitalPatients toPatients(Hospital hospital) {
        List<PatientSummary> patients = hospital.getAccidents().stream()
                .filter(accident -> accident.getPatientName() != null)
                .map(accident -> new PatientSummary(accident.getPatientName(),
                        Severity.fromValue(accident.getSeverity()).label(),
                        accident.getInjuries(), accident.getTime()))
                .toList();
        return new HospitalPatients(hospital.getHospitalName().name(), hospital.getNumPatients(),
                hospital.getMaxOccupancy(), patients);
    }
}
