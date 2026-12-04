package com.abbmd99.cars.common.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SexTest {

    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @CsvSource({"MALE, MALE", "female, FEMALE", "' Male ', MALE", "other, OTHER"})
    void parsesIgnoringCaseAndSpaces(String raw, Sex expected) {
        assertEquals(expected, Sex.fromString(raw));
    }

    @Test
    void nullBecomesOther() {
        assertEquals(Sex.OTHER, Sex.fromString(null));
    }

    @Test
    void unknownBecomesOther() {
        assertEquals(Sex.OTHER, Sex.fromString("robot"));
    }

    @Test
    void onlyMeaningfulValuesExist() {
        assertEquals(List.of(Sex.MALE, Sex.FEMALE, Sex.OTHER), List.of(Sex.values()));
    }

    @Test
    void documentsStoredWithARemovedValueAreReadAsOther() {
        assertEquals(Sex.OTHER, Sex.fromString("ATTACK_HELICOPTER"));
    }
}
