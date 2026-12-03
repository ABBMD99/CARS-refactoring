package com.abbmd99.cars.client.repository.mongo;

import com.abbmd99.cars.client.repository.AccidentReportRepository;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoAccidentReportRepository implements AccidentReportRepository {

    private final MongoCollection<Document> accidents;

    public MongoAccidentReportRepository(MongoCollection<Document> accidents) {
        this.accidents = accidents;
    }

    @Override
    public String submit(Accident accident) {
        Document document = AccidentDocumentMapper.toDocument(accident);
        accidents.insertOne(document);
        String id = document.getObjectId(AccidentDocumentMapper.ID).toHexString();
        accident.setId(id);
        return id;
    }

    @Override
    public Optional<HospitalName> findAssignedHospital(String accidentId) {
        if (accidentId == null || !ObjectId.isValid(accidentId)) {
            return Optional.empty();
        }
        Document found = accidents.find(eq(AccidentDocumentMapper.ID, new ObjectId(accidentId))).first();
        return Optional.ofNullable(AccidentDocumentMapper.fromDocument(found))
                .filter(Accident::isProcessed)
                .map(Accident::getHospitalName);
    }
}
