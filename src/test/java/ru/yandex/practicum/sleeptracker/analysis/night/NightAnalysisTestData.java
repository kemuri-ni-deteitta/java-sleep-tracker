package ru.yandex.practicum.sleeptracker.analysis.night;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.time.LocalDateTime;

/**
 * Предоставляет тестовые сессии для проверки ночной аналитики.
 */
final class NightAnalysisTestData {

    private NightAnalysisTestData() {
    }

    /**
     * Создаёт сессию сна с качеством NORMAL.
     */
    static SleepingSession session(String start, String end) {
        return session(start, end, SleepQuality.NORMAL);
    }

    /**
     * Создаёт сессию с указанными временными границами
     * и качеством сна.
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