package com.abbmd99.cars.api;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiMainTest {

    @Test
    void portComesFromTheEnvironmentWithADefault() {
        assertEquals(8080, ApiMain.port(Map.of()));
        assertEquals(9090, ApiMain.port(Map.of("CARS_API_PORT", "9090")));
        assertEquals(8080, ApiMain.port(Map.of("CARS_API_PORT", "not-a-port")));
    }
}
