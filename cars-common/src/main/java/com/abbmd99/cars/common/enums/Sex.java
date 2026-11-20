package com.abbmd99.cars.common.enums;

/**
 * Patient sex identification.
 */
public enum Sex {
    MALE,
    FEMALE,
    OTHER,
    ATTACK_HELICOPTER,
    TEACUP,
    TAKAGI_SAN;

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
