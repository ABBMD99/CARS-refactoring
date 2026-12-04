package com.abbmd99.cars.api.dto;

import java.util.List;

public record AccidentRequest(String patientName, Integer severity, String sex,
                              List<String> injuries, String description) {
}
