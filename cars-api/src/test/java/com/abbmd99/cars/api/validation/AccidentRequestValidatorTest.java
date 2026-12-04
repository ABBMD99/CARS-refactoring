package com.abbmd99.cars.api.validation;

import com.abbmd99.cars.api.dto.AccidentRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccidentRequestValidatorTest {

    private final AccidentRequestValidator validator = new AccidentRequestValidator();

    private static AccidentRequest withSeverity(Integer severity) {
        return new AccidentRequest("Amina", severity, "FEMALE", List.of("HEAD"), "Car crash");
    }

    @ParameterizedTest(name = "severity {0} is accepted")
    @ValueSource(ints = {0, 1, 2, 3})
    void severityWithinRangeIsAccepted(int severity) {
        assertTrue(validator.validate(withSeverity(severity)).isEmpty());
    }

    @ParameterizedTest(name = "severity {0} is rejected")
    @ValueSource(ints = {-1, 4, 99})
    void severityOutsideRangeIsRejected(int severity) {
        assertEquals(List.of("severity: must be between 0 and 3"), validator.validate(withSeverity(severity)));
    }

    @Test
    void missingSeverityIsRejected() {
        assertEquals(List.of("severity: is required"), validator.validate(withSeverity(null)));
    }

    @ParameterizedTest(name = "name \"{0}\" is rejected")
    @ValueSource(strings = {"", "   "})
    void blankNameIsRejected(String name) {
        assertEquals(List.of("patientName: is required"),
                validator.validate(new AccidentRequest(name, 1, null, null, null)));
    }

    @Test
    void nameLongerThan100CharactersIsRejected() {
        assertTrue(validator.validate(new AccidentRequest("a".repeat(100), 1, null, null, null)).isEmpty());
        assertEquals(List.of("patientName: must be at most 100 characters"),
                validator.validate(new AccidentRequest("a".repeat(101), 1, null, null, null)));
    }

    @Test
    void unknownSexAndInjuryAreRejectedTogether() {
        List<String> errors = validator.validate(new AccidentRequest("Amina", 1, "robot", List.of("HEAD", "TAIL"), null));

        assertEquals(2, errors.size());
        assertTrue(errors.get(0).startsWith("sex: must be one of"));
        assertTrue(errors.get(1).startsWith("injuries: unknown injury 'TAIL'"));
    }

    @Test
    void valuesAreCaseInsensitiveAndOptionalFieldsMayBeMissing() {
        assertTrue(validator.validate(new AccidentRequest("Amina", 2, "female", List.of("left_arm"), null)).isEmpty());
        assertTrue(validator.validate(new AccidentRequest("Amina", 2, null, null, null)).isEmpty());
    }

    @Test
    void missingBodyIsRejected() {
        assertEquals(List.of("body: a JSON object is required"), validator.validate(null));
    }
}
