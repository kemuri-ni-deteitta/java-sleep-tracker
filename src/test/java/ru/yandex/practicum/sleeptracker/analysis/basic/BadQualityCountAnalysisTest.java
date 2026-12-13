package ru.yandex.practicum.sleeptracker.analysis.basic;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.sampleSessions;
import static ru.yandex.practicum.sleeptracker.analysis.basic.BasicAnalysisTestData.session;

class BadQualityCountAnalysisTest {

    private final BadQualityCountAnalysis analysis =
            new BadQualityCountAnalysis();

    @Test
    void shouldCountOnlyBadQualitySessions() {
        List<SleepingSession> sessions = sampleSessions();

        long actual = analysis.apply(sessions).value();

        assertEquals(1L, actual);
    }

    @Test
    void shouldReturnZeroWhenNoBadQualitySessionsExist() {
        List<SleepingSession> sessions = List.of(
                session(
                        "2025-10-01T12:00",
                        "2025-10-01T13:00",
                        SleepQuality.GOOD
                ),
                session(
                        "2025-10-02T12:00",
                        "2025-10-02T13:00",
                        SleepQuality.NORMAL
                )
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(0L, actual);
    }

    @Test
    void shouldCountAllSessionsWhenAllHaveBadQuality() {
        List<SleepingSession> sessions = List.of(
                session(
                        "2025-10-01T23:00",
                        "2025-10-02T07:00",
                        SleepQuality.BAD
                ),
                session(
                        "2025-10-02T14:00",
                        "2025-10-02T15:00",
                        SleepQuality.BAD
                )
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(2L, actual);
    }

    @Test
    void shouldReturnZeroWhenSessionsAreEmpty() {
        List<SleepingSession> sessions = List.of();

        long actual = analysis.apply(sessions).value();

        assertEquals(0L, actual);
    }
}