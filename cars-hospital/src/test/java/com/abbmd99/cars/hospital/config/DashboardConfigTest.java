package com.abbmd99.cars.hospital.config;

import com.abbmd99.cars.common.enums.HospitalName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DashboardConfigTest {

    @Test
    void defaultsToHospital5LikeTheOriginalDashboard() {
        assertEquals(HospitalName.HOSPITAL5, DashboardConfig.from(Map.of(), Map.of()).hospital());
    }

    @Test
    void programArgumentWinsOverEnvironment() {
        DashboardConfig config = DashboardConfig.from(Map.of("hospital", "hospital3"), Map.of("CARS_HOSPITAL", "HOSPITAL1"));

        assertEquals(HospitalName.HOSPITAL3, config.hospital());
    }

    @Test
    void environmentIsUsedWithoutArgument() {
        assertEquals(HospitalName.HOSPITAL1, DashboardConfig.from(Map.of(), Map.of("CARS_HOSPITAL", "HOSPITAL1")).hospital());
    }

    @Test
    void unknownHospitalIsRejectedWithAClearMessage() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> DashboardConfig.from(Map.of("hospital", "HOSPITAL9"), Map.of()));

        assertEquals("Unknown hospital 'HOSPITAL9', expected one of "
                + "[HOSPITAL1, HOSPITAL2, HOSPITAL3, HOSPITAL4, HOSPITAL5, HOSPITAL6]", error.getMessage());
    }
}
