package com.abbmd99.cars.hospital.repository.mongo;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.abbmd99.cars.hospital.repository.HospitalDashboardRepository;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoHospitalDashboardRepository implements HospitalDashboardRepository {

    private final MongoCollection<Document> hospitals;

    public MongoHospitalDashboardRepository(MongoCollection<Document> hospitals) {
        this.hospitals = hospitals;
    }

    @Override
    public Optional<Hospital> findByName(HospitalName name) {
        if (name == null) {
            return Optional.empty();
        }
        Document found = hospitals.find(eq(HospitalDocumentMapper.HOSPITAL_NAME, name.name())).first();
        return Optional.ofNullable(HospitalDocumentMapper.fromDocument(found));
    }
}
