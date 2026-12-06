package ru.yandex.practicum.sleeptracker.analysis.basic;

import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.util.List;
import java.util.Objects;

/**
 * Вычисляет среднюю арифметическую продолжительность всех сессий
 * сна в минутах без дополнительного округления результата.
 */
public final class AverageDurationAnalysis
        implements SleepAnalysis<Double> {

    /**
     * @throws IllegalArgumentException если список сессий пуст
     */
    @Override
    public SleepAnalysisResult<Double> apply(
            List<SleepingSession> sessions
    ) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        double averageDuration = sessions.stream()
                .mapToLong(session -> session.duration().toMinutes())
                .average()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Список сессий не может быть пустым"
                ));

        return new SleepAnalysisResult<>(
                "Средняя продолжительность сна (мин)",
                averageDuration
        );
    }
}