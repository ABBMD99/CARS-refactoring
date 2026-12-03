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
        return injuries == null ? "" : String.join(", ", injuries);
    }

    public static String timeText(long epochMillis) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss,SSS", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("US/Central"));
        return format.format(new Date(epochMillis));
    }
}
