package com.abbmd99.cars.common.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InjuriesTest {

    @ParameterizedTest(name = "{0} -> \"{1}\"")
    @CsvSource({
            "HEAD, head",
            "CHEST, chest",
            "LEFT_ARM, left_arm",
            "RIGHT_ARM, right_arm",
            "RIGHT_LEG, right_leg",
            "LEFT_LEG, left_leg"
    })
    void labelsMatchBodyParts(Injuries injury, String expectedLabel) {
        assertEquals(expectedLabel, injury.getInjury());
    }
}
