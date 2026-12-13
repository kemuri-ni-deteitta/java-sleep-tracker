package ru.yandex.practicum.sleeptracker.analysis;

import java.util.Objects;

/**
 * Результат аналитического вычисления, объединяющий описание
 * метрики и её значение.
 *
 * <p>Описание должно быть непустым, а значение не может
 * быть {@code null}.
 *
 * @param description описание метрики, включая единицу измерения при необходимости
 * @param value вычисленное значение
 * @param <T> тип результата аналитического вычисления
 */
public record SleepAnalysisResult<T>(
        String description,
        T value
) {

    /**
     * @throws NullPointerException если описание или значение равно {@code null}
     * @throws IllegalArgumentException если описание пустое
     *                                  или состоит только из пробельных символов
     */
    public SleepAnalysisResult {

        Objects.requireNonNull(description, "Описание не может быть null");
        Objects.requireNonNull(value, "Результат не может быть null");

        if (description.isBlank()) {
            throw new IllegalArgumentException(
                    "Описание результата не может быть пустым"
            );
        }
    }
}