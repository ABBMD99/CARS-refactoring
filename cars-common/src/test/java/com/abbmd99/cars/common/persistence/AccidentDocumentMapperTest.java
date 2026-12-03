package com.abbmd99.cars.common.persistence;

import com.abbmd99.cars.common.model.Accident;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization of the Accident <-> MongoDB document format.
 * The three applications share this format through the database, so it must not change by accident.
 */
class AccidentDocumentMapperTest {

    private static Accident sampleAccident() {
        return new Accident("Amina", false, List.of("HEAD", "CHEST"), 1_700_000_000_000L,
                "Fell from a bike", HospitalName.HOSPITAL3, Sex.FEMALE, 2);
    }

    @Test
    void writesFieldsInExpectedOrder() {
        Document document = AccidentDocumentMapper.toDocument(sampleAccident());

        assertEquals(List.of("patientName", "isProcessed", "injuries", "time", "description",
                "hospitalName", "sex", "severity"), List.copyOf(document.keySet()));
        assertEquals("Amina", document.getString("patientName"));
        assertEquals(false, document.getBoolean("isProcessed"));
        assertEquals(List.of("HEAD", "CHEST"), document.get("injuries"));
        assertEquals(1_700_000_000_000L, document.getLong("time"));
        assertEquals("Fell from a bike", document.getString("description"));
        assertEquals("HOSPITAL3", document.getString("hospitalName"));
        assertEquals("FEMALE", document.getString("sex"));
        assertEquals(2, document.getInteger("severity"));
    }

    @Test
    void omitsIdWhenNull() {
        assertFalse(AccidentDocumentMapper.toDocument(sampleAccident()).containsKey("_id"));
    }

    @Test
    void writesObjectIdForHexId() {
        Accident accident = sampleAccident();
        ObjectId id = new ObjectId();
        accident.setId(id.toHexString());

        assertEquals(id, AccidentDocumentMapper.toDocument(accident).get("_id"));
    }

    @Test
    void keepsStringIdWhenNotHex() {
        Accident accident = sampleAccident();
        accident.setId("not-an-object-id");

        assertEquals("not-an-object-id", AccidentDocumentMapper.toDocument(accident).get("_id"));
    }

    @Test
    void roundTripPreservesAllFields() {
        Accident original = sampleAccident();
        original.setId(new ObjectId().toHexString());

        Accident copy = AccidentDocumentMapper.fromDocument(AccidentDocumentMapper.toDocument(original));

        assertEquals(original.getId(), copy.getId());
        assertEquals(original.getPatientName(), copy.getPatientName());
        assertEquals(original.isProcessed(), copy.isProcessed());
        assertEquals(original.getInjuries(), copy.getInjuries());
        assertEquals(original.getTime(), copy.getTime());
        assertEquals(original.getDescription(), copy.getDescription());
        assertEquals(original.getHospitalName(), copy.getHospitalName());
        assertEquals(original.getSex(), copy.getSex());
        assertEquals(original.getSeverity(), copy.getSeverity());
    }

    @Test
    void missingFieldsGetDefaults() {
        long before = System.currentTimeMillis();
        Accident accident = AccidentDocumentMapper.fromDocument(new Document());
        long after = System.currentTimeMillis();

        assertNull(accident.getId());
        assertNull(accident.getPatientName());
        assertFalse(accident.isProcessed());
        assertTrue(accident.getInjuries().isEmpty());
        assertTrue(accident.getTime() >= before && accident.getTime() <= after,
                "a missing time is silently replaced by 'now'");
        assertNull(accident.getHospitalName());
        assertNull(accident.getSex());
        assertEquals(0, accident.getSeverity());
    }

    @Test
    void unknownHospitalNameBecomesNullAndUnknownSexBecomesOther() {
        Accident accident = AccidentDocumentMapper.fromDocument(new Document("hospitalName", "HOSPITAL99").append("sex", "robot"));

        assertNull(accident.getHospitalName());
        assertEquals(Sex.OTHER, accident.getSex());
    }

    @Test
    void nullDocumentGivesNull() {
        assertNull(AccidentDocumentMapper.fromDocument(null));
    }

    /*
     * Current behavior worth reporting: the mapper reads "time" with getLong(), which casts to Long.
     * A document whose time is stored as an Integer or a Double (for example a document typed by
     * hand in the Mongo shell, where numbers are doubles) makes the mapper throw, and the fallback
     * branch for "other numbers" in the mapper can never be reached.
     */
    @Test
    void integerTimeCurrentlyThrowsClassCastException() {
        Document document = new Document("time", 42);

        assertThrows(ClassCastException.class, () -> AccidentDocumentMapper.fromDocument(document));
    }

    @Test
    void doubleSeverityCurrentlyThrowsClassCastException() {
        Document document = new Document("time", 1L).append("severity", 2.0);

        assertThrows(ClassCastException.class, () -> AccidentDocumentMapper.fromDocument(document));
    }
}
