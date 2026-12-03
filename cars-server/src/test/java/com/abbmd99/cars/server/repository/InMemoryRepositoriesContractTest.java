package com.abbmd99.cars.server.repository;

import com.abbmd99.cars.common.model.Accident;
import org.junit.jupiter.api.Nested;

/** Runs the repository contracts against the in-memory test doubles. */
class InMemoryRepositoriesContractTest {

    @Nested
    class Hospitals extends HospitalRepositoryContract {
        @Override
        protected HospitalRepository createEmptyRepository() {
            return new InMemoryHospitalRepository();
        }
    }

    @Nested
    class Accidents extends AccidentRepositoryContract {
        private InMemoryAccidentRepository fake;

        @Override
        protected AccidentRepository createEmptyRepository() {
            fake = new InMemoryAccidentRepository();
            return fake;
        }

        @Override
        protected String store(Accident accident) {
            return fake.store(accident);
        }

        @Override
        protected Accident load(String id) {
            return fake.load(id).orElseThrow();
        }
    }
}
