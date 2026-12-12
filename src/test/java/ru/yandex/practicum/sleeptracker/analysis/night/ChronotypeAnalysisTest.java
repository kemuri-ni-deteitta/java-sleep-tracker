package ru.yandex.practicum.sleeptracker.analysis.night;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.Chronotype;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.analysis.night.NightAnalysisTestData.session;

class ChronotypeAnalysisTest {

    private final ChronotypeAnalysis analysis =
            new ChronotypeAnalysis(new NightSleepAnalyzer());

    // Классификация отдельных ночей.

    @Test
    void shouldClassifyNightAsOwl() {
        assertChronotype(
                Chronotype.OWL,
                "2025-10-01T23:01",
                "2025-10-02T09:01"
        );
    }

    @Test
    void shouldClassifyNightAsLark() {
        assertChronotype(
                Chronotype.LARK,
                "2025-10-01T21:59",
                "2025-10-02T06:59"
        );
    }

    @Test
    void shouldClassifyNightAsPigeon() {
        assertChronotype(
                Chronotype.PIGEON,
                "2025-10-01T22:30",
                "2025-10-02T08:00"
        );
    }

    @Test
    void shouldClassifyNightAsOwlWhenFallingAsleepAfterMidnight() {
        assertChronotype(
                Chronotype.OWL,
                "2025-10-02T02:00",
                "2025-10-02T10:00"
        );
    }

    // Проверка строгих временных границ.

    @Test
    void shouldReturnPigeonWhenBedtimeIsExactly2300() {
        assertChronotype(
                Chronotype.PIGEON,
                "2025-10-01T23:00",
                "2025-10-02T09:01"
        );
    }

    @Test
    void shouldReturnPigeonWhenWakeTimeIsExactly0900() {
        assertChronotype(
                Chronotype.PIGEON,
                "2025-10-01T23:01",
                "2025-10-02T09:00"
        );
    }

    @Test
    void shouldReturnPigeonWhenBedtimeIsExactly2200() {
        assertChronotype(
                Chronotype.PIGEON,
                "2025-10-01T22:00",
                "2025-10-02T06:59"
        );
    }

    @Test
    void shouldReturnPigeonWhenWakeTimeIsExactly0700() {
        assertChronotype(
                Chronotype.PIGEON,
                "2025-10-01T21:59",
                "2025-10-02T07:00"
        );
    }

    // Примеры преобладающего хронотипа из ТЗ.

    @Test
    void shouldReturnOwlWhenOwlNightsDominate() {
        assertDominantChronotype(8, 3, 2, Chronotype.OWL);
    }

    @Test
    void shouldReturnLarkWhenLarkNightsDominate() {
        assertDominantChronotype(2, 8, 3, Chronotype.LARK);
    }

    @Test
    void shouldReturnPigeonWhenPigeonNightsDominate() {
        assertDominantChronotype(2, 3, 8, Chronotype.PIGEON);
    }

    @Test
    void shouldReturnPigeonWhenOwlAndLarkAreTied() {
        assertDominantChronotype(5, 5, 2, Chronotype.PIGEON);
    }

    @Test
    void shouldReturnPigeonWhenAllChronotypesAreTied() {
        assertDominantChronotype(4, 4, 4, Chronotype.PIGEON);
    }

    // Дополнительные варианты равенства.

    @Test
    void shouldReturnPigeonWhenOwlAndPigeonAreTied() {
        assertDominantChronotype(5, 2, 5, Chronotype.PIGEON);
    }

    @Test
    void shouldReturnPigeonWhenLarkAndPigeonAreTied() {
        assertDominantChronotype(2, 5, 5, Chronotype.PIGEON);
    }

    // Дополнительные бизнес-сценарии.

    @Test
    void shouldIgnoreDaytimeSessionsAndSleeplessNights() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T10:00"),
                session("2025-10-03T14:00", "2025-10-03T15:00"),
                session("2025-10-05T14:00", "2025-10-05T15:00")
        );

        Chronotype actual = analysis.apply(sessions).value();

        assertEquals(Chronotype.OWL, actual);
    }

    @Test
    void shouldClassifyMultipleSessionsAsSingleNight() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T02:00"),
                session("2025-10-02T04:00", "2025-10-02T10:00")
        );

        Chronotype actual = analysis.apply(sessions).value();

        assertEquals(Chronotype.OWL, actual);
    }

    @Test
    void shouldReturnPigeonWhenOnlyDaytimeSessionsExist() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T14:00", "2025-10-01T15:00")
        );

        Chronotype actual = analysis.apply(sessions).value();

        assertEquals(Chronotype.PIGEON, actual);
    }

    @Test
    void shouldReturnPigeonWhenSessionsAreEmpty() {
        Chronotype actual = analysis.apply(List.of()).value();

        assertEquals(Chronotype.PIGEON, actual);
    }

    /**
     * Проверяет классификацию отдельной ночи.
     */
    private void assertChronotype(
            Chronotype expected,
            String start,
            String end
    ) {
        List<SleepingSession> sessions = List.of(
                session(start, end)
        );

        Chronotype actual = analysis.apply(sessions).value();

        assertEquals(expected, actual);
    }

    /**
     * Формирует заданное количество ночей каждой категории
     * и проверяет итоговый хронотип пользователя.
     */
    private void assertDominantChronotype(
            int owls,
            int larks,
            int pigeons,
            Chronotype expected
    ) {
        List<SleepingSession> sessions = new ArrayList<>();

        addNightSessions(
                sessions, owls,
                LocalTime.of(23, 30),
                LocalTime.of(10, 0)
        );

        addNightSessions(
                sessions, larks,
                LocalTime.of(21, 30),
                LocalTime.of(6, 30)
        );

        addNightSessions(
                sessions, pigeons,
                LocalTime.of(22, 30),
                LocalTime.of(8, 0)
        );

        Chronotype actual = analysis.apply(sessions).value();

        assertEquals(expected, actual);
    }

    /**
     * Добавляет заданное количество ночных сессий
     * с одинаковым временем засыпания и пробуждения.
     *
     * <p>Каждая новая сессия относится к отдельной календарной
     * ночи, чтобы исключить объединение тестовых сессий
     * в один объект NightSleep.
     */
    private void addNightSessions(
            List<SleepingSession> sessions,
            int count,
            LocalTime bedtime,
            LocalTime wakeTime
    ) {
        LocalDate firstDate = LocalDate.of(2025, 10, 1);

        for (int i = 0; i < count; i++) {
            LocalDate date = firstDate.plusDays(sessions.size());

            sessions.add(
                    session(
                            date.atTime(bedtime).toString(),
                            date.plusDays(1).atTime(wakeTime).toString()
                    )
            );
        }
    }
}