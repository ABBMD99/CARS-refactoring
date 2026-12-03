package com.abbmd99.cars.client.repository.mongo;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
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
import java.util.Optional;
import java.util.UUID;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
class MongoAccidentReportRepositoryIT {

    @Container
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0").withReplicaSet();

    static MongoClient client;
    MongoCollection<Document> accidents;
    MongoAccidentReportRepository repository;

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
        accidents = client.getDatabase("it_" + UUID.randomUUID().toString().replace("-", "")).getCollection("Accidents");
        repository = new MongoAccidentReportRepository(accidents);
    }

    private static Accident report() {
        return new Accident("Amina", false, List.of("HEAD"), 1_700_000_000_000L, "Car crash",
                HospitalName.HOSPITAL1, Sex.FEMALE, 1);
    }

    private void serverAssigns(String id, HospitalName hospital) {
        accidents.updateOne(eq("_id", new ObjectId(id)),
                combine(set("isProcessed", true), set("hospitalName", hospital.name())));
    }

    @Test
    void submitStoresAPendingReportAndReturnsItsId() {
        Accident accident = report();

        String id = repository.submit(accident);

        assertEquals(id, accident.getId());
        Document stored = accidents.find(eq("_id", new ObjectId(id))).first();
        assertEquals("Amina", stored.getString("patientName"));
        assertFalse(stored.getBoolean("isProcessed"));
    }

    @Test
    void returnsTheAssignedHospitalOnceTheServerHasProcessedTheReport() {
        String id = repository.submit(report());
        serverAssigns(id, HospitalName.HOSPITAL3);

        assertEquals(Optional.of(HospitalName.HOSPITAL3), repository.findAssignedHospital(id));
    }

    @Test
    void currentlyReturnsTheRequestedHospitalBeforeProcessing() {
        String id = repository.submit(report());

        assertEquals(Optional.of(HospitalName.HOSPITAL1), repository.findAssignedHospital(id));
    }

    @Test
    void unknownOrInvalidIdGivesNothing() {
        assertTrue(repository.findAssignedHospital(new ObjectId().toHexString()).isEmpty());
        assertTrue(repository.findAssignedHospital("not-an-id").isEmpty());
        assertTrue(repository.findAssignedHospital(null).isEmpty());
    }
}
