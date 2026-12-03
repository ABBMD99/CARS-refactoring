package com.abbmd99.cars.server;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import org.bson.BsonDocument;
import org.bson.BsonInt32;
import org.bson.BsonObjectId;
import org.bson.BsonString;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Answers.RETURNS_SELF;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Characterization tests: they record how the server routes a patient today,
 * before the routing code is restructured. They describe current behavior, not
 * necessarily desired behavior.
 */
class HospitalRoutingTest {

    private final MongoCollection<Document> accidents = mock();

    // ---------- which hospital is chosen ----------

    @Test
    void assignsPreferredHospitalWhenBothHospitalsHaveSpace() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(1, HospitalName.HOSPITAL1, 0, 10),
                hospital(3, HospitalName.HOSPITAL3, 0, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL3);

        Main.processAccident(accident, hospitals, accidents);

        assertTrue(accident.isProcessed());
        assertEquals(HospitalName.HOSPITAL3, accident.getHospitalName());
    }

    @Test
    void assignsFirstHospitalWithSpaceWhenPreferredIsFull() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(1, HospitalName.HOSPITAL1, 10, 10),
                hospital(2, HospitalName.HOSPITAL2, 5, 10),
                hospital(3, HospitalName.HOSPITAL3, 10, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL3);

        Main.processAccident(accident, hospitals, accidents);

        assertEquals(HospitalName.HOSPITAL2, accident.getHospitalName());
    }

    @Test
    void assignsFirstHospitalWithSpaceWhenPreferredIsMissing() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(1, HospitalName.HOSPITAL1, 10, 10),
                hospital(2, HospitalName.HOSPITAL2, 0, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL6);

        Main.processAccident(accident, hospitals, accidents);

        assertEquals(HospitalName.HOSPITAL2, accident.getHospitalName());
    }

    @Test
    void assignsFirstHospitalWithSpaceWhenNoPreferenceIsGiven() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(1, HospitalName.HOSPITAL1, 10, 10),
                hospital(2, HospitalName.HOSPITAL2, 0, 10));
        Accident accident = accidentRequesting(null);

        Main.processAccident(accident, hospitals, accidents);

        assertEquals(HospitalName.HOSPITAL2, accident.getHospitalName());
    }

    @Test
    void treatsHospitalJustBelowCapacityAsAvailable() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(2, HospitalName.HOSPITAL2, 0, 100),
                hospital(1, HospitalName.HOSPITAL1, 99, 100));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL1);

        Main.processAccident(accident, hospitals, accidents);

        assertEquals(HospitalName.HOSPITAL1, accident.getHospitalName());
    }

    @Test
    void keepsPreferredHospitalWhenEveryHospitalIsFull() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(1, HospitalName.HOSPITAL1, 10, 10),
                hospital(3, HospitalName.HOSPITAL3, 10, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL3);

        Main.processAccident(accident, hospitals, accidents);

        assertEquals(HospitalName.HOSPITAL3, accident.getHospitalName());
        assertEquals(11, savedHospital(hospitals).getInteger("numPatients"));
    }

    @Test
    void assignsFirstHospitalWhenAllAreFullAndPreferredIsMissing() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(1, HospitalName.HOSPITAL1, 10, 10),
                hospital(2, HospitalName.HOSPITAL2, 10, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL5);

        Main.processAccident(accident, hospitals, accidents);

        assertEquals(HospitalName.HOSPITAL1, accident.getHospitalName());
    }

    @Test
    void leavesAccidentUntouchedWhenNoHospitalsExist() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning();
        Accident accident = accidentRequesting(HospitalName.HOSPITAL3);

        Main.processAccident(accident, hospitals, accidents);

        assertFalse(accident.isProcessed());
        assertEquals(HospitalName.HOSPITAL3, accident.getHospitalName());
        verify(hospitals, never()).replaceOne(any(Bson.class), any(Document.class));
        verifyNoInteractions(accidents);
    }

    // ---------- what is written to the database ----------

    @Test
    void incrementsPatientCountAndEmbedsAccident() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(3, HospitalName.HOSPITAL3, 4, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL3);

        Main.processAccident(accident, hospitals, accidents);

        ArgumentCaptor<Bson> filter = ArgumentCaptor.forClass(Bson.class);
        ArgumentCaptor<Document> saved = ArgumentCaptor.forClass(Document.class);
        verify(hospitals).replaceOne(filter.capture(), saved.capture());
        assertEquals(new BsonDocument("id", new BsonInt32(3)), asBson(filter.getValue()));
        assertEquals(5, saved.getValue().getInteger("numPatients"));
        List<?> embedded = saved.getValue().get("accidents", List.class);
        assertEquals(1, embedded.size());
        assertEquals("Test Patient", ((Document) embedded.get(0)).getString("patientName"));
    }

    @Test
    void persistsAccidentAsProcessed() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(3, HospitalName.HOSPITAL3, 0, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL3);
        ObjectId id = new ObjectId();
        accident.setId(id.toHexString());

        Main.processAccident(accident, hospitals, accidents);

        ArgumentCaptor<Bson> filter = ArgumentCaptor.forClass(Bson.class);
        ArgumentCaptor<Document> saved = ArgumentCaptor.forClass(Document.class);
        verify(accidents).replaceOne(filter.capture(), saved.capture());
        assertEquals(new BsonDocument("_id", new BsonObjectId(id)), asBson(filter.getValue()));
        assertTrue(saved.getValue().getBoolean("isProcessed"));
        assertEquals("HOSPITAL3", saved.getValue().getString("hospitalName"));
    }

    @Test
    void replacesAccidentByPatientNameWhenItHasNoId() {
        MongoCollection<Document> hospitals = hospitalsCollectionReturning(
                hospital(3, HospitalName.HOSPITAL3, 0, 10));
        Accident accident = accidentRequesting(HospitalName.HOSPITAL3);
        assertNull(accident.getId());

        Main.processAccident(accident, hospitals, accidents);

        ArgumentCaptor<Bson> filter = ArgumentCaptor.forClass(Bson.class);
        verify(accidents).replaceOne(filter.capture(), any(Document.class));
        assertEquals(new BsonDocument("patientName", new BsonString("Test Patient")), asBson(filter.getValue()));
    }

    // ---------- helpers ----------

    private static Hospital hospital(int id, HospitalName name, int patients, int capacity) {
        return new Hospital(id, patients, capacity, name, List.of());
    }

    private static Accident accidentRequesting(HospitalName requested) {
        Accident accident = new Accident();
        accident.setPatientName("Test Patient");
        accident.setHospitalName(requested);
        return accident;
    }

    /**
     * A mocked Hospitals collection whose find() yields the given hospitals in order.
     * RETURNS_SELF lets chained calls such as find().sort(...) return the same result set.
     */
    @SuppressWarnings("unchecked")
    private static MongoCollection<Document> hospitalsCollectionReturning(Hospital... hospitals) {
        List<Document> documents = Arrays.stream(hospitals).map(HospitalDocumentMapper::toDocument).toList();
        MongoCollection<Document> collection = mock();
        FindIterable<Document> results = mock(FindIterable.class, RETURNS_SELF);
        when(collection.find()).thenReturn(results);
        when(results.iterator()).thenAnswer(invocation -> cursorOver(documents));
        return collection;
    }

    private static MongoCursor<Document> cursorOver(List<Document> documents) {
        Iterator<Document> iterator = documents.iterator();
        MongoCursor<Document> cursor = mock();
        when(cursor.hasNext()).thenAnswer(invocation -> iterator.hasNext());
        when(cursor.next()).thenAnswer(invocation -> iterator.next());
        return cursor;
    }

    private static Document savedHospital(MongoCollection<Document> hospitals) {
        ArgumentCaptor<Document> saved = ArgumentCaptor.forClass(Document.class);
        verify(hospitals).replaceOne(any(Bson.class), saved.capture());
        return saved.getValue();
    }

    private static BsonDocument asBson(Bson filter) {
        return filter.toBsonDocument(BsonDocument.class, MongoClientSettings.getDefaultCodecRegistry());
    }
}
