package com.abbmd99.cars.server.routing;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;

import java.util.List;
import java.util.Optional;

public class HospitalSelector {
    public Optional<Hospital> select(HospitalName requested, List<Hospital> hospitals) {
        if (hospitals == null || hospitals.isEmpty()) {
            return Optional.empty();
        }

        Optional<Hospital> preferred = hospitals.stream()
                .filter(hospital -> requested != null && requested.equals(hospital.getHospitalName()))
                .findFirst();
        if (preferred.isPresent() && !preferred.get().isFull()) {
            return preferred;
        }

        Optional<Hospital> firstWithSpace = hospitals.stream()
                .filter(hospital -> !hospital.isFull())
                .findFirst();
        if (firstWithSpace.isPresent()) {
            return firstWithSpace;
        }

        return Optional.of(preferred.orElse(hospitals.get(0)));
    }
}
