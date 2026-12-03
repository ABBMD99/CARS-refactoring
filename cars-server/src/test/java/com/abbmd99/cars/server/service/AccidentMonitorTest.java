package com.abbmd99.cars.server.service;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccidentMonitorTest {

    @Test
    void continuesAfterFailedCycle() {
        AtomicInteger cycles = new AtomicInteger();
        AtomicReference<AccidentMonitor> monitor = new AtomicReference<>();
        monitor.set(new AccidentMonitor(() -> {
            int cycle = cycles.incrementAndGet();
            if (cycle == 1) {
                throw new IllegalStateException("database temporarily unavailable");
            }
            monitor.get().stop();
        }, Duration.ZERO));

        monitor.get().run();

        assertEquals(2, cycles.get(), "the failure of cycle 1 did not stop the loop");
        assertFalse(monitor.get().isRunning());
    }

    @Test
    void stopsWhenRequested() {
        AtomicInteger cycles = new AtomicInteger();
        AtomicReference<AccidentMonitor> monitor = new AtomicReference<>();
        monitor.set(new AccidentMonitor(() -> {
            cycles.incrementAndGet();
            monitor.get().stop();
        }, Duration.ZERO));

        monitor.get().run();

        assertEquals(1, cycles.get());
    }

    @Test
    void stopsWhenThreadIsInterrupted() {
        AtomicInteger cycles = new AtomicInteger();
        AccidentMonitor monitor = new AccidentMonitor(cycles::incrementAndGet, Duration.ofSeconds(10));

        Thread.currentThread().interrupt();
        monitor.run();

        assertTrue(Thread.interrupted(), "the interrupt flag is preserved (and cleared here)");
        assertEquals(0, cycles.get());
    }
}
