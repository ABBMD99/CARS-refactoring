package com.abbmd99.cars.server;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.abbmd99.cars.common.persistence.MongoSettings;
import com.abbmd99.cars.server.repository.mongo.MongoHospitalRepository;
import com.abbmd99.cars.server.seed.HospitalSeeder;
import com.abbmd99.cars.server.service.AccidentProcessor;
import com.abbmd99.cars.server.support.MongoContainers;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.ValidationOptions;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.util.List;
import java.util.UUID;

import static com.mongodb.client.model.Filters.eq;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bug LB7: admitting a patient changes two documents (the hospital and the accident).
 * If the second write fails, the first one must not remain, otherwise the next cycle
 * processes the same accident again and the hospital counts the patient twice.
 *
 * To simulate a failure between the two writes, a validator on the Accidents collection
 * rejects any accident marked as processed (as a crash or an outage would).
 */
@Testcontainers(disabledWithoutDocker = true)
class AdmissionAtomicityIT {

    @Container
    static final MongoDBContainer MONGO = MongoContainers.mongo();

    static MongoClient client;

    MongoDatabase database;
    MongoCollection<Document> hospitals;
    MongoCollection<Document> accidents;

    @BeforeAll
    static void connect() {
        client = MongoClients.create(MONGO.getReplicaSetUrl());
    }

    @AfterAll
    static void disconnect() {
        client.close();
    }

    @BeforeEach
    void setUp() {
        database = client.getDatabase("it_" + UUID.randomUUID().toString().replace("-", ""));
        database.createCollection(MongoSettings.ACCIDENTS, new CreateCollectionOptions()
                .validationOptions(new ValidationOptions().validator(eq("isProcessed", false))));
        accidents = database.getCollection(MongoSettings.ACCIDENTS);
        hospitals = database.getCollection(MongoSettings.HOSPITALS);
        new HospitalSeeder().seedIfEmpty(new MongoHospitalRepository(hospitals));
    }

    private ObjectId submitReport(HospitalName requested) {
        Document document = AccidentDocumentMapper.toDocument(new Accident("Amina", false, List.of("HEAD"),
                System.currentTimeMillis(), "Car crash", requested, Sex.FEMALE, 2));
        accidents.insertOne(document);
        return document.getObjectId("_id");
    }

    private Document hospital3() {
        return hospitals.find(eq("hospitalName", "HOSPITAL3")).first();
    }

    private void endOfOutage() {
        database.runCommand(new Document("collMod", MongoSettings.ACCIDENTS).append("validator", new Document()));
    }

    @Test
    void hospitalIsUnchangedWhenTheAccidentCannotBeSaved() {
        ObjectId id = submitReport(HospitalName.HOSPITAL3);
        AccidentProcessor processor = Main.createProcessor(client, database);

        assertThrows(MongoException.class, processor::processPending);

        assertEquals(0, hospital3().getInteger("numPatients"),
                "the hospital must not count a patient whose accident was not saved");
        assertTrue(hospital3().getList("accidents", Document.class).isEmpty());
        assertFalse(accidents.find(eq("_id", id)).first().getBoolean("isProcessed"));
    }

    @Test
    void patientIsCountedOnceWhenProcessingSucceedsAfterAFailure() {
        submitReport(HospitalName.HOSPITAL3);
        AccidentProcessor processor = Main.createProcessor(client, database);
        assertThrows(MongoException.class, processor::processPending);

        endOfOutage();
        processor.processPending();

        assertEquals(1, hospital3().getInteger("numPatients"));
        assertEquals(1, hospital3().getList("accidents", Document.class).size());
    }
}
