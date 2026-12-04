package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Hospital;

import java.util.List;

public interface HospitalRepository {

    long count();

    List<Hospital> findAll();

    void insertAll(List<Hospital> hospitals);
}
