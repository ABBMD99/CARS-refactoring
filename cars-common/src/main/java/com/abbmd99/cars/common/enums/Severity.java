package com.abbmd99.cars.common.enums;

public enum Severity {
    NORMAL(0, "Normal"),
    MILD(1, "Mild"),
    MODERATE(2, "Moderate"),
    SEVERE(3, "Severe");

    private final int severity;
    private final String label;

    Severity(int severity, String label) {
        this.severity = severity;
        this.label = label;
    }

    public int getValue() {
        return this.severity;
    }

    public String label() {
        return label;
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
