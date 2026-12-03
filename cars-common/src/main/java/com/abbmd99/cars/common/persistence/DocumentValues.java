package com.abbmd99.cars.common.persistence;

import org.bson.Document;

/**
 * Tolerant readers for numeric fields. MongoDB documents can hold the same number as an
 * Integer, a Long or a Double depending on who wrote them (the Java driver, the Mongo shell,
 * another tool), so any {@link Number} is accepted.
 */
final class DocumentValues {

    private DocumentValues() {
    }

    static Long longOrNull(Document document, String key) {
        return document.get(key) instanceof Number number ? number.longValue() : null;
    }

    static Integer intOrNull(Document document, String key) {
        return document.get(key) instanceof Number number ? number.intValue() : null;
    }
}
