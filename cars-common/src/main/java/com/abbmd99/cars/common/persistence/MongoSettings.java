package com.abbmd99.cars.common.persistence;

import java.util.Map;

public final class MongoSettings {

    public static final String URI_ENV_VARIABLE = "CARS_MONGODB_URI";
    public static final String DEFAULT_URI = "mongodb://localhost:27017";
    public static final String DATABASE = "CARS";
    public static final String ACCIDENTS = "Accidents";
    public static final String HOSPITALS = "Hospitals";

    private MongoSettings() {
    }

    public static String resolveUri(Map<String, String> environment) {
        String uri = environment.get(URI_ENV_VARIABLE);
        return uri == null || uri.isBlank() ? DEFAULT_URI : uri.trim();
    }
}
