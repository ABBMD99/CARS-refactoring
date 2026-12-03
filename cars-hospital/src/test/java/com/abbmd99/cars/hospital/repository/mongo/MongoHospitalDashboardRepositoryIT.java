package com.abbmd99.cars.hospital.repository.mongo;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
class MongoHospitalDashboardRepositoryIT {

    @Container
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0").withReplicaSet();

    static MongoClient client;
    MongoCollection<Document> hospitals;
    MongoHospitalDashboardRepository repository;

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
        hospitals = client.getDatabase("it_" + UUID.randomUUID().toString().replace("-", "")).getCollection("Hospitals");
        repository = new MongoHospitalDashboardRepository(hospitals);
    }

    @Test
    void findsTheHospitalAndItsPatientsByName() {
        Accident patient = new Accident("Amina", true, List.of("HEAD"), 1L, "d", HospitalName.HOSPITAL5, Sex.FEMALE, 2);
        hospitals.insertOne(HospitalDocumentMapper.toDocument(new Hospital(1, 0, 100, HospitalName.HOSPITAL1, List.of())));
        hospitals.insertOne(HospitalDocumentMapper.toDocument(new Hospital(5, 1, 100, HospitalName.HOSPITAL5, List.of(patient))));

        Hospital found = repository.findByName(HospitalName.HOSPITAL5).orElseThrow();

        assertEquals(5, found.getId());
        assertEquals("Amina", found.getAccidents().get(0).getPatientName());
    }

    @Test
    void missingHospitalGivesNothing() {
        assertTrue(repository.findByName(HospitalName.HOSPITAL2).isEmpty());
        assertTrue(repository.findByName(null).isEmpty());
    }
}
