package com.abbmd99.cars.common.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import java.util.Arrays;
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

    /** Bug LB3: the torso was labelled "right_leg", the label of another body part. */
    @Test
    void torsoLabelIsTorso() {
        assertEquals("torso", Injuries.TORSO.getInjury());
    }

    @Test
    void everyInjuryHasItsOwnLabel() {
        long distinctLabels = Arrays.stream(Injuries.values()).map(Injuries::getInjury).distinct().count();

        assertEquals(Injuries.values().length, distinctLabels);
    }
}
