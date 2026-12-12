package ru.yandex.practicum.sleeptracker.analysis.basic;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.sampleSessions;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.session;

class AverageDurationAnalysisTest {

    private static final double DELTA = 0.000001;

    private final AverageDurationAnalysis analysis =
            new AverageDurationAnalysis();

    @Test
    void shouldReturnFractionalAverageDuration() {
        List<SleepingSession> sessions = sampleSessions();

        double actual = analysis.apply(sessions).value();

        assertEquals(396.25, actual, DELTA);
    }

    @Test
    void shouldReturnWholeAverageDuration() {
        List<SleepingSession> sessions = List.of(
                session(
                        "2025-10-01T12:00",
                        "2025-10-01T14:00",
                        SleepQuality.NORMAL
                ),
                session(
                        "2025-10-02T12:00",
                        "2025-10-02T15:00",
                        SleepQuality.GOOD
                )
        );

        double actual = analysis.apply(sessions).value();

        assertEquals(150.0, actual, DELTA);
    }

    @Test
    void shouldReturnDurationOfSingleSession() {
        List<SleepingSession> sessions = List.of(
                session(
                        "2025-10-01T14:00",
                        "2025-10-01T15:30",
                        SleepQuality.GOOD
                )
        );

        double actual = analysis.apply(sessions).value();

        assertEquals(90.0, actual, DELTA);
    }

    @Test
    void shouldThrowExceptionWhenSessionsAreEmpty() {
        List<SleepingSession> sessions = List.of();

        assertThrows(
                IllegalArgumentException.class,
                () -> analysis.apply(sessions)
        );
    }
}