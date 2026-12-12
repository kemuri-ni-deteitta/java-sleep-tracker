package ru.yandex.practicum.sleeptracker.analysis.basic;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.sampleSessions;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.session;

class MinDurationAnalysisTest {

    private final MinDurationAnalysis analysis =
            new MinDurationAnalysis();

    @Test
    void shouldReturnMinimumDurationWhenSessionsHaveDifferentDurations() {
        List<SleepingSession> sessions = sampleSessions();

        long actual = analysis.apply(sessions).value();

        assertEquals(50L, actual);
    }

    @Test
    void shouldReturnDurationOfSingleSessionAcrossMidnight() {
        List<SleepingSession> sessions = List.of(
                session(
                        "2025-10-01T23:30",
                        "2025-10-02T01:00",
                        SleepQuality.NORMAL
                )
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(90L, actual);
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