package com.abbmd99.cars.server.repository.mongo;

import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.abbmd99.cars.common.persistence.MongoSettings;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;

import static com.mongodb.client.model.Indexes.ascending;

public final class MongoIndexes {

    private MongoIndexes() {
    }

    public static void ensure(MongoDatabase database) {
        database.getCollection(MongoSettings.ACCIDENTS)
                .createIndex(ascending(AccidentDocumentMapper.IS_PROCESSED));

        IndexOptions unique = new IndexOptions().unique(true);
        database.getCollection(MongoSettings.HOSPITALS)
                .createIndex(ascending(HospitalDocumentMapper.ID), unique);
        database.getCollection(MongoSettings.HOSPITALS)
                .createIndex(ascending(HospitalDocumentMapper.HOSPITAL_NAME), unique);
    }
}
