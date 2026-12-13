package ru.yandex.practicum.sleeptracker.loader;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;

/**
 * Преобразует текстовые записи журнала сна в доменные объекты.
 *
 * <p>Ожидает три значения, разделённые точкой с запятой:
 * начало сессии, окончание сессии и качество сна.
 * Двузначный год интерпретируется в диапазоне 2000–2099.
 */
public final class SleepingSessionParser {

    private static final String DELIMITER = ";";

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.uu HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    /**
     * @param line запись журнала сна
     * @return сессия сна, сформированная из переданной записи
     * @throws NullPointerException если запись равна {@code null}
     * @throws IllegalArgumentException если запись имеет неверный формат
     *                                  или нарушает инварианты сессии сна
     */
    public SleepingSession parse(String line) {

        Objects.requireNonNull(line, "Запись не может быть null");

        String[] parts = line.split(DELIMITER, -1);

        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "Запись должна содержать три значения"
            );
        }

        try {
            LocalDateTime startTime =
                    LocalDateTime.parse(parts[0], DATE_TIME_FORMATTER);

            LocalDateTime endTime =
                    LocalDateTime.parse(parts[1], DATE_TIME_FORMATTER);

            SleepQuality quality = SleepQuality.valueOf(parts[2]);

            return new SleepingSession(startTime, endTime, quality);

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Некорректный формат даты или времени", e
            );
        }
    }
}