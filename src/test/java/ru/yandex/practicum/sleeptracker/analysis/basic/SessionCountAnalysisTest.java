package ru.yandex.practicum.sleeptracker.analysis.basic;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.sampleSessions;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.session;

class SessionCountAnalysisTest {

    private final SessionCountAnalysis analysis =
            new SessionCountAnalysis();

    @Test
    void shouldCountAllSessionsIncludingDaytimeSleep() {
        List<SleepingSession> sessions = sampleSessions();

        long actual = analysis.apply(sessions).value();

        assertEquals(4L, actual);
    }

    @Test
    void shouldReturnOneWhenSingleSessionExists() {
        List<SleepingSession> sessions = List.of(
                session(
                        "2025-10-01T14:00",
                        "2025-10-01T15:00",
                        SleepQuality.GOOD
                )
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(1L, actual);
    }

    @Test
    void shouldReturnZeroWhenSessionsAreEmpty() {
        List<SleepingSession> sessions = List.of();

        long actual = analysis.apply(sessions).value();

        assertEquals(0L, actual);
    }
}