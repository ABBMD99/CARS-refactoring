package com.abbmd99.cars.common.model;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pure domain model representing an accident report.
 * Decoupled from MongoDB's legacy BasicDBObject.
 */
public class Accident {

    private String id;
    private String patientName;
    private boolean processed;
    private List<String> injuries;
    private long time;
    private String description;
    private HospitalName hospitalName;
    private Sex sex;
    private int severity;

    public Accident() {
        this.injuries = new ArrayList<>();
    }

    public Accident(String patientName, boolean processed, List<String> injuries, long time,
                    String description, HospitalName hospitalName, Sex sex, int severity) {
        this.patientName = patientName;
        this.processed = processed;
        this.injuries = injuries != null ? new ArrayList<>(injuries) : new ArrayList<>();
        this.time = time;
        this.description = description;
        this.hospitalName = hospitalName;
        this.sex = sex;
        this.severity = severity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }

    public List<String> getInjuries() {
        return injuries;
    }

    public void setInjuries(List<String> injuries) {
        this.injuries = injuries != null ? new ArrayList<>(injuries) : new ArrayList<>();
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public HospitalName getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(HospitalName hospitalName) {
        this.hospitalName = hospitalName;
    }

    public Sex getSex() {
        return sex;
    }

    public void setSex(Sex sex) {
        this.sex = sex;
    }

    public int getSeverity() {
        return severity;
    }

    public void setSeverity(int severity) {
        this.severity = severity;
    }

    /**
     * Converts domain entity to MongoDB Document.
     */
    public Document toDocument() {
        Document doc = new Document();
        if (id != null && !id.trim().isEmpty()) {
            try {
                doc.append("_id", new ObjectId(id));
            } catch (IllegalArgumentException ignored) {
                doc.append("_id", id);
            }
        }
        doc.append("patientName", patientName)
           .append("isProcessed", processed)
           .append("injuries", injuries != null ? injuries : Collections.emptyList())
           .append("time", time)
           .append("description", description)
           .append("hospitalName", hospitalName != null ? hospitalName.name() : null)
           .append("sex", sex != null ? sex.name() : null)
           .append("severity", severity);
        return doc;
    }

    /**
     * Backward-compatibility alias for legacy code expecting toDBObject().
     */
    public Document toDBObject() {
        return toDocument();
    }

    /**
     * Creates an Accident instance from a MongoDB Document.
     */
    public static Accident fromDocument(Document doc) {
        if (doc == null) {
            return null;
        }

        Accident accident = new Accident();
        if (doc.get("_id") != null) {
            accident.setId(doc.get("_id").toString());
        }

        accident.setPatientName(doc.getString("patientName"));

        Boolean isProcessedVal = doc.getBoolean("isProcessed");
        accident.setProcessed(isProcessedVal != null && isProcessedVal);

        List<?> rawInjuries = doc.get("injuries", List.class);
        List<String> injuryList = new ArrayList<>();
        if (rawInjuries != null) {
            for (Object obj : rawInjuries) {
                if (obj != null) {
                    injuryList.add(obj.toString());
                }
            }
        }
        accident.setInjuries(injuryList);

        Long timeVal = doc.getLong("time");
        if (timeVal == null) {
            Object timeObj = doc.get("time");
            if (timeObj instanceof Number) {
                timeVal = ((Number) timeObj).longValue();
            } else {
                timeVal = System.currentTimeMillis();
            }
        }
        accident.setTime(timeVal);

        accident.setDescription(doc.getString("description"));

        String hospStr = doc.getString("hospitalName");
        if (hospStr != null) {
            try {
                accident.setHospitalName(HospitalName.valueOf(hospStr));
            } catch (IllegalArgumentException ignored) {}
        }

        String sexStr = doc.getString("sex");
        if (sexStr != null) {
            accident.setSex(Sex.fromString(sexStr));
        }

        Integer sevVal = doc.getInteger("severity");
        if (sevVal == null) {
            Object sevObj = doc.get("severity");
            if (sevObj instanceof Number) {
                sevVal = ((Number) sevObj).intValue();
            } else {
                sevVal = 0;
            }
        }
        accident.setSeverity(sevVal);

        return accident;
    }

    @Override
    public String toString() {
        return "Accident{" +
                "id='" + id + '\'' +
                ", patientName='" + patientName + '\'' +
                ", processed=" + processed +
                ", injuries=" + injuries +
                ", time=" + time +
                ", hospitalName=" + hospitalName +
                ", sex=" + sex +
                ", severity=" + severity +
                '}';
    }
}
