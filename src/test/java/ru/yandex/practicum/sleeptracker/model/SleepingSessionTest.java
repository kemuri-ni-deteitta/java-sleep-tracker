package ru.yandex.practicum.sleeptracker.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SleepingSessionTest {

    private static final LocalDateTime START_TIME =
            LocalDateTime.of(2025, 10, 1, 23, 0);

    private static final LocalDateTime END_TIME =
            LocalDateTime.of(2025, 10, 2, 7, 0);

    // Создание объекта и проверка его компонентов.

    @Test
    void shouldCreateSessionWhenAllComponentsAreValid() {
        SleepingSession session = new SleepingSession(
                START_TIME,
                END_TIME,
                SleepQuality.GOOD
        );

        assertEquals(START_TIME, session.startTime());
        assertEquals(END_TIME, session.endTime());
        assertEquals(SleepQuality.GOOD, session.quality());
    }

    // Вычисление продолжительности сна.

    @Test
    void shouldCalculateDurationOfDaytimeSession() {
        SleepingSession session = new SleepingSession(
                LocalDateTime.of(2025, 10, 1, 14, 0),
                LocalDateTime.of(2025, 10, 1, 15, 30),
                SleepQuality.NORMAL
        );

        Duration actual = session.duration();

        assertEquals(Duration.ofMinutes(90), actual);
    }

    @Test
    void shouldCalculateDurationAcrossMidnight() {
        SleepingSession session = new SleepingSession(
                START_TIME,
                END_TIME,
                SleepQuality.GOOD
        );

        Duration actual = session.duration();

        assertEquals(Duration.ofHours(8), actual);
    }

    @Test
    void shouldCalculateDurationAcrossYearBoundary() {
        SleepingSession session = new SleepingSession(
                LocalDateTime.of(2025, 12, 31, 23, 0),
                LocalDateTime.of(2026, 1, 1, 2, 0),
                SleepQuality.NORMAL
        );

        Duration actual = session.duration();

        assertEquals(Duration.ofHours(3), actual);
    }

    // Проверка положительной продолжительности сессии.

    @Test
    void shouldRejectSessionWhenDurationIsZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SleepingSession(
                        START_TIME,
                        START_TIME,
                        SleepQuality.GOOD
                )
        );
    }

    @Test
    void shouldRejectSessionWhenEndTimeIsBeforeStartTime() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SleepingSession(
                        END_TIME,
                        START_TIME,
                        SleepQuality.GOOD
                )
        );
    }

    // Проверка отсутствия null в компонентах.

    @Test
    void shouldRejectNullStartTime() {
        assertThrows(
                NullPointerException.class,
                () -> new SleepingSession(
                        null,
                        END_TIME,
                        SleepQuality.GOOD
                )
        );
    }

    @Test
    void shouldRejectNullEndTime() {
        assertThrows(
                NullPointerException.class,
                () -> new SleepingSession(
                        START_TIME,
                        null,
                        SleepQuality.GOOD
                )
        );
    }

    @Test
    void shouldRejectNullQuality() {
        assertThrows(
                NullPointerException.class,
                () -> new SleepingSession(
                        START_TIME,
                        END_TIME,
                        null
                )
        );
    }
}