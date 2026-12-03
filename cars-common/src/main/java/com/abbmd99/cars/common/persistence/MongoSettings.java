package com.abbmd99.cars.common.persistence;

import java.util.Map;

/**
 * Names shared by every application that reads or writes the CARS database.
 * Before this class, the URI lookup and the database/collection names were copied in each module.
 */
public final class MongoSettings {

    public static final String URI_ENV_VARIABLE = "CARS_MONGODB_URI";
    public static final String DEFAULT_URI = "mongodb://localhost:27017";
    public static final String DATABASE = "CARS";
    public static final String ACCIDENTS = "Accidents";
    public static final String HOSPITALS = "Hospitals";

    private MongoSettings() {
    }

    /** The connection string from {@value #URI_ENV_VARIABLE}, or {@value #DEFAULT_URI} when it is not set. */
    public static String resolveUri(Map<String, String> environment) {
        String uri = environment.get(URI_ENV_VARIABLE);
        return uri == null || uri.isBlank() ? DEFAULT_URI : uri.trim();
    }
}
