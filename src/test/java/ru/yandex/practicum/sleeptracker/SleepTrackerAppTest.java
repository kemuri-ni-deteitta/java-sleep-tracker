package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Проверяет совместную работу компонентов приложения:
 * загрузку журнала, выполнение аналитических функций
 * и вывод результатов.
 */
@Execution(ExecutionMode.SAME_THREAD)
@ResourceLock(Resources.SYSTEM_OUT)
@ResourceLock(Resources.SYSTEM_ERR)
class SleepTrackerAppTest {

    @TempDir
    Path tempDir;

    // Проверка полного сценария выполнения приложения.

    @Test
    void shouldPrintAllAnalysisResultsWhenLogIsValid() throws IOException {
        Path file = createLogFile(List.of(
                "01.10.25 22:15;02.10.25 08:00;GOOD",
                "02.10.25 23:00;03.10.25 08:00;NORMAL",
                "03.10.25 14:30;03.10.25 15:20;NORMAL",
                "03.10.25 23:30;04.10.25 06:20;BAD"
        ));

        List<String> expected = List.of(
                "Общее количество сессий сна: 4",
                "Минимальная продолжительность сна (мин): 50",
                "Максимальная продолжительность сна (мин): 585",
                "Средняя продолжительность сна (мин): 396.25",
                "Количество сессий плохого качества: 1",
                "Количество бессонных ночей: 0",
                "Хронотип пользователя: PIGEON"
        );

        ConsoleOutput actual = runApp(file.toString());

        assertEquals(expected, actual.stdout().lines().toList());
        assertTrue(actual.stderr().isEmpty());
    }

    @Test
    void shouldPrintOwlChronotypeAndSleeplessNight() throws IOException {
        Path file = createLogFile(List.of(
                "01.10.25 23:30;02.10.25 10:00;GOOD",
                "04.10.25 00:30;04.10.25 10:30;NORMAL"
        ));

        List<String> expected = List.of(
                "Общее количество сессий сна: 2",
                "Минимальная продолжительность сна (мин): 600",
                "Максимальная продолжительность сна (мин): 630",
                "Средняя продолжительность сна (мин): 615.0",
                "Количество сессий плохого качества: 0",
                "Количество бессонных ночей: 1",
                "Хронотип пользователя: OWL"
        );

        ConsoleOutput actual = runApp(file.toString());

        assertEquals(expected, actual.stdout().lines().toList());
        assertTrue(actual.stderr().isEmpty());
    }

    // Проверка обработки пустого журнала.

    @Test
    void shouldPrintMessageWhenLogIsEmpty() throws IOException {
        Path file = createLogFile(List.of());

        ConsoleOutput actual = runApp(file.toString());

        assertEquals(
                List.of("Журнал сна не содержит записей."),
                actual.stdout().lines().toList()
        );

        assertTrue(actual.stderr().isEmpty());
    }

    // Проверка ошибок загрузки журнала.

    @Test
    void shouldReportErrorWhenFileDoesNotExist() {
        Path file = tempDir.resolve("nonexistent.txt");

        ConsoleOutput actual = runApp(file.toString());

        assertTrue(actual.stdout().isEmpty());

        assertTrue(
                actual.stderr().startsWith(
                        "Ошибка загрузки журнала сна:"
                )
        );
    }

    @Test
    void shouldReportInvalidLineWithoutPrintingAnalysis()
            throws IOException {

        Path file = createLogFile(List.of(
                "01.10.25 22:15;02.10.25 08:00;GOOD",
                "INVALID_LINE",
                "03.10.25 23:30;04.10.25 06:20;BAD"
        ));

        ConsoleOutput actual = runApp(file.toString());

        assertTrue(actual.stdout().isEmpty());

        assertTrue(
                actual.stderr().contains(
                        "Ошибка загрузки журнала сна: Ошибка в строке 2:"
                )
        );
    }

    // Проверка аргументов командной строки.

    @Test
    void shouldReportErrorWhenArgumentsAreMissing() {
        ConsoleOutput actual = runApp();

        assertTrue(actual.stdout().isEmpty());

        assertEquals(
                List.of("Укажите путь к файлу журнала сна."),
                actual.stderr().lines().toList()
        );
    }

    @Test
    void shouldReportErrorWhenTooManyArgumentsAreProvided() {
        ConsoleOutput actual = runApp(
                "sleep_log.txt",
                "another_log.txt"
        );

        assertTrue(actual.stdout().isEmpty());

        assertEquals(
                List.of("Укажите путь к файлу журнала сна."),
                actual.stderr().lines().toList()
        );
    }

    @Test
    void shouldReportErrorWhenPathIsInvalid() {
        String invalidPath = "sleep\0log.txt";

        ConsoleOutput actual = runApp(invalidPath);

        assertTrue(actual.stdout().isEmpty());

        assertTrue(
                actual.stderr().startsWith(
                        "Ошибка загрузки журнала сна:"
                )
        );
    }

    /**
     * Создаёт временный журнал сна в кодировке UTF-8.
     */
    private Path createLogFile(List<String> lines) throws IOException {
        Path file = tempDir.resolve("sleep_log.txt");

        return Files.write(
                file,
                lines,
                StandardCharsets.UTF_8
        );
    }

    /**
     * Запускает приложение с переданными аргументами
     * и перехватывает стандартный вывод и поток ошибок.
     *
     * <p>Исходные потоки восстанавливаются независимо
     * от результата выполнения приложения.
     */
    private ConsoleOutput runApp(String... args) {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();

        try (
                PrintStream testOut = new PrintStream(
                        stdout, true, StandardCharsets.UTF_8
                );

                PrintStream testErr = new PrintStream(
                        stderr, true, StandardCharsets.UTF_8
                )
        ) {
            try {
                System.setOut(testOut);
                System.setErr(testErr);

                SleepTrackerApp.main(args);

                testOut.flush();
                testErr.flush();

                return new ConsoleOutput(
                        stdout.toString(StandardCharsets.UTF_8),
                        stderr.toString(StandardCharsets.UTF_8)
                );

            } finally {
                System.setOut(originalOut);
                System.setErr(originalErr);
            }
        }
    }

    /**
     * Хранит содержимое стандартного вывода и потока ошибок
     * после выполнения приложения.
     */
    private record ConsoleOutput(
            String stdout,
            String stderr
    ) {
    }
}