package com.abbmd99.cars.common.enums;

public enum Sex {
    MALE,
    FEMALE,
    OTHER;

    public static Sex fromString(String value) {
        if (value == null) {
            return OTHER;
        }
        try {
            return Sex.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }
}
