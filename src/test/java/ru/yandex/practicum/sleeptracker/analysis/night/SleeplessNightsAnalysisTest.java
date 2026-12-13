package ru.yandex.practicum.sleeptracker.analysis.night;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.analysis.night.NightAnalysisTestData.session;

class SleeplessNightsAnalysisTest {

    private final SleeplessNightsAnalysis analysis =
            new SleeplessNightsAnalysis(new NightSleepAnalyzer());

    // Примеры ночного и дневного сна из ТЗ.

    @Test
    void shouldRecognizeSleepFrom2300To0300() {
        assertSleeplessNights(
                0L, "2025-10-01T23:00", "2025-10-02T03:00"
        );
    }

    @Test
    void shouldRecognizeSleepFrom0200To0700() {
        assertSleeplessNights(
                0L, "2025-10-02T02:00", "2025-10-02T07:00"
        );
    }

    @Test
    void shouldRecognizeSleepFrom2300To0800() {
        assertSleeplessNights(
                0L, "2025-10-01T23:00", "2025-10-02T08:00"
        );
    }

    @Test
    void shouldRecognizeSleepFrom1900To0500() {
        assertSleeplessNights(
                0L, "2025-10-01T19:00", "2025-10-02T05:00"
        );
    }

    @Test
    void shouldRecognizeSleepFrom0100To1000() {
        assertSleeplessNights(
                0L, "2025-10-02T01:00", "2025-10-02T10:00"
        );
    }

    @Test
    void shouldRecognizeSleepFrom0200To0500() {
        assertSleeplessNights(
                0L, "2025-10-02T02:00", "2025-10-02T05:00"
        );
    }

    @Test
    void shouldIgnoreDaytimeSleepFrom1700To2300() {
        assertSleeplessNights(
                1L, "2025-10-02T17:00", "2025-10-02T23:00"
        );
    }

    @Test
    void shouldIgnoreDaytimeSleepFrom0700To1100() {
        assertSleeplessNights(
                1L, "2025-10-02T07:00", "2025-10-02T11:00"
        );
    }

    // Граничные значения ночного интервала.

    @Test
    void shouldIgnoreSessionEndingExactlyAtMidnight() {
        assertSleeplessNights(
                1L, "2025-10-01T23:00", "2025-10-02T00:00"
        );
    }

    @Test
    void shouldIgnoreSessionStartingExactlyAt0600() {
        assertSleeplessNights(
                1L, "2025-10-02T06:00", "2025-10-02T08:00"
        );
    }

    @Test
    void shouldRecognizeShortNightSleepRegardlessOfQuality() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T12:00", "2025-10-01T13:00"),
                session(
                        "2025-10-02T05:59",
                        "2025-10-02T06:00",
                        SleepQuality.BAD
                ),
                session("2025-10-02T12:00", "2025-10-02T13:00")
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(0L, actual);
    }

    // Подсчёт календарных ночей и пропусков.

    @Test
    void shouldCountConsecutiveSleeplessNightsAcrossYearBoundary() {
        List<SleepingSession> sessions = List.of(
                session("2025-12-30T23:00", "2025-12-31T07:00"),
                session("2026-01-02T23:00", "2026-01-03T07:00")
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(2L, actual);
    }

    @Test
    void shouldCountSleeplessNightAcrossMonthBoundary() {
        List<SleepingSession> sessions = List.of(
                session("2025-01-30T23:00", "2025-01-31T07:00"),
                session("2025-02-01T23:00", "2025-02-02T07:00")
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(1L, actual);
    }

    @Test
    void shouldNotCountMultipleSessionsAsSeparateNights() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:00", "2025-10-02T02:00"),
                session("2025-10-02T03:00", "2025-10-02T07:00"),
                session("2025-10-03T23:00", "2025-10-04T07:00")
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(1L, actual);
    }

    @Test
    void shouldCountOnlyCompleteNightsWithoutSleep() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T02:00", "2025-10-01T03:00"),
                session("2025-10-03T02:00", "2025-10-03T05:00")
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(1L, actual);
    }

    @Test
    void shouldReturnZeroWhenSessionsAreEmpty() {
        long actual = analysis.apply(List.of()).value();

        assertEquals(0L, actual);
    }

    /**
     * Проверяет наличие бессонной ночи на 2 октября.
     *
     * <p>Дополнительные дневные сессии задают период логирования,
     * полностью охватывающий проверяемую ночь, но не пересекающий
     * другие ночные интервалы.
     */
    private void assertSleeplessNights(
            long expected,
            String start,
            String end
    ) {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T12:00", "2025-10-01T13:00"),
                session(start, end),
                session("2025-10-02T23:30", "2025-10-02T23:45")
        );

        long actual = analysis.apply(sessions).value();

        assertEquals(expected, actual);
    }
}