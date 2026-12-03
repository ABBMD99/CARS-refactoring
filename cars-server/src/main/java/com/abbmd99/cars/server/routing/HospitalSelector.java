package com.abbmd99.cars.server.routing;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;

import java.util.List;
import java.util.Optional;

/**
 * Business rule that decides which hospital receives a patient.
 *
 * <ol>
 *     <li>The hospital requested in the report, if it exists and is not full.</li>
 *     <li>Otherwise, the first hospital of the list that is not full.</li>
 *     <li>If every hospital is full, the requested hospital (if it exists), otherwise the first one:
 *     a patient is never refused, the hospital simply goes over capacity.</li>
 * </ol>
 *
 * The class has no dependency on the database or on the user interface, so the rule
 * can be tested and changed on its own.
 */
public class HospitalSelector {

    /**
     * @param requested the hospital asked for in the report, may be {@code null}
     * @param hospitals the candidate hospitals, in priority order
     * @return the chosen hospital, or empty when there is no hospital at all
     */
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
