package ru.yandex.practicum.sleeptracker.analysis.basic;

import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.util.List;
import java.util.Objects;

/**
 * Подсчитывает все зарегистрированные сессии сна,
 * включая дневные.
 */
public final class SessionCountAnalysis
        implements SleepAnalysis<Long> {

    @Override
    public SleepAnalysisResult<Long> apply(
            List<SleepingSession> sessions
    ) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        long count = sessions.size();

        return new SleepAnalysisResult<>(
                "Общее количество сессий сна",
                count
        );
    }
}