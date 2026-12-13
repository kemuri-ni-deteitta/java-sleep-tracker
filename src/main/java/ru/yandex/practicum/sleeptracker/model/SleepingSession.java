package ru.yandex.practicum.sleeptracker.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Неизменяемое представление отдельной сессии сна.
 *
 * <p>Гарантирует положительную продолжительность сессии
 * и отсутствие {@code null} в компонентах.
 * Поддерживает дневной сон и сон с переходом через полночь.
 *
 * <p>Временные значения представлены без привязки к часовому поясу
 * в соответствии с форматом исходного журнала.
 *
 * @param startTime момент засыпания
 * @param endTime момент пробуждения
 * @param quality зарегистрированное качество сна
 */
public record SleepingSession(
        LocalDateTime startTime,
        LocalDateTime endTime,
        SleepQuality quality
) {

    /**
     * Создаёт сессию сна с проверкой доменных инвариантов.
     *
     * @throws NullPointerException если любой из компонентов равен {@code null}
     * @throws IllegalArgumentException если момент пробуждения
     *                                  не следует за моментом засыпания
     */
    public SleepingSession {

        Objects.requireNonNull(startTime, "Время засыпания не может быть null");
        Objects.requireNonNull(endTime, "Время пробуждения не может быть null");
        Objects.requireNonNull(quality, "Качество сна не может быть null");

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "Время пробуждения должно быть позже времени засыпания"
            );
        }
    }

    /**
     * Вычисляет продолжительность сессии на основе локальных
     * даты и времени, без учёта изменений часового пояса.
     *
     * @return строго положительная продолжительность сессии
     */
    public Duration duration() {
        return Duration.between(startTime, endTime);
    }
}