package com.abbmd99.cars.hospital.dashboard;

import com.abbmd99.cars.common.enums.Severity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public final class PatientDetails {

    private PatientDetails() {
    }

    public static String severityText(int storedSeverity) {
        return Severity.fromValue(storedSeverity).label();
    }

    public static String injuriesText(List<String> injuries) {
        StringBuilder text = new StringBuilder();
        if (injuries != null) {
            for (String injury : injuries) {
                text.append(injury).append(", ");
            }
        }
        return text.toString();
    }

    public static String timeText(long epochMillis) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss,SSS", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("US/Central"));
        return format.format(new Date(epochMillis));
    }
}
