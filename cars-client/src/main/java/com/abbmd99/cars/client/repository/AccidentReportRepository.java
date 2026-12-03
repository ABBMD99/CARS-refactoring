package com.abbmd99.cars.client.repository;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;

import java.util.Optional;

public interface AccidentReportRepository {
    String submit(Accident accident);

    Optional<HospitalName> findAssignedHospital(String accidentId);
}
