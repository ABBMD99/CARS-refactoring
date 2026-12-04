package com.abbmd99.cars.server;

import com.abbmd99.cars.common.persistence.MongoSettings;
import com.abbmd99.cars.server.config.ServerConfig;
import com.abbmd99.cars.server.repository.HospitalRepository;
import com.abbmd99.cars.server.repository.mongo.MongoAccidentRepository;
import com.abbmd99.cars.server.repository.mongo.MongoAdmissionRepository;
import com.abbmd99.cars.server.repository.mongo.MongoHospitalRepository;
import com.abbmd99.cars.server.repository.mongo.MongoIndexes;
import com.abbmd99.cars.server.routing.HospitalSelector;
import com.abbmd99.cars.server.seed.HospitalSeeder;
import com.abbmd99.cars.server.service.AccidentMonitor;
import com.abbmd99.cars.server.service.AccidentProcessor;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;

public class Main {
    private static final java.util.logging.Logger MONGO_DRIVER_LOG = java.util.logging.Logger.getLogger("org.mongodb.driver");

    public static void main(String[] args) {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tT %4$-7s %3$s - %5$s%6$s%n");
        MONGO_DRIVER_LOG.setLevel(java.util.logging.Level.WARNING);
        Logger log = System.getLogger(Main.class.getName());

        ServerConfig config = ServerConfig.fromEnvironment(System.getenv());
        log.log(Level.INFO, "Starting CARS Server (MongoDB: {0}, poll interval: {1} ms)",
                config.mongoUri(), config.pollInterval().toMillis());

        try (MongoClient client = MongoClients.create(config.mongoUri())) {
            MongoDatabase database = client.getDatabase(MongoSettings.DATABASE);
            MongoIndexes.ensure(database);

            HospitalRepository hospitals = new MongoHospitalRepository(database.getCollection(MongoSettings.HOSPITALS));
            if (new HospitalSeeder().seedIfEmpty(hospitals)) {
                log.log(Level.INFO, "Hospitals seeded.");
            }

            AccidentProcessor processor = createProcessor(client, database);
            AccidentMonitor monitor = new AccidentMonitor(processor::processPending, config.pollInterval());
            stopGracefullyOnShutdown(monitor, Thread.currentThread());

            log.log(Level.INFO, "CARS Server started. Monitoring accidents...");
            monitor.run();
        } catch (RuntimeException fatal) {
            log.log(Level.ERROR, "Fatal error in CARS Server: " + fatal.getMessage(), fatal);
        }
        log.log(Level.INFO, "CARS Server stopped.");
    }

    static AccidentProcessor createProcessor(MongoClient client, MongoDatabase database) {
        MongoCollection<Document> hospitalCollection = database.getCollection(MongoSettings.HOSPITALS);
        MongoCollection<Document> accidentCollection = database.getCollection(MongoSettings.ACCIDENTS);
        return new AccidentProcessor(
                new MongoAccidentRepository(accidentCollection),
                new MongoHospitalRepository(hospitalCollection),
                new MongoAdmissionRepository(client, hospitalCollection, accidentCollection),
                new HospitalSelector());
    }

    private static void stopGracefullyOnShutdown(AccidentMonitor monitor, Thread mainThread) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            monitor.stop();
            mainThread.interrupt();
            try {
                mainThread.join(5_000);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "cars-shutdown"));
    }
}
