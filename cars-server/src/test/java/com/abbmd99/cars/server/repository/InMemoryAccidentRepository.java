package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;
import org.bson.types.ObjectId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Test double: accident storage in memory, keeping copies like a real database. */
public class InMemoryAccidentRepository implements AccidentRepository {

    private final Map<String, Accident> accidentsById = new LinkedHashMap<>();

    /** Test helper playing the role of the reporting client: stores a new accident, returns its id. */
    public String store(Accident accident) {
        String id = new ObjectId().toHexString();
        Accident stored = copy(accident);
        stored.setId(id);
        accidentsById.put(id, stored);
        return id;
    }

    /** Test helper: reads back what is stored. */
    public Optional<Accident> load(String id) {
        return Optional.ofNullable(accidentsById.get(id)).map(InMemoryAccidentRepository::copy);
    }

    @Override
    public List<Accident> findUnprocessed() {
        return accidentsById.values().stream()
                .filter(accident -> !accident.isProcessed())
                .map(InMemoryAccidentRepository::copy)
                .toList();
    }

    @Override
    public void save(Accident accident) {
        if (accident.getId() != null && accidentsById.containsKey(accident.getId())) {
            accidentsById.put(accident.getId(), copy(accident));
            return;
        }
        // same fallback as the MongoDB implementation: replace the first accident with that patient name
        accidentsById.entrySet().stream()
                .filter(entry -> entry.getValue().getPatientName() != null
                        && entry.getValue().getPatientName().equals(accident.getPatientName()))
                .findFirst()
                .ifPresent(entry -> {
                    Accident replacement = copy(accident);
                    replacement.setId(entry.getKey());
                    entry.setValue(replacement);
                });
    }

    static Accident copy(Accident source) {
        Accident copy = new Accident(source.getPatientName(), source.isProcessed(), source.getInjuries(),
                source.getTime(), source.getDescription(), source.getHospitalName(), source.getSex(),
                source.getSeverity());
        copy.setId(source.getId());
        return copy;
    }
}
