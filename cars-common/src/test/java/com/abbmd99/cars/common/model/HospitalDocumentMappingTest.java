package com.abbmd99.cars.common.model;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import org.bson.Document;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Characterization of the Hospital <-> MongoDB document format. */
class HospitalDocumentMappingTest {

    private static Accident patient(String name) {
        return new Accident(name, true, List.of("HEAD"), 1L, "d", HospitalName.HOSPITAL3, Sex.MALE, 1);
    }

    @Test
    void writesFieldsInExpectedOrder() {
        Document document = new Hospital(3, 7, 100, HospitalName.HOSPITAL3, List.of()).toDocument();

        assertEquals(List.of("id", "numPatients", "maxOccupancy", "hospitalName", "accidents"),
                List.copyOf(document.keySet()));
        assertEquals(3, document.getInteger("id"));
        assertEquals(7, document.getInteger("numPatients"));
        assertEquals(100, document.getInteger("maxOccupancy"));
        assertEquals("HOSPITAL3", document.getString("hospitalName"));
        assertEquals(List.of(), document.get("accidents"));
    }

    @Test
    void embedsAccidentsAsDocuments() {
        Hospital hospital = new Hospital(3, 1, 100, HospitalName.HOSPITAL3, List.of(patient("Amina")));

        List<?> embedded = hospital.toDocument().get("accidents", List.class);

        assertEquals(1, embedded.size());
        assertEquals("Amina", ((Document) embedded.get(0)).getString("patientName"));
    }

    @Test
    void roundTripPreservesAllFields() {
        Hospital original = new Hospital(3, 1, 100, HospitalName.HOSPITAL3, List.of(patient("Amina")));

        Hospital copy = Hospital.fromDocument(original.toDocument());

        assertEquals(3, copy.getId());
        assertEquals(1, copy.getNumPatients());
        assertEquals(100, copy.getMaxOccupancy());
        assertEquals(HospitalName.HOSPITAL3, copy.getHospitalName());
        assertEquals(1, copy.getAccidents().size());
        assertEquals("Amina", copy.getAccidents().get(0).getPatientName());
    }

    @Test
    void missingMaxOccupancyDefaultsTo100() {
        assertEquals(100, Hospital.fromDocument(new Document()).getMaxOccupancy());
    }

    @Test
    void missingCountsDefaultToZero() {
        Hospital hospital = Hospital.fromDocument(new Document());

        assertEquals(0, hospital.getId());
        assertEquals(0, hospital.getNumPatients());
        assertNull(hospital.getHospitalName());
        assertTrue(hospital.getAccidents().isEmpty());
    }

    @Test
    void ignoresNonDocumentAccidentEntries() {
        Document document = new Document("accidents", List.of("junk", patient("Amina").toDocument(), 42));

        assertEquals(1, Hospital.fromDocument(document).getAccidents().size());
    }

    @Test
    void nullDocumentGivesNull() {
        assertNull(Hospital.fromDocument(null));
    }
}
