package com.abbmd99.cars.common.model;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccidentTest {

    @Test
    void constructorCopiesInjuries() {
        List<String> injuries = new ArrayList<>(List.of("HEAD"));
        Accident accident = new Accident("Ali", false, injuries, 1L, "desc", HospitalName.HOSPITAL1, Sex.MALE, 1);

        injuries.add("CHEST");

        assertEquals(List.of("HEAD"), accident.getInjuries());
    }

    @Test
    void nullInjuriesBecomeEmptyList() {
        Accident accident = new Accident("Ali", false, null, 1L, "desc", HospitalName.HOSPITAL1, Sex.MALE, 1);

        assertTrue(accident.getInjuries().isEmpty());
    }

    @Test
    void setInjuriesCopiesList() {
        Accident accident = new Accident();
        List<String> injuries = new ArrayList<>(List.of("HEAD"));

        accident.setInjuries(injuries);
        injuries.add("CHEST");

        assertEquals(List.of("HEAD"), accident.getInjuries());
    }

    @Test
    void defaultConstructorStartsWithEmptyInjuries() {
        assertTrue(new Accident().getInjuries().isEmpty());
    }
}
