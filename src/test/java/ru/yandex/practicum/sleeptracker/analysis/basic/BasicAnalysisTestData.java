package ru.yandex.practicum.sleeptracker.analysis.basic;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Предоставляет общие тестовые данные
 * для базовых аналитических функций.
 */
final class BasicAnalysisTestData {

    private BasicAnalysisTestData() {
    }

    /**
     * Возвращает набор сессий из примера технического задания.
     */
    static List<SleepingSession> sampleSessions() {
        return List.of(
                session(
                        "2025-10-01T22:15",
                        "2025-10-02T08:00",
                        SleepQuality.GOOD
                ),
                session(
                        "2025-10-02T23:00",
                        "2025-10-03T08:00",
                        SleepQuality.NORMAL
                ),
                session(
                        "2025-10-03T14:30",
                        "2025-10-03T15:20",
                        SleepQuality.NORMAL
                ),
                session(
                        "2025-10-03T23:30",
                        "2025-10-04T06:20",
                        SleepQuality.BAD
                )
        );
    }

    /**
     * Создаёт тестовую сессию из локальных даты и времени
     * в формате ISO-8601.
     */
    static SleepingSession session(
            String start,
            String end,
            SleepQuality quality
    ) {
        return new SleepingSession(
                LocalDateTime.parse(start),
                LocalDateTime.parse(end),
                quality
        );
    }
}