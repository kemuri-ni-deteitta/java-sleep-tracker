package ru.yandex.practicum.sleeptracker.analysis.night;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static ru.yandex.practicum.sleeptracker.analysis.night.NightAnalysisTestData.session;

class NightSleepAnalyzerTest {

    private final NightSleepAnalyzer analyzer =
            new NightSleepAnalyzer();

    @Test
    void shouldMergeSessionsBelongingToSameNight() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T02:00"),
                session("2025-10-02T04:00", "2025-10-02T10:00")
        );

        List<NightSleep> actual = analyzer.findNightSleeps(sessions);

        assertEquals(1, actual.size());

        NightSleep night = actual.get(0);

        assertEquals(
                LocalDate.parse("2025-10-02"),
                night.date()
        );

        assertEquals(
                LocalDateTime.parse("2025-10-01T23:30"),
                night.startTime()
        );

        assertEquals(
                LocalDateTime.parse("2025-10-02T10:00"),
                night.endTime()
        );
    }

    @Test
    void shouldReturnNightSleepsInChronologicalOrder() {
        List<SleepingSession> sessions = List.of(
                session("2026-01-01T23:00", "2026-01-02T08:00"),
                session("2025-12-31T23:00", "2026-01-01T08:00")
        );

        List<LocalDate> actual = analyzer.findNightSleeps(sessions)
                .stream()
                .map(NightSleep::date)
                .toList();

        List<LocalDate> expected = List.of(
                LocalDate.parse("2026-01-01"),
                LocalDate.parse("2026-01-02")
        );

        assertEquals(expected, actual);
    }

    @Test
    void shouldExcludeDaytimeSessions() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T07:00", "2025-10-01T11:00"),
                session("2025-10-01T17:00", "2025-10-01T23:00")
        );

        List<NightSleep> actual = analyzer.findNightSleeps(sessions);

        assertTrue(actual.isEmpty());
    }

    @Test
    void shouldIncludeAllNightsOverlappedByMultiDaySession() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:00", "2025-10-04T08:00")
        );

        List<LocalDate> actual = analyzer.findNightSleeps(sessions)
                .stream()
                .map(NightSleep::date)
                .toList();

        List<LocalDate> expected = List.of(
                LocalDate.parse("2025-10-02"),
                LocalDate.parse("2025-10-03"),
                LocalDate.parse("2025-10-04")
        );

        assertEquals(expected, actual);
    }

    @Test
    void shouldExcludeIncompleteBoundaryNights() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T02:00", "2025-10-01T03:00"),
                session("2025-10-04T02:00", "2025-10-04T05:00")
        );

        List<LocalDate> actual =
                analyzer.findCompleteNightDates(sessions);

        List<LocalDate> expected = List.of(
                LocalDate.parse("2025-10-02"),
                LocalDate.parse("2025-10-03")
        );

        assertEquals(expected, actual);
    }

    @Test
    void shouldIncludeNightWhenLoggingMatchesExactBoundaries() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T00:00", "2025-10-01T06:00")
        );

        List<LocalDate> actual =
                analyzer.findCompleteNightDates(sessions);

        assertEquals(
                List.of(LocalDate.parse("2025-10-01")),
                actual
        );
    }

    @Test
    void shouldReturnEmptyListsWhenSessionsAreEmpty() {
        List<SleepingSession> sessions = List.of();

        assertTrue(analyzer.findNightSleeps(sessions).isEmpty());
        assertTrue(analyzer.findCompleteNightDates(sessions).isEmpty());
    }
}