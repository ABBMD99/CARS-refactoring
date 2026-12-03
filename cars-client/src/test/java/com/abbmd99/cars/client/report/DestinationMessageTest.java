package com.abbmd99.cars.client.report;

import com.abbmd99.cars.common.enums.HospitalName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class DestinationMessageTest {

    @Test
    void namesTheAssignedHospital() {
        assertEquals("Your Destination: HOSPITAL3", DestinationMessage.of(Optional.of(HospitalName.HOSPITAL3)));
    }

    @Test
    void saysPendingWhenNoHospitalIsAssignedYet() {
        String message = DestinationMessage.of(Optional.empty());

        assertEquals(DestinationMessage.PENDING, message);
        assertFalse(message.contains("HOSPITAL"));
    }
}
