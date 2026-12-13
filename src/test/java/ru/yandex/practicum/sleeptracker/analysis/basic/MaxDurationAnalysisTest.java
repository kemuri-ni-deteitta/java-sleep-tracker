package ru.yandex.practicum.sleeptracker.analysis.basic;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.sampleSessions;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.session;

class MaxDurationAnalysisTest {

    private final MaxDurationAnalysis analysis =
            new MaxDurationAnalysis();

    @Test
    void shouldReturnMaximumDurationWhenSessionsHaveDifferentDurations() {
        List<SleepingSession> sessions = sampleSessions();

        long actual = analysis.apply(sessions).value();

        assertEquals(585L, actual);
    }

    @Test
    void shouldReturnMaximumDurationAcrossMonthAndYearBoundaries() {
        List<SleepingSession> sessions = List.of(
                session(
                        "2025-12-31T23:00",
                        "2026-01-01T01:00",
                        SleepQuality.NORMAL
                ),
                session(
                        "2026-01-31T22:00",
                        "2026-02-01T06:00",
                        SleepQuality.GOOD
                )
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(480L, actual);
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