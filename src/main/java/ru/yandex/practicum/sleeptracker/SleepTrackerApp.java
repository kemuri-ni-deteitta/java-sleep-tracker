package ru.yandex.practicum.sleeptracker;

import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.basic.SessionCountAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.basic.MinDurationAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.basic.MaxDurationAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.basic.AverageDurationAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.basic.BadQualityCountAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.night.SleeplessNightsAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.night.ChronotypeAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.night.NightSleepAnalyzer;
import ru.yandex.practicum.sleeptracker.loader.SleepLogLoader;
import ru.yandex.practicum.sleeptracker.loader.SleepingSessionParser;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Точка входа приложения анализа журнала сна.
 *
 * <p>Объединяет компоненты загрузки и аналитики,
 * управляет последовательностью их выполнения
 * и выводит результаты вычислений.
 */
public final class SleepTrackerApp {

    private static final List<SleepAnalysis<?>> ANALYSES = createAnalyses();

    private SleepTrackerApp() {
    }

    /**
     * Загружает журнал сна и последовательно выполняет
     * зарегистрированные аналитические функции.
     *
     * @param args аргументы командной строки;
     *             ожидается один аргумент с путём к журналу сна
     */
    public static void main(String[] args) {

        if (args.length != 1) {
            System.err.println("Укажите путь к файлу журнала сна.");
            return;
        }

        SleepingSessionParser parser = new SleepingSessionParser();
        SleepLogLoader loader = new SleepLogLoader(parser);

        List<SleepingSession> sessions;

        try {
            Path path = Path.of(args[0]);
            sessions = loader.load(path);

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Ошибка загрузки журнала сна: " + e.getMessage());
            return;
        }

        // Для пустого журнала метрики продолжительности не определены.
        // Не запускаем аналитику, чтобы избежать некорректных результатов.
        if (sessions.isEmpty()) {
            System.out.println("Журнал сна не содержит записей.");
            return;
        }

        ANALYSES.stream()
                .map(analysis -> analysis.apply(sessions))
                .forEachOrdered(result -> System.out.printf(
                        "%s: %s%n",
                        result.description(),
                        result.value()
                ));
    }

    /**
     * Формирует список аналитических функций в порядке их выполнения.
     *
     * <p>Компоненты ночной аналитики используют общий экземпляр
     * {@link NightSleepAnalyzer}, не сохраняющий состояние вычислений.
     *
     * @return неизменяемый список аналитических функций
     */
    private static List<SleepAnalysis<?>> createAnalyses() {

        NightSleepAnalyzer nightSleepAnalyzer = new NightSleepAnalyzer();

        return List.of(
                new SessionCountAnalysis(),
                new MinDurationAnalysis(),
                new MaxDurationAnalysis(),
                new AverageDurationAnalysis(),
                new BadQualityCountAnalysis(),
                new SleeplessNightsAnalysis(nightSleepAnalyzer),
                new ChronotypeAnalysis(nightSleepAnalyzer)
        );
    }
}