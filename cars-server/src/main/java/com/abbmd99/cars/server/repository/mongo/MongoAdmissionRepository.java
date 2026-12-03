package com.abbmd99.cars.server.repository.mongo;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.abbmd99.cars.common.persistence.HospitalDocumentMapper;
import com.abbmd99.cars.server.repository.AdmissionRepository;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Objects;

import static com.mongodb.client.model.Filters.eq;

/**
 * Admission inside a multi-document transaction: the hospital update and the accident update
 * are committed together, or rolled back together if anything fails.
 *
 * MongoDB transactions require a replica set (a single-node replica set is enough;
 * see docker-compose.yml).
 */
public class MongoAdmissionRepository implements AdmissionRepository {

    private final MongoClient client;
    private final MongoCollection<Document> hospitals;
    private final MongoCollection<Document> accidents;

    public MongoAdmissionRepository(MongoClient client,
                                    MongoCollection<Document> hospitals,
                                    MongoCollection<Document> accidents) {
        this.client = client;
        this.hospitals = hospitals;
        this.accidents = accidents;
    }

    @Override
    public void admit(Accident processedAccident, Hospital updatedHospital) {
        // Accidents always come from the database, so they always have an id. The former
        // fallback "replace by patient name" could overwrite another patient's record.
        ObjectId accidentId = new ObjectId(Objects.requireNonNull(processedAccident.getId(), "accident id"));

        try (ClientSession session = client.startSession()) {
            session.withTransaction(() -> {
                hospitals.replaceOne(session,
                        eq(HospitalDocumentMapper.ID, updatedHospital.getId()),
                        HospitalDocumentMapper.toDocument(updatedHospital));
                accidents.replaceOne(session,
                        eq(AccidentDocumentMapper.ID, accidentId),
                        AccidentDocumentMapper.toDocument(processedAccident));
                return null;
            });
        }
    }
}
