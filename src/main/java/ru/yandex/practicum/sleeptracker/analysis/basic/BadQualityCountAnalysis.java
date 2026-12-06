package ru.yandex.practicum.sleeptracker.analysis.basic;

import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.util.List;
import java.util.Objects;

/**
 * Подсчитывает сессии с зарегистрированным качеством
 * {@link SleepQuality#BAD} независимо от времени суток.
 */
public final class BadQualityCountAnalysis
        implements SleepAnalysis<Long> {

    @Override
    public SleepAnalysisResult<Long> apply(
            List<SleepingSession> sessions
    ) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        long count = sessions.stream()
                .filter(session -> session.quality() == SleepQuality.BAD)
                .count();

        return new SleepAnalysisResult<>(
                "Количество сессий плохого качества",
                count
        );
    }
}