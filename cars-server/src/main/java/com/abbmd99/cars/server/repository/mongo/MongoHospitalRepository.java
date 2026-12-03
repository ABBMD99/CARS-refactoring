package com.abbmd99.cars.server.repository.mongo;

import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.abbmd99.cars.server.repository.HospitalRepository;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Sorts.ascending;

/** MongoDB implementation of {@link HospitalRepository}. */
public class MongoHospitalRepository implements HospitalRepository {

    private final MongoCollection<Document> collection;

    public MongoHospitalRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    @Override
    public long count() {
        return collection.countDocuments();
    }

    @Override
    public List<Hospital> findAll() {
        List<Hospital> hospitals = new ArrayList<>();
        // An explicit sort: without it MongoDB does not guarantee any order,
        // and the order is the routing priority.
        for (Document document : collection.find().sort(ascending(HospitalDocumentMapper.ID))) {
            Hospital hospital = HospitalDocumentMapper.fromDocument(document);
            if (hospital != null) {
                hospitals.add(hospital);
            }
        }
        return hospitals;
    }

    @Override
    public void save(Hospital hospital) {
        collection.replaceOne(eq(HospitalDocumentMapper.ID, hospital.getId()), HospitalDocumentMapper.toDocument(hospital));
    }

    @Override
    public void insertAll(List<Hospital> hospitals) {
        if (hospitals.isEmpty()) {
            return;
        }
        List<Document> documents = hospitals.stream().map(HospitalDocumentMapper::toDocument).toList();
        collection.insertMany(documents); // one round trip instead of one insert per hospital
    }
}
