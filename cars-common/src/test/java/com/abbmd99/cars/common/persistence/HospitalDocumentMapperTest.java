package com.abbmd99.cars.common.persistence;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import org.bson.Document;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Characterization of the Hospital <-> MongoDB document format. */
class HospitalDocumentMapperTest {

    private static Accident patient(String name) {
        return new Accident(name, true, List.of("HEAD"), 1L, "d", HospitalName.HOSPITAL3, Sex.MALE, 1);
    }

    @Test
    void writesFieldsInExpectedOrder() {
        Document document = HospitalDocumentMapper.toDocument(new Hospital(3, 7, 100, HospitalName.HOSPITAL3, List.of()));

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

        List<?> embedded = HospitalDocumentMapper.toDocument(hospital).get("accidents", List.class);

        assertEquals(1, embedded.size());
        assertEquals("Amina", ((Document) embedded.get(0)).getString("patientName"));
    }

    @Test
    void roundTripPreservesAllFields() {
        Hospital original = new Hospital(3, 1, 100, HospitalName.HOSPITAL3, List.of(patient("Amina")));

        Hospital copy = HospitalDocumentMapper.fromDocument(HospitalDocumentMapper.toDocument(original));

        assertEquals(3, copy.getId());
        assertEquals(1, copy.getNumPatients());
        assertEquals(100, copy.getMaxOccupancy());
        assertEquals(HospitalName.HOSPITAL3, copy.getHospitalName());
        assertEquals(1, copy.getAccidents().size());
        assertEquals("Amina", copy.getAccidents().get(0).getPatientName());
    }

    @Test
    void missingMaxOccupancyDefaultsTo100() {
        assertEquals(100, HospitalDocumentMapper.fromDocument(new Document()).getMaxOccupancy());
    }

    @Test
    void missingCountsDefaultToZero() {
        Hospital hospital = HospitalDocumentMapper.fromDocument(new Document());

        assertEquals(0, hospital.getId());
        assertEquals(0, hospital.getNumPatients());
        assertNull(hospital.getHospitalName());
        assertTrue(hospital.getAccidents().isEmpty());
    }

    @Test
    void ignoresNonDocumentAccidentEntries() {
        Document document = new Document("accidents", List.of("junk", AccidentDocumentMapper.toDocument(patient("Amina")), 42));

        assertEquals(1, HospitalDocumentMapper.fromDocument(document).getAccidents().size());
    }

    @Test
    void nullDocumentGivesNull() {
        assertNull(HospitalDocumentMapper.fromDocument(null));
    }

    /** Bug LB8: numbers typed in the Mongo shell are stored as doubles; they must be accepted. */
    @Test
    void numbersStoredAsDoublesAreAccepted() {
        Document document = new Document("id", 3.0).append("numPatients", 7.0).append("maxOccupancy", 100.0);

        Hospital hospital = HospitalDocumentMapper.fromDocument(document);

        assertEquals(3, hospital.getId());
        assertEquals(7, hospital.getNumPatients());
        assertEquals(100, hospital.getMaxOccupancy());
    }
}
