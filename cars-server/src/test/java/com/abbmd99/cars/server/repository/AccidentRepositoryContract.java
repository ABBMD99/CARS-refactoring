package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.enums.Sex;
import com.abbmd99.cars.common.model.Accident;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Contract every {@link AccidentRepository} must respect (run against the fake and against MongoDB). */
public abstract class AccidentRepositoryContract {

    protected AccidentRepository repository;

    protected abstract AccidentRepository createEmptyRepository();

    /** Stores a new accident the way the reporting client does; returns the generated id. */
    protected abstract String store(Accident accident);

    @BeforeEach
    void setUpRepository() {
        repository = createEmptyRepository();
    }

    private static Accident accident(String name, boolean processed) {
        return new Accident(name, processed, List.of("HEAD"), 1_700_000_000_000L, "desc",
                HospitalName.HOSPITAL3, Sex.FEMALE, 2);
    }

    @Test
    void emptyRepositoryHasNothingPending() {
        assertTrue(repository.findUnprocessed().isEmpty());
    }

    @Test
    void findUnprocessedReturnsOnlyPendingAccidents() {
        store(accident("Pending", false));
        store(accident("Done", true));

        List<Accident> pending = repository.findUnprocessed();

        assertEquals(List.of("Pending"), pending.stream().map(Accident::getPatientName).toList());
        assertTrue(pending.get(0).getId() != null, "the id is read back so the accident can be saved later");
    }
}
