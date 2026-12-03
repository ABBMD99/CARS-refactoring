package com.abbmd99.cars.server.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerConfigTest {

    @Test
    void usesDefaultsWhenNothingIsSet() {
        ServerConfig config = ServerConfig.fromEnvironment(Map.of());

        assertEquals("mongodb://localhost:27017", config.mongoUri());
        assertEquals(Duration.ofMillis(3000), config.pollInterval());
    }

    @Test
    void readsUriAndIntervalFromEnvironment() {
        ServerConfig config = ServerConfig.fromEnvironment(Map.of(
                "CARS_MONGODB_URI", "mongodb://mongo:27017/?replicaSet=rs0",
                "CARS_POLL_INTERVAL_MS", "500"));

        assertEquals("mongodb://mongo:27017/?replicaSet=rs0", config.mongoUri());
        assertEquals(Duration.ofMillis(500), config.pollInterval());
    }

    @Test
    void blankUriFallsBackToDefault() {
        assertEquals(ServerConfig.DEFAULT_MONGO_URI,
                ServerConfig.fromEnvironment(Map.of("CARS_MONGODB_URI", "  ")).mongoUri());
    }

    @Test
    void invalidOrNegativeIntervalKeepsDefault() {
        assertEquals(ServerConfig.DEFAULT_POLL_INTERVAL,
                ServerConfig.fromEnvironment(Map.of("CARS_POLL_INTERVAL_MS", "soon")).pollInterval());
        assertEquals(ServerConfig.DEFAULT_POLL_INTERVAL,
                ServerConfig.fromEnvironment(Map.of("CARS_POLL_INTERVAL_MS", "-5")).pollInterval());
    }
}
