package com.abbmd99.cars.server.repository.mongo;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.abbmd99.cars.server.repository.AccidentRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

/**
 * MongoDB implementation of {@link AccidentRepository}.
 * Adapts the driver's {@link MongoCollection} API to the interface the server expects.
 */
public class MongoAccidentRepository implements AccidentRepository {

    private final MongoCollection<Document> collection;

    public MongoAccidentRepository(MongoCollection<Document> collection) {
        this.collection = collection;
    }

    @Override
    public List<Accident> findUnprocessed() {
        List<Accident> pending = new ArrayList<>();
        // try-with-resources releases the server-side cursor even if mapping fails
        try (MongoCursor<Document> cursor = collection.find(eq(AccidentDocumentMapper.IS_PROCESSED, false)).iterator()) {
            while (cursor.hasNext()) {
                Accident accident = AccidentDocumentMapper.fromDocument(cursor.next());
                if (accident != null && !accident.isProcessed()) {
                    pending.add(accident);
                }
            }
        }
        return pending;
    }

    @Override
    public void save(Accident accident) {
        Document document = AccidentDocumentMapper.toDocument(accident);
        if (accident.getId() != null) {
            try {
                collection.replaceOne(eq(AccidentDocumentMapper.ID, new ObjectId(accident.getId())), document);
                return;
            } catch (IllegalArgumentException notAnObjectId) {
                // fall through to the legacy lookup by patient name
            }
        }
        collection.replaceOne(eq(AccidentDocumentMapper.PATIENT_NAME, accident.getPatientName()), document);
    }
}
