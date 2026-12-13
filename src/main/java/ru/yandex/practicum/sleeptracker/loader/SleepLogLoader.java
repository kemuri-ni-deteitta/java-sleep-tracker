package ru.yandex.practicum.sleeptracker.loader;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Загружает журнал сна из файла, преобразуя его записи
 * в доменные объекты с сохранением исходного порядка.
 *
 * <p>При обнаружении некорректной записи загрузка прерывается.
 * Частично загруженные данные не возвращаются.
 */
public final class SleepLogLoader {

    private final SleepingSessionParser parser;

    public SleepLogLoader(SleepingSessionParser parser) {
        this.parser = Objects.requireNonNull(
                parser, "Парсер не может быть null"
        );
    }

    /**
     * Загружает журнал сна в кодировке UTF-8.
     *
     * @param path путь к исходному файлу
     * @return неизменяемый список сессий в порядке записей файла;
     *         пустой список, если файл не содержит записей
     * @throws NullPointerException если путь равен {@code null}
     * @throws IOException если файл не удалось прочитать
     * @throws IllegalArgumentException если обнаружена некорректная запись;
     *                                  сообщение содержит номер строки
     */
    public List<SleepingSession> load(Path path) throws IOException {

        Objects.requireNonNull(path, "Путь к файлу не может быть null");

        List<String> lines = Files.readAllLines(
                path, StandardCharsets.UTF_8
        );

        return IntStream.range(0, lines.size())
                .mapToObj(index -> {
                    try {
                        return parser.parse(lines.get(index));

                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException(
                                "Ошибка в строке " + (index + 1)
                                        + ": " + e.getMessage(), e
                        );
                    }
                })
                .toList();
    }
}