package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

public interface AdmissionRepository {

    void admit(Accident processedAccident, Hospital updatedHospital);
}
