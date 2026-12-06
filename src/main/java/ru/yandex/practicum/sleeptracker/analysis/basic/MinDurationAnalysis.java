package ru.yandex.practicum.sleeptracker.analysis.basic;

import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.util.List;
import java.util.Objects;

/**
 * Определяет минимальную продолжительность сессии сна в минутах.
 */
public final class MinDurationAnalysis
        implements SleepAnalysis<Long> {

    /**
     * @throws IllegalArgumentException если список сессий пуст
     */
    @Override
    public SleepAnalysisResult<Long> apply(
            List<SleepingSession> sessions
    ) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        long minDuration = sessions.stream()
                .mapToLong(session -> session.duration().toMinutes())
                .min()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Список сессий не может быть пустым"
                ));

        return new SleepAnalysisResult<>(
                "Минимальная продолжительность сна (мин)",
                minDuration
        );
    }
}