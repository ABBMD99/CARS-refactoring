package com.abbmd99.cars.client.report;

import com.abbmd99.cars.client.util.Body;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.triage.TriagePolicy;

import java.util.List;
import java.util.Set;

public class AccidentReportFactory {
    private static final List<Body> REPORT_ORDER =
            List.of(Body.HEAD, Body.LEFTARM, Body.RIGHTARM, Body.CHEST, Body.LEFTLEG, Body.RIGHTLEG, Body.WAIST);

    public Accident create(String patientName, String description, int severityLevel,
                           boolean maleSelected, boolean femaleSelected,
                           Set<Body> selectedParts, long time) {
        return new Accident(patientName, false, injuriesFrom(selectedParts), time, description,
                TriagePolicy.requestedHospitalFor(severityLevel), sexFrom(maleSelected, femaleSelected), severityLevel);
    }

    public static Sex sexFrom(boolean maleSelected, boolean femaleSelected) {
        if (maleSelected) {
            return Sex.MALE;
        }
        return femaleSelected ? Sex.FEMALE : Sex.OTHER;
    }

    public static List<String> injuriesFrom(Set<Body> selectedParts) {
        return REPORT_ORDER.stream()
                .filter(selectedParts::contains)
                .map(part -> part.injury().name())
                .toList();
    }
}
