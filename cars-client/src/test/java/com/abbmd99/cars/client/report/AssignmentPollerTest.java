package com.abbmd99.cars.client.report;

import com.abbmd99.cars.client.repository.AccidentReportRepository;
import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssignmentPollerTest {
    private static final class ScriptedRepository implements AccidentReportRepository {
        private final Deque<Optional<HospitalName>> replies;
        int questions;

        ScriptedRepository(List<Optional<HospitalName>> replies) {
            this.replies = new ArrayDeque<>(replies);
        }

        @Override
        public String submit(Accident accident) {
            throw new UnsupportedOperationException("not used by the poller");
        }

        @Override
        public Optional<HospitalName> findAssignedHospital(String accidentId) {
            questions++;
            return replies.isEmpty() ? Optional.empty() : replies.poll();
        }
    }

    @Test
    void returnsTheHospitalAsSoonAsItIsKnown() {
        ScriptedRepository repository = new ScriptedRepository(
                List.of(Optional.empty(), Optional.empty(), Optional.of(HospitalName.HOSPITAL3)));

        Optional<HospitalName> result = new AssignmentPoller(repository, Duration.ZERO, 10).waitForAssignment("id");

        assertEquals(Optional.of(HospitalName.HOSPITAL3), result);
        assertEquals(3, repository.questions);
    }

    @Test
    void givesUpAfterTheMaximumNumberOfAttempts() {
        ScriptedRepository repository = new ScriptedRepository(List.of());

        Optional<HospitalName> result = new AssignmentPoller(repository, Duration.ZERO, 4).waitForAssignment("id");

        assertTrue(result.isEmpty());
        assertEquals(4, repository.questions);
    }

    @Test
    void stopsWhenTheThreadIsInterrupted() {
        ScriptedRepository repository = new ScriptedRepository(List.of(Optional.of(HospitalName.HOSPITAL1)));

        Thread.currentThread().interrupt();
        Optional<HospitalName> result = new AssignmentPoller(repository, Duration.ofSeconds(5), 3).waitForAssignment("id");

        assertTrue(Thread.interrupted(), "interrupt flag preserved (and cleared here)");
        assertTrue(result.isEmpty());
        assertEquals(0, repository.questions);
    }
}
