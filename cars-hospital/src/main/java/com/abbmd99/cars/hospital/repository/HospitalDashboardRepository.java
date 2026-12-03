package com.abbmd99.cars.hospital.repository;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;

import java.util.Optional;

public interface HospitalDashboardRepository {

    Optional<Hospital> findByName(HospitalName name);
}
