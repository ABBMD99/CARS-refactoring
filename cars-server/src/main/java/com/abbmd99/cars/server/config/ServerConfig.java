package com.abbmd99.cars.server.config;

import com.abbmd99.cars.common.persistence.MongoSettings;

import java.time.Duration;
import java.util.Map;

public record ServerConfig(String mongoUri, Duration pollInterval) {

    public static final String DEFAULT_MONGO_URI = MongoSettings.DEFAULT_URI;
    public static final Duration DEFAULT_POLL_INTERVAL = Duration.ofMillis(3000);

    public static ServerConfig fromEnvironment(Map<String, String> environment) {
        return new ServerConfig(MongoSettings.resolveUri(environment),
                pollIntervalOf(environment.get("CARS_POLL_INTERVAL_MS")));
    }

    private static Duration pollIntervalOf(String rawInterval) {
        if (rawInterval == null || rawInterval.isBlank()) {
            return DEFAULT_POLL_INTERVAL;
        }
        try {
            long millis = Long.parseLong(rawInterval.trim());
            return millis >= 0 ? Duration.ofMillis(millis) : DEFAULT_POLL_INTERVAL;
        } catch (NumberFormatException notANumber) {
            return DEFAULT_POLL_INTERVAL;
        }
    }
}
