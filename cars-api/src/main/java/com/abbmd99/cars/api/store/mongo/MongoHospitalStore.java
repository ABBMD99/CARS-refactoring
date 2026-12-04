package com.abbmd99.cars.api.store.mongo;

import com.abbmd99.cars.api.store.HospitalStore;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoHospitalStore implements HospitalStore {

    private final MongoCollection<Document> hospitals;

    public MongoHospitalStore(MongoCollection<Document> hospitals) {
        this.hospitals = hospitals;
    }

    @Override
    public Optional<Hospital> findByName(HospitalName name) {
        return Optional.ofNullable(HospitalDocumentMapper.fromDocument(
                hospitals.find(eq(HospitalDocumentMapper.HOSPITAL_NAME, name.name())).first()));
    }
}
