package com.abbmd99.cars.client.report;

import com.abbmd99.cars.client.util.Body;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccidentReportFactoryTest {

    private final AccidentReportFactory factory = new AccidentReportFactory();

    @ParameterizedTest(name = "severity {0} -> {1}")
    @CsvSource({"0, HOSPITAL6", "1, HOSPITAL1", "2, HOSPITAL3", "3, HOSPITAL5", "7, HOSPITAL6"})
    void severitySelectsRequestedHospital(int severity, HospitalName expected) {
        assertEquals(expected, AccidentReportFactory.requestedHospitalFor(severity));
    }

    @ParameterizedTest(name = "male={0}, female={1} -> {2}")
    @CsvSource({"true, false, MALE", "false, true, FEMALE", "false, false, OTHER", "true, true, MALE"})
    void sexComesFromTheToggles(boolean male, boolean female, Sex expected) {
        assertEquals(expected, AccidentReportFactory.sexFrom(male, female));
    }

    @Test
    void injuriesAreListedInReportOrder() {
        Set<Body> selected = EnumSet.of(Body.WAIST, Body.RIGHTLEG, Body.LEFTLEG, Body.CHEST, Body.LEFTARM, Body.HEAD);

        assertEquals(List.of("HEAD", "LEFT_ARM", "CHEST", "LEFT_LEG", "RIGHT_LEG", "TORSO"),
                AccidentReportFactory.injuriesFrom(selected));
    }

    @Test
    void rightArmIsRecorded() {
        assertEquals(List.of("RIGHT_ARM"), AccidentReportFactory.injuriesFrom(EnumSet.of(Body.RIGHTARM)));
    }

    @Test
    void everyBodyPartOfTheMapCanBeReported() {
        assertEquals(Body.values().length, AccidentReportFactory.injuriesFrom(EnumSet.allOf(Body.class)).size());
    }

    @Test
    void noSelectionGivesNoInjuries() {
        assertTrue(AccidentReportFactory.injuriesFrom(EnumSet.noneOf(Body.class)).isEmpty());
    }

    @Test
    void createBuildsAPendingAccidentFromTheForm() {
        Accident accident = factory.create("Amina", "Fell from a bike", 2, false, true,
                EnumSet.of(Body.HEAD), 1_700_000_000_000L);

        assertEquals("Amina", accident.getPatientName());
        assertEquals("Fell from a bike", accident.getDescription());
        assertEquals(2, accident.getSeverity());
        assertEquals(HospitalName.HOSPITAL3, accident.getHospitalName());
        assertEquals(Sex.FEMALE, accident.getSex());
        assertEquals(List.of("HEAD"), accident.getInjuries());
        assertEquals(1_700_000_000_000L, accident.getTime());
        assertFalse(accident.isProcessed());
    }
}
