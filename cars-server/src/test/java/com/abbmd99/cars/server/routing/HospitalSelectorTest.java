package com.abbmd99.cars.server.routing;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Hospital;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.abbmd99.cars.common.enums.HospitalName.HOSPITAL1;
import static com.abbmd99.cars.common.enums.HospitalName.HOSPITAL2;
import static com.abbmd99.cars.common.enums.HospitalName.HOSPITAL3;
import static com.abbmd99.cars.common.enums.HospitalName.HOSPITAL5;
import static com.abbmd99.cars.common.enums.HospitalName.HOSPITAL6;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests of the routing rule: plain objects, no database, no mocks. */
class HospitalSelectorTest {

    private final HospitalSelector selector = new HospitalSelector();

    private static Hospital hospital(HospitalName name, int patients, int capacity) {
        return new Hospital(name.ordinal() + 1, patients, capacity, name, List.of());
    }

    private HospitalName select(HospitalName requested, Hospital... hospitals) {
        return selector.select(requested, List.of(hospitals)).orElseThrow().getHospitalName();
    }

    @Test
    void choosesRequestedHospitalWhenItHasSpace() {
        assertEquals(HOSPITAL3, select(HOSPITAL3, hospital(HOSPITAL1, 0, 10), hospital(HOSPITAL3, 0, 10)));
    }

    @Test
    void choosesFirstHospitalWithSpaceWhenRequestedIsFull() {
        assertEquals(HOSPITAL2, select(HOSPITAL3,
                hospital(HOSPITAL1, 10, 10), hospital(HOSPITAL2, 5, 10), hospital(HOSPITAL3, 10, 10)));
    }

    @Test
    void choosesFirstHospitalWithSpaceWhenRequestedDoesNotExist() {
        assertEquals(HOSPITAL2, select(HOSPITAL6, hospital(HOSPITAL1, 10, 10), hospital(HOSPITAL2, 0, 10)));
    }

    @Test
    void nullRequestedHospitalUsesFirstAvailable() {
        assertEquals(HOSPITAL2, select(null, hospital(HOSPITAL1, 10, 10), hospital(HOSPITAL2, 0, 10)));
    }

    @Test
    void hospitalJustBelowCapacityStillHasSpace() {
        assertEquals(HOSPITAL1, select(HOSPITAL1, hospital(HOSPITAL2, 0, 100), hospital(HOSPITAL1, 99, 100)));
    }

    @Test
    void keepsRequestedHospitalWhenEveryHospitalIsFull() {
        assertEquals(HOSPITAL3, select(HOSPITAL3, hospital(HOSPITAL1, 10, 10), hospital(HOSPITAL3, 10, 10)));
    }

    @Test
    void choosesFirstHospitalWhenAllAreFullAndRequestedDoesNotExist() {
        assertEquals(HOSPITAL1, select(HOSPITAL5, hospital(HOSPITAL1, 10, 10), hospital(HOSPITAL2, 10, 10)));
    }

    @Test
    void returnsEmptyWhenThereIsNoHospital() {
        assertTrue(selector.select(HOSPITAL1, List.of()).isEmpty());
        assertTrue(selector.select(HOSPITAL1, null).isEmpty());
    }
}
