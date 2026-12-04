package com.abbmd99.cars.common.triage;

import com.abbmd99.cars.common.enums.HospitalName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TriagePolicyTest {

    @ParameterizedTest(name = "severity {0} -> {1}")
    @CsvSource({"0, HOSPITAL6", "1, HOSPITAL1", "2, HOSPITAL3", "3, HOSPITAL5", "7, HOSPITAL6", "-1, HOSPITAL6"})
    void severitySelectsRequestedHospital(int severity, HospitalName expected) {
        assertEquals(expected, TriagePolicy.requestedHospitalFor(severity));
    }
}
