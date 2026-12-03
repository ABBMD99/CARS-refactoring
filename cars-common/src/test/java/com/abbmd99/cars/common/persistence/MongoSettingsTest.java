package com.abbmd99.cars.common.persistence;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MongoSettingsTest {

    @Test
    void usesDefaultWhenVariableIsMissingOrBlank() {
        assertEquals("mongodb://localhost:27017", MongoSettings.resolveUri(Map.of()));
        assertEquals("mongodb://localhost:27017", MongoSettings.resolveUri(Map.of("CARS_MONGODB_URI", " ")));
    }

    @Test
    void usesVariableWhenSet() {
        assertEquals("mongodb://db:27017", MongoSettings.resolveUri(Map.of("CARS_MONGODB_URI", " mongodb://db:27017 ")));
    }
}
