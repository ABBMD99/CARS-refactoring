package com.abbmd99.cars.api.service;

import com.abbmd99.cars.api.dto.AccidentRequest;
import com.abbmd99.cars.api.dto.Responses.AccidentCreated;
import com.abbmd99.cars.api.dto.Responses.AccidentStatus;
import com.abbmd99.cars.api.dto.Responses.HospitalPatients;
import com.abbmd99.cars.api.store.InMemoryStores;
import com.abbmd99.cars.api.validation.AccidentRequestValidator;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccidentReportServiceTest {

    private final InMemoryStores.Accidents accidents = new InMemoryStores.Accidents();
    private final InMemoryStores.Hospitals hospitals = new InMemoryStores.Hospitals();
    private final Clock fixedClock = Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC);
    private final AccidentReportService service =
            new AccidentReportService(accidents, hospitals, new AccidentRequestValidator(), fixedClock);

    @Test
    void submitStoresAPendingReportForTheRequestedHospital() {
        AccidentCreated created = service.submit(
                new AccidentRequest(" Amina ", 2, "female", List.of("head", "CHEST"), "Car crash"));

        assertEquals("HOSPITAL3", created.requestedHospital(), "severity 2 requests HOSPITAL3");
        assertFalse(created.processed());
        Accident stored = accidents.findById(created.id()).orElseThrow();
        assertEquals("Amina", stored.getPatientName());
        assertEquals(Sex.FEMALE, stored.getSex());
        assertEquals(List.of("HEAD", "CHEST"), stored.getInjuries());
        assertEquals(1_700_000_000_000L, stored.getTime());
        assertFalse(stored.isProcessed());
    }

    @Test
    void invalidReportIsNotStored() {
        InvalidRequestException error = assertThrows(InvalidRequestException.class,
                () -> service.submit(new AccidentRequest("", 9, null, null, null)));

        assertEquals(2, error.errors().size());
    }

    @Test
    void statusHasNoAssignedHospitalBeforeProcessing() {
        String id = service.submit(new AccidentRequest("Amina", 1, null, null, null)).id();

        AccidentStatus status = service.status(id).orElseThrow();

        assertFalse(status.processed());
        assertNull(status.assignedHospital(), "the requested hospital is not a destination");
    }

    @Test
    void statusShowsTheHospitalAssignedByTheServer() {
        String id = service.submit(new AccidentRequest("Amina", 1, null, null, null)).id();
        accidents.markProcessed(id, HospitalName.HOSPITAL3);

        AccidentStatus status = service.status(id).orElseThrow();

        assertTrue(status.processed());
        assertEquals("HOSPITAL3", status.assignedHospital());
    }

    @Test
    void unknownAccidentGivesNothing() {
        assertTrue(service.status("does-not-exist").isEmpty());
    }

    @Test
    void listsThePatientsOfAHospital() {
        Accident patient = new Accident("Amina", true, List.of("HEAD"), 5L, "d", HospitalName.HOSPITAL3, Sex.FEMALE, 3);
        hospitals.with(new Hospital(3, 1, 100, HospitalName.HOSPITAL3, List.of(patient)));

        HospitalPatients result = service.patients("hospital3").orElseThrow();

        assertEquals("HOSPITAL3", result.hospital());
        assertEquals(1, result.numPatients());
        assertEquals("Severe", result.patients().get(0).severity());
    }

    @Test
    void unknownOrMissingHospitalGivesNothing() {
        assertTrue(service.patients("HOSPITAL42").isEmpty());
        assertTrue(service.patients("HOSPITAL1").isEmpty());
    }
}
