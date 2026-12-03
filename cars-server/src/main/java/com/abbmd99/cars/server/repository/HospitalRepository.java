package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Hospital;

import java.util.List;

/**
 * What the routing server needs from hospital storage.
 * Hospitals are changed only through {@link AdmissionRepository}.
 */
public interface HospitalRepository {

    long count();

    /** All hospitals, ordered by their {@code id}: this order is the routing priority. */
    List<Hospital> findAll();

    /** Inserts several hospitals in one operation (used to seed an empty database). */
    void insertAll(List<Hospital> hospitals);
}
