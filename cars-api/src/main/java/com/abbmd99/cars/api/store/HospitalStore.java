package com.abbmd99.cars.api.store;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;

import java.util.Optional;

public interface HospitalStore {

    Optional<Hospital> findByName(HospitalName name);
}
