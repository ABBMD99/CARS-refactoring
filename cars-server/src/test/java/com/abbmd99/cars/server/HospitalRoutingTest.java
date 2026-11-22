package com.abbmd99.cars.server;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import org.bson.Document;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HospitalRoutingTest {
    @Test
    void assignsPreferredHospitalWhenBothHospitalsHaveSpace() {
        Hospital first = new Hospital(1, 0, 10, HospitalName.HOSPITAL1, List.of());
        Hospital preferred = new Hospital(3, 0, 10, HospitalName.HOSPITAL3, List.of());
        MongoCollection<Document> hospitals = mock();
        MongoCollection<Document> accidents = mock();
        FindIterable<Document> results = mock();
        MongoCursor<Document> cursor = mock();
        when(hospitals.find()).thenReturn(results);
        when(results.iterator()).thenReturn(cursor);
        when(cursor.hasNext()).thenReturn(true, true, false);
        when(cursor.next()).thenReturn(first.toDocument(), preferred.toDocument());

        Accident accident = new Accident();
        accident.setPatientName("Test Patient");
        accident.setHospitalName(HospitalName.HOSPITAL3);

        Main.processAccident(accident, hospitals, accidents);

        assertTrue(accident.isProcessed());
        assertEquals(HospitalName.HOSPITAL3, accident.getHospitalName());
    }
}
