package com.abbmd99.cars.server.service;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.Duration;

public class AccidentMonitor implements Runnable {

    private static final Logger LOG = System.getLogger(AccidentMonitor.class.getName());

    private final Runnable cycle;
    private final Duration interval;
    private volatile boolean running = true;

    public AccidentMonitor(Runnable cycle, Duration interval) {
        this.cycle = cycle;
        this.interval = interval;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(interval.toMillis());
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                break;
            }
            if (!running) {
                break;
            }
            try {
                cycle.run();
            } catch (RuntimeException failure) {
                LOG.log(Level.ERROR, "Error during accident check cycle: " + failure.getMessage(), failure);
            }
        }
    }

    public void stop() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }
}
