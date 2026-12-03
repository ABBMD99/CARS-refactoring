package com.abbmd99.cars.server.service;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.abbmd99.cars.server.repository.mongo.MongoAccidentRepository;
import com.abbmd99.cars.server.repository.mongo.MongoAdmissionRepository;
import com.abbmd99.cars.server.repository.mongo.MongoHospitalRepository;
import com.abbmd99.cars.server.routing.HospitalSelector;
import com.abbmd99.cars.server.seed.HospitalSeeder;
import com.abbmd99.cars.server.support.MongoContainers;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end test of the server workflow against a real MongoDB:
 * a document inserted the way the reporting client inserts it is routed by the server,
 * and both collections are checked afterwards.
 */
@Testcontainers(disabledWithoutDocker = true)
class AccidentProcessingIT {

    @Container
    static final MongoDBContainer MONGO = MongoContainers.mongo();

    static MongoClient client;

    MongoCollection<Document> accidentsCollection;
    MongoCollection<Document> hospitalsCollection;
    AccidentProcessor processor;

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
        MongoDatabase database = client.getDatabase("it_" + UUID.randomUUID().toString().replace("-", ""));
        accidentsCollection = database.getCollection("Accidents");
        hospitalsCollection = database.getCollection("Hospitals");
        MongoHospitalRepository hospitals = new MongoHospitalRepository(hospitalsCollection);
        new HospitalSeeder().seedIfEmpty(hospitals);
        processor = new AccidentProcessor(new MongoAccidentRepository(accidentsCollection), hospitals,
                new MongoAdmissionRepository(client, hospitalsCollection, accidentsCollection),
                new HospitalSelector());
    }

    /** Inserts a report exactly like the reporting client does; returns the generated id. */
    private ObjectId submitReport(String patient, HospitalName requested) {
        Document document = AccidentDocumentMapper.toDocument(new Accident(patient, false, List.of("HEAD", "CHEST"),
                System.currentTimeMillis(), "Car crash", requested, Sex.FEMALE, 1));
        accidentsCollection.insertOne(document);
        return document.getObjectId("_id");
    }

    private Document hospitalDocument(HospitalName name) {
        return hospitalsCollection.find(eq("hospitalName", name.name())).first();
    }

    @Test
    void routesReportAndUpdatesBothCollections() {
        ObjectId id = submitReport("Amina", HospitalName.HOSPITAL1);

        assertEquals(1, processor.processPending());

        Document accident = accidentsCollection.find(eq("_id", id)).first();
        assertTrue(accident.getBoolean("isProcessed"));
        assertEquals("HOSPITAL1", accident.getString("hospitalName"));

        Document hospital = hospitalDocument(HospitalName.HOSPITAL1);
        assertEquals(100, hospital.getInteger("numPatients"));
        List<?> embedded = hospital.get("accidents", List.class);
        assertEquals(1, embedded.size());
        assertEquals("Amina", ((Document) embedded.get(0)).getString("patientName"));
    }

    @Test
    void secondReportGoesToNextHospitalWithSpace() {
        submitReport("First", HospitalName.HOSPITAL1);
        processor.processPending();
        ObjectId second = submitReport("Second", HospitalName.HOSPITAL1);
        processor.processPending();

        assertEquals("HOSPITAL3", accidentsCollection.find(eq("_id", second)).first().getString("hospitalName"));
        assertEquals(1, hospitalDocument(HospitalName.HOSPITAL3).getInteger("numPatients"));
    }
}
