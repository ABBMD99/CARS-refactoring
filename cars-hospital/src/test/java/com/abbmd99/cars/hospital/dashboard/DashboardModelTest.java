package com.abbmd99.cars.hospital.dashboard;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardModelTest {

    private static Accident patient(String name, int severity) {
        return new Accident(name, true, List.of("HEAD"), 1L, "desc", HospitalName.HOSPITAL5, Sex.MALE, severity);
    }

    private static Hospital hospitalWith(Accident... patients) {
        return new Hospital(5, patients.length, 100, HospitalName.HOSPITAL5, new ArrayList<>(List.of(patients)));
    }

    @Test
    void countsPatientsInTotalAndBySeverity() {
        DashboardModel model = new DashboardModel(hospitalWith(
                patient("A", 0), patient("B", 1), patient("C", 2), patient("D", 2), patient("E", 3)));

        assertEquals(new DashboardStatistics(5, 1, 2, 1), model.statistics());
    }

    @Test
    void ignoresEntriesWithoutAName() {
        DashboardModel model = new DashboardModel(hospitalWith(patient(null, 3), patient("B", 1)));

        assertEquals(new DashboardStatistics(1, 1, 0, 0), model.statistics());
        assertEquals(List.of("B"), model.patientNames());
    }

    @Test
    void noHospitalGivesAnEmptyDashboard() {
        DashboardModel model = new DashboardModel(null);

        assertEquals(new DashboardStatistics(0, 0, 0, 0), model.statistics());
        assertTrue(model.patientNames().isEmpty());
    }

    @Test
    void patientsWhoShareANameAreBothListed() {
        DashboardModel model = new DashboardModel(hospitalWith(patient("Amina", 1), patient("Amina", 3)));

        assertEquals(2, model.statistics().total());
        assertEquals(List.of("Amina", "Amina"), model.patientNames());
    }

    @Test
    void eachPatientCanBeOpenedFromItsPositionInTheList() {
        DashboardModel model = new DashboardModel(hospitalWith(patient("Amina", 1), patient("Amina", 3)));

        assertEquals(1, model.patientAt(0).orElseThrow().getSeverity());
        assertEquals(3, model.patientAt(1).orElseThrow().getSeverity());
        assertTrue(model.patientAt(2).isEmpty());
        assertTrue(model.patientAt(-1).isEmpty(), "-1 is what JavaFX returns when nothing is selected");
    }

    @Test
    void patientsKeepTheirArrivalOrder() {
        DashboardModel model = new DashboardModel(hospitalWith(patient("Youssef", 2), patient("Amina", 1)));

        assertEquals(List.of("Youssef", "Amina"), model.patientNames());
    }
}
