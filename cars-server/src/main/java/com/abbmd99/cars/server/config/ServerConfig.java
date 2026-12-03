package com.abbmd99.cars.server.config;

import java.time.Duration;
import java.util.Map;

/**
 * Configuration of the routing server, read once at start-up from environment variables.
 *
 * <ul>
 *     <li>{@code CARS_MONGODB_URI} – MongoDB connection string (default {@value #DEFAULT_MONGO_URI})</li>
 *     <li>{@code CARS_POLL_INTERVAL_MS} – delay between two checks for new accidents (default 3000 ms)</li>
 * </ul>
 */
public record ServerConfig(String mongoUri, Duration pollInterval) {

    public static final String DEFAULT_MONGO_URI = "mongodb://localhost:27017";
    public static final Duration DEFAULT_POLL_INTERVAL = Duration.ofMillis(3000);

    public static ServerConfig fromEnvironment(Map<String, String> environment) {
        String uri = environment.get("CARS_MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            uri = DEFAULT_MONGO_URI;
        }

        Duration interval = DEFAULT_POLL_INTERVAL;
        String rawInterval = environment.get("CARS_POLL_INTERVAL_MS");
        if (rawInterval != null && !rawInterval.isBlank()) {
            try {
                long millis = Long.parseLong(rawInterval.trim());
                if (millis >= 0) {
                    interval = Duration.ofMillis(millis);
                }
            } catch (NumberFormatException ignored) {
                // keep the default; an invalid value must not stop the server
            }
        }
        return new ServerConfig(uri, interval);
    }
}
