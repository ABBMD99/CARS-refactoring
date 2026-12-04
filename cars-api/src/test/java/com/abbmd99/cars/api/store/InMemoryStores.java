package com.abbmd99.cars.api.store;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import org.bson.types.ObjectId;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryStores {

    private InMemoryStores() {
    }

    public static class Accidents implements AccidentStore {
        private final Map<String, Accident> byId = new LinkedHashMap<>();

        @Override
        public String insert(Accident accident) {
            String id = new ObjectId().toHexString();
            accident.setId(id);
            byId.put(id, accident);
            return id;
        }

        @Override
        public Optional<Accident> findById(String id) {
            return Optional.ofNullable(byId.get(id));
        }

        public void markProcessed(String id, HospitalName hospital) {
            Accident accident = byId.get(id);
            accident.setProcessed(true);
            accident.setHospitalName(hospital);
        }
    }

    public static class Hospitals implements HospitalStore {
        private final Map<HospitalName, Hospital> byName = new EnumMap<>(HospitalName.class);

        public Hospitals with(Hospital hospital) {
            byName.put(hospital.getHospitalName(), hospital);
            return this;
        }

        @Override
        public Optional<Hospital> findByName(HospitalName name) {
            return Optional.ofNullable(byName.get(name));
        }
    }
}
