package com.abbmd99.cars.common.enums;

/**
 * Severity levels for accident reports.
 */
public enum Severity {
    NORMAL(0),
    MILD(1),
    MODERATE(2),
    SEVERE(3);

    private final int severity;

    Severity(int severity) {
        this.severity = severity;
    }

    public int getValue() {
        return this.severity;
    }

    public static Severity fromValue(int value) {
        for (Severity s : values()) {
            if (s.severity == value) {
                return s;
            }
        }
        return NORMAL;
    }
}
