package ru.yandex.practicum.sleeptracker.loader;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SleepingSessionParserTest {

    private final SleepingSessionParser parser =
            new SleepingSessionParser();

    // Проверка преобразования корректных записей.

    @Test
    void shouldParseValidNightSession() {
        String line = "01.10.25 22:15;02.10.25 08:00;GOOD";

        SleepingSession actual = parser.parse(line);

        assertEquals(
                LocalDateTime.of(2025, 10, 1, 22, 15),
                actual.startTime()
        );

        assertEquals(
                LocalDateTime.of(2025, 10, 2, 8, 0),
                actual.endTime()
        );

        assertEquals(SleepQuality.GOOD, actual.quality());
    }

    @Test
    void shouldParseValidDaytimeSession() {
        String line = "03.10.25 14:30;03.10.25 15:20;NORMAL";

        SleepingSession actual = parser.parse(line);

        assertEquals(
                LocalDateTime.of(2025, 10, 3, 14, 30),
                actual.startTime()
        );

        assertEquals(
                LocalDateTime.of(2025, 10, 3, 15, 20),
                actual.endTime()
        );

        assertEquals(SleepQuality.NORMAL, actual.quality());
    }

    @Test
    void shouldParseBadQualitySession() {
        String line = "03.10.25 23:30;04.10.25 06:20;BAD";

        SleepingSession actual = parser.parse(line);

        assertEquals(SleepQuality.BAD, actual.quality());
    }

    // Проверка календарных дат и диапазона двузначного года.

    @Test
    void shouldParseLeapYearDate() {
        String line = "29.02.24 22:00;01.03.24 06:00;GOOD";

        SleepingSession actual = parser.parse(line);

        assertEquals(
                LocalDateTime.of(2024, 2, 29, 22, 0),
                actual.startTime()
        );

        assertEquals(
                LocalDateTime.of(2024, 3, 1, 6, 0),
                actual.endTime()
        );
    }

    @Test
    void shouldInterpretYear00As2000() {
        String line = "01.01.00 22:00;02.01.00 06:00;GOOD";

        SleepingSession actual = parser.parse(line);

        assertEquals(2000, actual.startTime().getYear());
        assertEquals(2000, actual.endTime().getYear());
    }

    @Test
    void shouldInterpretYear99As2099() {
        String line = "01.01.99 22:00;02.01.99 06:00;GOOD";

        SleepingSession actual = parser.parse(line);

        assertEquals(2099, actual.startTime().getYear());
        assertEquals(2099, actual.endTime().getYear());
    }

    // Проверка строгой валидации даты и времени.

    @Test
    void shouldRejectFebruary29InNonLeapYear() {
        String line = "29.02.25 22:00;01.03.25 06:00;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectInvalidEndDate() {
        String line = "30.04.25 22:00;31.04.25 06:00;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectInvalidTime() {
        String line = "01.10.25 24:00;02.10.25 08:00;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectInvalidDateFormat() {
        String line = "2025-10-01 22:15;02.10.25 08:00;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    // Проверка структуры записи и обязательных полей.

    @Test
    void shouldRejectLineWithMissingField() {
        String line = "01.10.25 22:15;02.10.25 08:00";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectLineWithExtraField() {
        String line = "01.10.25 22:15;02.10.25 08:00;GOOD;EXTRA";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectEmptyStartTime() {
        String line = ";02.10.25 08:00;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectEmptyEndTime() {
        String line = "01.10.25 22:15;;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectEmptyQuality() {
        String line = "01.10.25 22:15;02.10.25 08:00;";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    // Проверка допустимых значений качества сна.

    @Test
    void shouldRejectUnknownSleepQuality() {
        String line = "01.10.25 22:15;02.10.25 08:00;EXCELLENT";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectLowercaseSleepQuality() {
        String line = "01.10.25 22:15;02.10.25 08:00;good";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    // Проверка доменных инвариантов после преобразования записи.

    @Test
    void shouldRejectSessionWithZeroDuration() {
        String line = "01.10.25 22:15;01.10.25 22:15;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    @Test
    void shouldRejectSessionWithNegativeDuration() {
        String line = "01.10.25 22:15;01.10.25 21:00;GOOD";

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line)
        );
    }

    // Проверка отсутствующей записи.

    @Test
    void shouldRejectEmptyLine() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("")
        );
    }

    @Test
    void shouldRejectNullLine() {
        assertThrows(
                NullPointerException.class,
                () -> parser.parse(null)
        );
    }
}