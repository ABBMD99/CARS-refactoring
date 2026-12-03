package com.abbmd99.cars.common.persistence;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converts between the {@link Accident} domain object and its MongoDB document.
 *
 * This is the only place that knows the field names of an accident document,
 * so the domain model does not depend on the database library.
 */
public final class AccidentDocumentMapper {

    public static final String ID = "_id";
    public static final String PATIENT_NAME = "patientName";
    public static final String IS_PROCESSED = "isProcessed";
    public static final String INJURIES = "injuries";
    public static final String TIME = "time";
    public static final String DESCRIPTION = "description";
    public static final String HOSPITAL_NAME = "hospitalName";
    public static final String SEX = "sex";
    public static final String SEVERITY = "severity";

    private AccidentDocumentMapper() {
    }

    public static Document toDocument(Accident accident) {
        Document document = new Document();
        String id = accident.getId();
        if (id != null && !id.trim().isEmpty()) {
            try {
                document.append(ID, new ObjectId(id));
            } catch (IllegalArgumentException notAnObjectId) {
                document.append(ID, id);
            }
        }
        List<String> injuries = accident.getInjuries();
        document.append(PATIENT_NAME, accident.getPatientName())
                .append(IS_PROCESSED, accident.isProcessed())
                .append(INJURIES, injuries != null ? injuries : Collections.emptyList())
                .append(TIME, accident.getTime())
                .append(DESCRIPTION, accident.getDescription())
                .append(HOSPITAL_NAME, accident.getHospitalName() != null ? accident.getHospitalName().name() : null)
                .append(SEX, accident.getSex() != null ? accident.getSex().name() : null)
                .append(SEVERITY, accident.getSeverity());
        return document;
    }

    public static Accident fromDocument(Document document) {
        if (document == null) {
            return null;
        }

        Accident accident = new Accident();
        if (document.get(ID) != null) {
            accident.setId(document.get(ID).toString());
        }

        accident.setPatientName(document.getString(PATIENT_NAME));

        Boolean processed = document.getBoolean(IS_PROCESSED);
        accident.setProcessed(processed != null && processed);

        List<?> rawInjuries = document.get(INJURIES, List.class);
        List<String> injuries = new ArrayList<>();
        if (rawInjuries != null) {
            for (Object injury : rawInjuries) {
                if (injury != null) {
                    injuries.add(injury.toString());
                }
            }
        }
        accident.setInjuries(injuries);

        Long time = document.getLong(TIME);
        if (time == null) {
            Object rawTime = document.get(TIME);
            if (rawTime instanceof Number number) {
                time = number.longValue();
            } else {
                time = System.currentTimeMillis();
            }
        }
        accident.setTime(time);

        accident.setDescription(document.getString(DESCRIPTION));

        String hospitalName = document.getString(HOSPITAL_NAME);
        if (hospitalName != null) {
            try {
                accident.setHospitalName(HospitalName.valueOf(hospitalName));
            } catch (IllegalArgumentException unknownHospital) {
                // unknown names are ignored: the accident keeps no requested hospital
            }
        }

        String sex = document.getString(SEX);
        if (sex != null) {
            accident.setSex(Sex.fromString(sex));
        }

        Integer severity = document.getInteger(SEVERITY);
        if (severity == null) {
            Object rawSeverity = document.get(SEVERITY);
            severity = rawSeverity instanceof Number number ? number.intValue() : 0;
        }
        accident.setSeverity(severity);

        return accident;
    }
}
