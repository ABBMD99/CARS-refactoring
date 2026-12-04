package com.abbmd99.cars.common.persistence;

import com.abbmd99.cars.common.enums.HospitalName;
import org.bson.Document;

import java.util.Arrays;
import java.util.Optional;

final class DocumentValues {

    private DocumentValues() {
    }

    static Long longOrNull(Document document, String key) {
        return document.get(key) instanceof Number number ? number.longValue() : null;
    }

    static Integer intOrNull(Document document, String key) {
        return document.get(key) instanceof Number number ? number.intValue() : null;
    }

    static Optional<HospitalName> hospitalNameOf(Document document, String key) {
        String value = document.getString(key);
        return Arrays.stream(HospitalName.values())
                .filter(name -> name.name().equals(value))
                .findFirst();
    }
}
