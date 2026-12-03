package com.abbmd99.cars.server;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.server.config.ServerConfig;
import com.abbmd99.cars.server.repository.AccidentRepository;
import com.abbmd99.cars.server.repository.HospitalRepository;
import com.abbmd99.cars.server.repository.mongo.MongoAccidentRepository;
import com.abbmd99.cars.server.repository.mongo.MongoHospitalRepository;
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

/**
 * Entry point of the CARS routing server.
 *
 * This class is the composition root: the only place that knows the concrete classes.
 * It reads the configuration, creates the MongoDB client and the repositories, wires them
 * into the service and starts the monitoring loop. All the logic lives in other classes.
 */
public class Main {

    private static final String DATABASE = "CARS";
    private static final String ACCIDENTS = "Accidents";
    private static final String HOSPITALS = "Hospitals";

    public static void main(String[] args) {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tT %4$-7s %3$s - %5$s%6$s%n");
        Logger log = System.getLogger(Main.class.getName());

        ServerConfig config = ServerConfig.fromEnvironment(System.getenv());
        log.log(Level.INFO, "Starting CARS Server (MongoDB: {0}, poll interval: {1} ms)",
                config.mongoUri(), config.pollInterval().toMillis());

        try (MongoClient client = MongoClients.create(config.mongoUri())) {
            MongoDatabase database = client.getDatabase(DATABASE);
            HospitalRepository hospitals = new MongoHospitalRepository(database.getCollection(HOSPITALS));
            AccidentRepository accidents = new MongoAccidentRepository(database.getCollection(ACCIDENTS));

            if (new HospitalSeeder().seedIfEmpty(hospitals)) {
                log.log(Level.INFO, "Hospitals seeded.");
            }

            AccidentProcessor processor = new AccidentProcessor(accidents, hospitals, new HospitalSelector());
            AccidentMonitor monitor = new AccidentMonitor(processor::processPending, config.pollInterval());
            stopGracefullyOnShutdown(monitor, Thread.currentThread());

            log.log(Level.INFO, "CARS Server started. Monitoring accidents...");
            monitor.run();
        } catch (RuntimeException fatal) {
            log.log(Level.ERROR, "Fatal error in CARS Server: " + fatal.getMessage(), fatal);
        }
        log.log(Level.INFO, "CARS Server stopped.");
    }

    /** On Ctrl+C or 'docker stop', end the loop and let try-with-resources close the client. */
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

    /**
     * Former static entry point, kept only so the original characterization tests keep running
     * unchanged against the new design. Use {@link AccidentProcessor} instead.
     */
    @Deprecated(forRemoval = true)
    public static void processAccident(Accident accident,
                                       MongoCollection<Document> hospitalCollection,
                                       MongoCollection<Document> accidentsCollection) {
        new AccidentProcessor(new MongoAccidentRepository(accidentsCollection),
                new MongoHospitalRepository(hospitalCollection),
                new HospitalSelector()).process(accident);
    }
}
