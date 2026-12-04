package com.abbmd99.cars.api;

import com.abbmd99.cars.api.http.ApiServer;
import com.abbmd99.cars.api.service.AccidentReportService;
import com.abbmd99.cars.api.store.mongo.MongoAccidentStore;
import com.abbmd99.cars.api.store.mongo.MongoHospitalStore;
import com.abbmd99.cars.api.validation.AccidentRequestValidator;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers(disabledWithoutDocker = true)
class ApiIT {

    @Container
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0").withReplicaSet();

    static MongoClient client;
    final HttpClient http = HttpClient.newHttpClient();
    MongoCollection<Document> accidents;
    ApiServer server;

    @BeforeAll
    static void connect() {
        client = MongoClients.create(MONGO.getReplicaSetUrl());
    }

    @AfterAll
    static void disconnect() {
        client.close();
    }

    @BeforeEach
    void startApi() throws Exception {
        MongoDatabase database = client.getDatabase("it_" + UUID.randomUUID().toString().replace("-", ""));
        accidents = database.getCollection("Accidents");
        MongoCollection<Document> hospitals = database.getCollection("Hospitals");
        hospitals.insertOne(HospitalDocumentMapper.toDocument(new Hospital(3, 0, 100, HospitalName.HOSPITAL3, List.of())));
        server = new ApiServer(new InetSocketAddress("127.0.0.1", 0), new AccidentReportService(
                new MongoAccidentStore(accidents), new MongoHospitalStore(hospitals),
                new AccidentRequestValidator(), Clock.systemUTC()));
        server.start();
    }

    @AfterEach
    void stopApi() {
        server.stop();
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + server.port() + path);
    }

    @Test
    void reportSubmittedThroughTheApiIsStoredAndCanBeFollowed() throws Exception {
        HttpResponse<String> created = http.send(HttpRequest.newBuilder(uri("/accidents"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(
                                "{\"patientName\":\"Amina\",\"severity\":2,\"injuries\":[\"HEAD\"]}")).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, created.statusCode());
        Matcher id = Pattern.compile("\"id\":\"([0-9a-f]{24})\"").matcher(created.body());
        assertTrue(id.find());

        Document stored = accidents.find(eq("_id", new ObjectId(id.group(1)))).first();
        assertEquals("Amina", stored.getString("patientName"));
        assertEquals("HOSPITAL3", stored.getString("hospitalName"));
        assertFalse(stored.getBoolean("isProcessed"));

        accidents.updateOne(eq("_id", new ObjectId(id.group(1))), combine(set("isProcessed", true)));
        HttpResponse<String> status = http.send(HttpRequest.newBuilder(uri("/accidents/" + id.group(1))).build(),
                HttpResponse.BodyHandlers.ofString());
        assertTrue(status.body().contains("\"processed\":true,\"assignedHospital\":\"HOSPITAL3\""), status.body());
    }

    @Test
    void hospitalPatientsComeFromTheDatabase() throws Exception {
        HttpResponse<String> response = http.send(HttpRequest.newBuilder(uri("/hospitals/HOSPITAL3/patients")).build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"maxOccupancy\":100"), response.body());
    }
}
