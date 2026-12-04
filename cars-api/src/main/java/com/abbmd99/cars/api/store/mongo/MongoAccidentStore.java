package com.abbmd99.cars.api.store.mongo;

import com.abbmd99.cars.api.store.AccidentStore;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoAccidentStore implements AccidentStore {

    private final MongoCollection<Document> accidents;

    public MongoAccidentStore(MongoCollection<Document> accidents) {
        this.accidents = accidents;
    }

    @Override
    public String insert(Accident accident) {
        Document document = AccidentDocumentMapper.toDocument(accident);
        accidents.insertOne(document);
        String id = document.getObjectId(AccidentDocumentMapper.ID).toHexString();
        accident.setId(id);
        return id;
    }

    @Override
    public Optional<Accident> findById(String id) {
        if (id == null || !ObjectId.isValid(id)) {
            return Optional.empty();
        }
        return Optional.ofNullable(AccidentDocumentMapper.fromDocument(
                accidents.find(eq(AccidentDocumentMapper.ID, new ObjectId(id))).first()));
    }
}
