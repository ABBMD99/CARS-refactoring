package com.abbmd99.cars.server.repository.mongo;

import com.abbmd99.cars.common.persistence.MongoSettings;
import com.abbmd99.cars.server.support.MongoContainers;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
class MongoIndexesIT {

    @Container
    static final MongoDBContainer MONGO = MongoContainers.mongo();

    static MongoClient client;
    MongoDatabase database;

    @BeforeAll
    static void connect() {
        client = MongoClients.create(MONGO.getReplicaSetUrl());
    }

    @AfterAll
    static void disconnect() {
        client.close();
    }

    @BeforeEach
    void freshDatabase() {
        database = client.getDatabase("it_" + UUID.randomUUID().toString().replace("-", ""));
    }

    private List<String> indexNames(String collection) {
        List<String> names = new ArrayList<>();
        database.getCollection(collection).listIndexes().forEach(index -> names.add(index.getString("name")));
        return names;
    }

    @Test
    void createsIndexUsedByThePendingAccidentQuery() {
        MongoIndexes.ensure(database);

        assertTrue(indexNames(MongoSettings.ACCIDENTS).contains("isProcessed_1"));
    }

    @Test
    void hospitalNameAndIdAreUnique() {
        MongoIndexes.ensure(database);
        MongoCollection<Document> hospitals = database.getCollection(MongoSettings.HOSPITALS);
        hospitals.insertOne(new Document("id", 1).append("hospitalName", "HOSPITAL1"));

        assertThrows(MongoWriteException.class,
                () -> hospitals.insertOne(new Document("id", 2).append("hospitalName", "HOSPITAL1")));
        assertThrows(MongoWriteException.class,
                () -> hospitals.insertOne(new Document("id", 1).append("hospitalName", "HOSPITAL2")));
    }

    @Test
    void canBeCalledAtEveryStart() {
        MongoIndexes.ensure(database);

        assertDoesNotThrow(() -> MongoIndexes.ensure(database));
    }
}
