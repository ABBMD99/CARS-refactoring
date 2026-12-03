package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;

import java.util.List;

/**
 * What the routing server needs to read from accident storage, and nothing more.
 * The server never creates accidents (the reporting client does), and it changes them only
 * through {@link AdmissionRepository}, so this interface has a single method.
 */
public interface AccidentRepository {

    /** Accidents that have not been routed to a hospital yet. */
    List<Accident> findUnprocessed();
}
