package com.abbmd99.cars.api.store;

import com.abbmd99.cars.common.model.Accident;

import java.util.Optional;

public interface AccidentStore {
    String insert(Accident accident);

    Optional<Accident> findById(String id);
}
