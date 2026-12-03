package com.abbmd99.cars.server.service;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.Duration;

/**
 * Runs a processing cycle at a fixed interval until it is stopped.
 *
 * A failing cycle is logged and the loop continues, so one bad document or a short database
 * outage does not stop the server. A plain loop is used (the original implementation called
 * itself recursively and eventually overflowed the stack).
 */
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
