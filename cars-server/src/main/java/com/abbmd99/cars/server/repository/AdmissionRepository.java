package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;

/**
 * Records the admission of a patient: the processed accident and the updated hospital.
 *
 * <p><b>Contract:</b> the operation is atomic. Either both changes are stored, or none is
 * (an exception is thrown and nothing changes). Without this guarantee, a failure between
 * the two writes would leave a hospital counting a patient whose accident is still pending,
 * and the next processing cycle would count that patient a second time.</p>
 */
public interface AdmissionRepository {

    void admit(Accident processedAccident, Hospital updatedHospital);
}
