package com.abbmd99.cars.server;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

/**
 * CARS Central Routing Server.
 * Upgraded to Java 17 and MongoDB 4.x Driver Sync.
 */
public class Main {

    private static volatile boolean running = true;

    public static void main(String[] args) {
        System.out.println("Starting CARS Server...");
        String mongoUri = resolveMongoUri();

        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoDatabase database = mongoClient.getDatabase("CARS");
            MongoCollection<Document> accidentsCollection = database.getCollection("Accidents");
            MongoCollection<Document> hospitalsCollection = database.getCollection("Hospitals");

            seedHospitalsIfEmpty(hospitalsCollection);

            System.out.println("CARS Server started successfully. Monitoring accidents...");
            runMonitoringLoop(accidentsCollection, hospitalsCollection);
        } catch (Exception ex) {
            System.err.println("Fatal error in CARS Server: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private static String resolveMongoUri() {
        String mongoUri = System.getenv("CARS_MONGODB_URI");
        if (mongoUri == null || mongoUri.trim().isEmpty()) {
            System.out.println("CARS_MONGODB_URI not set. Using default: mongodb://localhost:27017");
            return "mongodb://localhost:27017";
        }
        return mongoUri;
    }

    private static void seedHospitalsIfEmpty(MongoCollection<Document> hospitalsCollection) {
        if (hospitalsCollection.countDocuments() == 0) {
            System.out.println("Seeding initial hospital data...");
            hospitalsCollection.insertOne(new Hospital(1, 99, 100, HospitalName.HOSPITAL1, Collections.emptyList()).toDocument());
            hospitalsCollection.insertOne(new Hospital(2, 100, 100, HospitalName.HOSPITAL2, Collections.emptyList()).toDocument());
            hospitalsCollection.insertOne(new Hospital(3, 0, 100, HospitalName.HOSPITAL3, Collections.emptyList()).toDocument());
            hospitalsCollection.insertOne(new Hospital(4, 0, 100, HospitalName.HOSPITAL4, Collections.emptyList()).toDocument());
            hospitalsCollection.insertOne(new Hospital(5, 0, 100, HospitalName.HOSPITAL5, Collections.emptyList()).toDocument());
            hospitalsCollection.insertOne(new Hospital(6, 0, 100, HospitalName.HOSPITAL6, Collections.emptyList()).toDocument());
            System.out.println("Hospitals seeded.");
        }
    }

    /**
     * Non-recursive monitoring loop to avoid StackOverflowError.
     */
    public static void runMonitoringLoop(MongoCollection<Document> accidentsCollection,
                                         MongoCollection<Document> hospitalsCollection) {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }

            try {
                checkAndProcessAccidents(accidentsCollection, hospitalsCollection);
            } catch (Exception ex) {
                System.err.println("Error during accident check cycle: " + ex.getMessage());
            }
        }
    }

    public static void checkAndProcessAccidents(MongoCollection<Document> accidentsCollection,
                                               MongoCollection<Document> hospitalsCollection) {
        // Query unprocessed accidents
        try (MongoCursor<Document> cursor = accidentsCollection.find(eq("isProcessed", false)).iterator()) {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                Accident accident = Accident.fromDocument(doc);
                if (accident != null && !accident.isProcessed()) {
                    processAccident(accident, hospitalsCollection, accidentsCollection);
                }
            }
        }
    }

    public static void processAccident(Accident accident,
                                       MongoCollection<Document> hospitalCollection,
                                       MongoCollection<Document> accidentsCollection) {
        System.out.println("Processing Accident for patient: " + accident.getPatientName());

        List<Hospital> hospitals = new ArrayList<>();
        for (Document doc : hospitalCollection.find()) {
            Hospital h = Hospital.fromDocument(doc);
            if (h != null) {
                hospitals.add(h);
            }
        }

        if (hospitals.isEmpty()) {
            System.err.println("No hospitals available in database.");
            return;
        }

        Hospital hospitalToUse = null;
        for (Hospital h : hospitals) {
            if (accident.getHospitalName() != null && accident.getHospitalName().equals(h.getHospitalName())) {
                hospitalToUse = h;
                break;
            }
        }

        // If target hospital is full or not found, find first available hospital
        if (hospitalToUse == null || hospitalToUse.isFull()) {
            for (Hospital h : hospitals) {
                if (!h.isFull()) {
                    hospitalToUse = h;
                    break;
                }
            }
        }

        if (hospitalToUse == null) {
            System.err.println("Warning: All hospitals are currently at full capacity! Assigning to fallback: " + hospitals.get(0).getHospitalName());
            hospitalToUse = hospitals.get(0);
        }

        System.out.println("Assigned patient '" + accident.getPatientName() + "' to " + hospitalToUse.getHospitalName());

        // Update accident
        accident.setHospitalName(hospitalToUse.getHospitalName());
        accident.setProcessed(true);

        // Update hospital patient count and accident record
        hospitalToUse.setNumPatients(hospitalToUse.getNumPatients() + 1);
        hospitalToUse.addAccident(accident);

        // Persist hospital update
        hospitalCollection.replaceOne(eq("id", hospitalToUse.getId()), hospitalToUse.toDocument());

        // Persist accident update
        if (accident.getId() != null) {
            try {
                accidentsCollection.replaceOne(eq("_id", new ObjectId(accident.getId())), accident.toDocument());
            } catch (IllegalArgumentException e) {
                accidentsCollection.replaceOne(eq("patientName", accident.getPatientName()), accident.toDocument());
            }
        } else {
            accidentsCollection.replaceOne(eq("patientName", accident.getPatientName()), accident.toDocument());
        }

        System.out.println("Accident processed successfully.");
    }

    public static void stopServer() {
        running = false;
    }
}
