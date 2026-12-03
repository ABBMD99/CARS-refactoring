package com.abbmd99.cars.common.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SeverityTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"0, NORMAL", "1, MILD", "2, MODERATE", "3, SEVERE"})
    void fromValueMapsEachLevel(int value, Severity expected) {
        assertEquals(expected, Severity.fromValue(value));
        assertEquals(value, expected.getValue());
    }

    @ParameterizedTest(name = "{0} -> \"{1}\"")
    @CsvSource({"NORMAL, Normal", "MILD, Mild", "MODERATE, Moderate", "SEVERE, Severe"})
    void labelForEachLevel(Severity severity, String expectedLabel) {
        assertEquals(expectedLabel, severity.label());
    }

    @ParameterizedTest(name = "{0} -> NORMAL")
    @ValueSource(ints = {-1, 4, 99})
    void unknownValueFallsBackToNormal(int value) {
        assertEquals(Severity.NORMAL, Severity.fromValue(value));
    }
}
