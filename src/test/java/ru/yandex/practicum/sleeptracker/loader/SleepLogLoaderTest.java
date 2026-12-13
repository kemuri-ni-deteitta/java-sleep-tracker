package ru.yandex.practicum.sleeptracker.loader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.model.SleepQuality;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SleepLogLoaderTest {

    @TempDir
    Path tempDir;

    private final SleepLogLoader loader =
            new SleepLogLoader(new SleepingSessionParser());

    // Проверка загрузки корректных данных.

    @Test
    void shouldLoadAllSessionsFromValidFile() throws IOException {
        Path file = createLogFile(List.of(
                "01.10.25 22:15;02.10.25 08:00;GOOD",
                "02.10.25 23:00;03.10.25 08:00;NORMAL",
                "03.10.25 14:30;03.10.25 15:20;NORMAL",
                "03.10.25 23:30;04.10.25 06:20;BAD"
        ));

        List<SleepingSession> expected = List.of(
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 1, 22, 15),
                        LocalDateTime.of(2025, 10, 2, 8, 0),
                        SleepQuality.GOOD
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 2, 23, 0),
                        LocalDateTime.of(2025, 10, 3, 8, 0),
                        SleepQuality.NORMAL
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 14, 30),
                        LocalDateTime.of(2025, 10, 3, 15, 20),
                        SleepQuality.NORMAL
                ),
                new SleepingSession(
                        LocalDateTime.of(2025, 10, 3, 23, 30),
                        LocalDateTime.of(2025, 10, 4, 6, 20),
                        SleepQuality.BAD
                )
        );

        List<SleepingSession> actual = loader.load(file);

        assertEquals(expected, actual);
    }

    @Test
    void shouldPreserveOriginalOrderOfSessions() throws IOException {
        Path file = createLogFile(List.of(
                "03.10.25 14:30;03.10.25 15:20;NORMAL",
                "01.10.25 22:15;02.10.25 08:00;GOOD"
        ));

        List<SleepingSession> actual = loader.load(file);

        assertEquals(2, actual.size());

        assertEquals(
                LocalDateTime.of(2025, 10, 3, 14, 30),
                actual.get(0).startTime()
        );

        assertEquals(
                LocalDateTime.of(2025, 10, 1, 22, 15),
                actual.get(1).startTime()
        );
    }

    @Test
    void shouldReturnEmptyListWhenFileIsEmpty() throws IOException {
        Path file = createLogFile(List.of());

        List<SleepingSession> actual = loader.load(file);

        assertTrue(actual.isEmpty());
    }

    // Проверка обработки некорректных записей.

    @Test
    void shouldReportFirstInvalidLineNumber() throws IOException {
        Path file = createLogFile(List.of(
                "01.10.25 22:15;02.10.25 08:00;GOOD",
                "INVALID_LINE",
                "ANOTHER_INVALID_LINE"
        ));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(file)
        );

        assertTrue(
                exception.getMessage().contains("Ошибка в строке 2:")
        );

        assertTrue(
                exception.getCause() instanceof IllegalArgumentException
        );
    }

    @Test
    void shouldRejectEmptyLineInsideFile() throws IOException {
        Path file = createLogFile(List.of(
                "01.10.25 22:15;02.10.25 08:00;GOOD",
                "",
                "02.10.25 23:00;03.10.25 08:00;NORMAL"
        ));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(file)
        );

        assertTrue(
                exception.getMessage().contains("Ошибка в строке 2:")
        );
    }

    // Проверка ошибок файловой системы.

    @Test
    void shouldThrowIOExceptionWhenFileDoesNotExist() {
        Path file = tempDir.resolve("nonexistent.txt");

        assertThrows(
                IOException.class,
                () -> loader.load(file)
        );
    }

    // Проверка контракта возвращаемой коллекции.

    @Test
    void shouldReturnUnmodifiableList() throws IOException {
        Path file = createLogFile(List.of(
                "01.10.25 22:15;02.10.25 08:00;GOOD"
        ));

        List<SleepingSession> actual = loader.load(file);

        assertThrows(
                UnsupportedOperationException.class,
                () -> actual.add(actual.get(0))
        );
    }

    // Проверка обязательных зависимостей и аргументов.

    @Test
    void shouldRejectNullPath() {
        assertThrows(
                NullPointerException.class,
                () -> loader.load(null)
        );
    }

    @Test
    void shouldRejectNullParser() {
        assertThrows(
                NullPointerException.class,
                () -> new SleepLogLoader(null)
        );
    }

    /**
     * Создаёт временный журнал сна в кодировке UTF-8
     * с переданными текстовыми записями.
     */
    private Path createLogFile(List<String> lines) throws IOException {
        Path file = tempDir.resolve("sleep_log.txt");

        return Files.write(
                file,
                lines,
                StandardCharsets.UTF_8
        );
    }
}