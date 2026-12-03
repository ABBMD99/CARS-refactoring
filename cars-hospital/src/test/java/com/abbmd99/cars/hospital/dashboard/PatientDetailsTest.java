package com.abbmd99.cars.hospital.dashboard;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientDetailsTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"0, Normal", "1, Mild", "2, Moderate", "3, Severe", "9, Normal"})
    void severityTextForStoredValue(int stored, String expected) {
        assertEquals(expected, PatientDetails.severityText(stored));
    }

    @Test
    void timeIsShownInUsCentralTime() {
        assertEquals("2023-11-14 16:13:20,000", PatientDetails.timeText(1_700_000_000_000L));
    }

    @Test
    void injuriesAreSeparatedWithoutATrailingSeparator() {
        assertEquals("HEAD, CHEST", PatientDetails.injuriesText(List.of("HEAD", "CHEST")));
        assertEquals("HEAD", PatientDetails.injuriesText(List.of("HEAD")));
        assertEquals("", PatientDetails.injuriesText(null));
    }
}
