package com.abbmd99.cars.api.validation;

import com.abbmd99.cars.api.dto.AccidentRequest;
import com.abbmd99.cars.common.enums.Injuries;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.triage.TriagePolicy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AccidentRequestValidator {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;

    public List<String> validate(AccidentRequest request) {
        List<String> errors = new ArrayList<>();
        if (request == null) {
            errors.add("body: a JSON object is required");
            return errors;
        }

        if (request.patientName() == null || request.patientName().isBlank()) {
            errors.add("patientName: is required");
        } else if (request.patientName().trim().length() > MAX_NAME_LENGTH) {
            errors.add("patientName: must be at most " + MAX_NAME_LENGTH + " characters");
        }

        if (request.severity() == null) {
            errors.add("severity: is required");
        } else if (request.severity() < TriagePolicy.MIN_SEVERITY || request.severity() > TriagePolicy.MAX_SEVERITY) {
            errors.add("severity: must be between " + TriagePolicy.MIN_SEVERITY + " and " + TriagePolicy.MAX_SEVERITY);
        }

        if (request.sex() != null && !isOneOf(request.sex(), Sex.values())) {
            errors.add("sex: must be one of " + Arrays.toString(Sex.values()));
        }

        if (request.injuries() != null) {
            for (String injury : request.injuries()) {
                if (injury == null || !isOneOf(injury, Injuries.values())) {
                    errors.add("injuries: unknown injury '" + injury + "', expected one of "
                            + Arrays.toString(Injuries.values()));
                }
            }
        }

        if (request.description() != null && request.description().length() > MAX_DESCRIPTION_LENGTH) {
            errors.add("description: must be at most " + MAX_DESCRIPTION_LENGTH + " characters");
        }
        return errors;
    }

    private static boolean isOneOf(String value, Enum<?>[] allowed) {
        String normalized = value.trim().toUpperCase();
        return Arrays.stream(allowed).anyMatch(constant -> constant.name().equals(normalized));
    }
}
