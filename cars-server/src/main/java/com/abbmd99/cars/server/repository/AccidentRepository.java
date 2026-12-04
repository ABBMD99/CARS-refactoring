package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;

import java.util.List;

public interface AccidentRepository {
    List<Accident> findUnprocessed();
}
