package com.abbmd99.cars.server.repository.mongo;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.abbmd99.cars.common.persistence.MongoSettings;
import com.abbmd99.cars.server.repository.AccidentRepository;
import com.abbmd99.cars.server.repository.AccidentRepositoryContract;
import com.abbmd99.cars.server.repository.AdmissionRepositoryContract;
import com.abbmd99.cars.server.repository.HospitalRepository;
import com.abbmd99.cars.server.repository.HospitalRepositoryContract;
import com.abbmd99.cars.server.support.MongoContainers;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.util.UUID;

import static com.mongodb.client.model.Filters.eq;

/**
 * Integration tests: the same repository contracts, run against a real MongoDB started in Docker.
 * Each test uses its own database, so tests never see each other's data.
 * Skipped automatically when Docker is not available.
 */
@Testcontainers(disabledWithoutDocker = true)
class MongoRepositoriesIT {

    @Container
    static final MongoDBContainer MONGO = MongoContainers.mongo();

    static MongoClient client;

    @BeforeAll
    static void connect() {
        client = MongoClients.create(MONGO.getReplicaSetUrl());
    }

    @AfterAll
    static void disconnect() {
        client.close();
    }

    static MongoDatabase freshDatabase() {
        return client.getDatabase("it_" + UUID.randomUUID().toString().replace("-", ""));
    }

    static String insertLikeTheClient(MongoCollection<Document> collection, Accident accident) {
        Document document = AccidentDocumentMapper.toDocument(accident);
        collection.insertOne(document); // the driver adds the generated _id to the document
        return document.getObjectId("_id").toHexString();
    }

    @Nested
    class Hospitals extends HospitalRepositoryContract {
        @Override
        protected HospitalRepository createEmptyRepository() {
            return new MongoHospitalRepository(freshDatabase().getCollection(MongoSettings.HOSPITALS));
        }
    }

    @Nested
    class Accidents extends AccidentRepositoryContract {
        private MongoCollection<Document> collection;

        @Override
        protected AccidentRepository createEmptyRepository() {
            collection = freshDatabase().getCollection(MongoSettings.ACCIDENTS);
            return new MongoAccidentRepository(collection);
        }

        @Override
        protected String store(Accident accident) {
            return insertLikeTheClient(collection, accident);
        }
    }

    @Nested
    class Admissions extends AdmissionRepositoryContract {
        private MongoCollection<Document> accidentCollection;

        @Override
        protected void createEmptyRepositories() {
            MongoDatabase database = freshDatabase();
            accidentCollection = database.getCollection(MongoSettings.ACCIDENTS);
            MongoCollection<Document> hospitalCollection = database.getCollection(MongoSettings.HOSPITALS);
            accidents = new MongoAccidentRepository(accidentCollection);
            hospitals = new MongoHospitalRepository(hospitalCollection);
            admissions = new MongoAdmissionRepository(client, hospitalCollection, accidentCollection);
        }

        @Override
        protected String store(Accident accident) {
            return insertLikeTheClient(accidentCollection, accident);
        }

        @Override
        protected Accident load(String id) {
            return AccidentDocumentMapper.fromDocument(accidentCollection.find(eq("_id", new ObjectId(id))).first());
        }
    }
}
