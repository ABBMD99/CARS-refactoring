package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;

import java.util.List;

/**
 * What the routing server needs from accident storage, and nothing more.
 * The server never creates accidents (the reporting client does), so there is no insert here.
 */
public interface AccidentRepository {

    /** Accidents that have not been routed to a hospital yet. */
    List<Accident> findUnprocessed();

    /** Stores the new state of an existing accident. */
    void save(Accident accident);
}
