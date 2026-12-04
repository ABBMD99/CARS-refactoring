package com.abbmd99.cars.api;

import com.abbmd99.cars.api.http.ApiServer;
import com.abbmd99.cars.api.service.AccidentReportService;
import com.abbmd99.cars.api.store.mongo.MongoAccidentStore;
import com.abbmd99.cars.api.store.mongo.MongoHospitalStore;
import com.abbmd99.cars.api.validation.AccidentRequestValidator;
import com.abbmd99.cars.common.persistence.MongoSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Clock;
import java.util.Map;

public class ApiMain {

    public static final int DEFAULT_PORT = 8080;

    private static final java.util.logging.Logger MONGO_DRIVER_LOG = java.util.logging.Logger.getLogger("org.mongodb.driver");

    public static void main(String[] args) throws IOException {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tT %4$-7s %3$s - %5$s%6$s%n");
        MONGO_DRIVER_LOG.setLevel(java.util.logging.Level.WARNING);

        MongoClient client = MongoClients.create(MongoSettings.resolveUri(System.getenv()));
        MongoDatabase database = client.getDatabase(MongoSettings.DATABASE);
        AccidentReportService service = new AccidentReportService(
                new MongoAccidentStore(database.getCollection(MongoSettings.ACCIDENTS)),
                new MongoHospitalStore(database.getCollection(MongoSettings.HOSPITALS)),
                new AccidentRequestValidator(),
                Clock.systemUTC());

        ApiServer server = new ApiServer(new InetSocketAddress("0.0.0.0", port(System.getenv())), service);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
            client.close();
        }, "cars-api-shutdown"));
        server.start();
    }

    static int port(Map<String, String> environment) {
        String raw = environment.get("CARS_API_PORT");
        try {
            return raw == null || raw.isBlank() ? DEFAULT_PORT : Integer.parseInt(raw.trim());
        } catch (NumberFormatException invalid) {
            return DEFAULT_PORT;
        }
    }
}
