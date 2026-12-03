package com.abbmd99.cars.server.service;

import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.model.Hospital;
import com.abbmd99.cars.server.repository.AccidentRepository;
import com.abbmd99.cars.server.repository.AdmissionRepository;
import com.abbmd99.cars.server.repository.HospitalRepository;
import com.abbmd99.cars.server.routing.HospitalSelector;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.List;
import java.util.Optional;

/**
 * Application service: routes every pending accident to a hospital.
 *
 * It orchestrates the work (read, decide, update, save) but owns neither the routing rule
 * ({@link HospitalSelector}) nor the storage technology (the repositories are interfaces
 * injected through the constructor).
 */
public class AccidentProcessor {

    private static final Logger LOG = System.getLogger(AccidentProcessor.class.getName());

    private final AccidentRepository accidents;
    private final HospitalRepository hospitals;
    private final AdmissionRepository admissions;
    private final HospitalSelector selector;

    public AccidentProcessor(AccidentRepository accidents, HospitalRepository hospitals,
                             AdmissionRepository admissions, HospitalSelector selector) {
        this.accidents = accidents;
        this.hospitals = hospitals;
        this.admissions = admissions;
        this.selector = selector;
    }

    /** Processes every accident that is still pending; returns how many were routed. */
    public int processPending() {
        int routed = 0;
        for (Accident accident : accidents.findUnprocessed()) {
            if (process(accident)) {
                routed++;
            }
        }
        return routed;
    }

    /**
     * Routes one accident.
     *
     * @return {@code false} when there is no hospital at all (the accident stays pending)
     */
    public boolean process(Accident accident) {
        LOG.log(Level.INFO, "Processing accident for patient: {0}", accident.getPatientName());

        List<Hospital> candidates = hospitals.findAll();
        Optional<Hospital> chosen = selector.select(accident.getHospitalName(), candidates);
        if (chosen.isEmpty()) {
            LOG.log(Level.WARNING, "No hospitals available in database.");
            return false;
        }

        Hospital hospital = chosen.get();
        if (hospital.isFull()) {
            LOG.log(Level.WARNING, "All hospitals are at full capacity, assigning to {0}", hospital.getHospitalName());
        }

        accident.setHospitalName(hospital.getHospitalName());
        accident.setProcessed(true);
        hospital.setNumPatients(hospital.getNumPatients() + 1);
        hospital.addAccident(accident);

        admissions.admit(accident, hospital); // both changes, atomically

        LOG.log(Level.INFO, "Assigned patient ''{0}'' to {1}", accident.getPatientName(), hospital.getHospitalName());
        return true;
    }
}
