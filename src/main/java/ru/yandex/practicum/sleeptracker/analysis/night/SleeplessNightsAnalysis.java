package ru.yandex.practicum.sleeptracker.analysis.night;

import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Подсчитывает бессонные ночи за период логирования.
 *
 * <p>Бессонной считается полностью наблюдаемая ночь,
 * с которой не пересекается ни одна сессия сна.
 * Неполные пограничные ночи не учитываются.
 */
public final class SleeplessNightsAnalysis
        implements SleepAnalysis<Long> {

    private final NightSleepAnalyzer nightSleepAnalyzer;

    public SleeplessNightsAnalysis(NightSleepAnalyzer nightSleepAnalyzer) {
        this.nightSleepAnalyzer = Objects.requireNonNull(
                nightSleepAnalyzer, "Анализатор ночного сна не может быть null"
        );
    }

    @Override
    public SleepAnalysisResult<Long> apply(
            List<SleepingSession> sessions
    ) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        // Используем множество дат ночей со сном для проверки
        // принадлежности без повторного обхода списка NightSleep.
        Set<LocalDate> nightsWithSleep = nightSleepAnalyzer
                .findNightSleeps(sessions)
                .stream()
                .map(NightSleep::date)
                .collect(Collectors.toSet());

        // Сравниваем только полностью наблюдаемые ночи,
        // чтобы не учитывать неполные интервалы как бессонные.
        long sleeplessNights = nightSleepAnalyzer
                .findCompleteNightDates(sessions)
                .stream()
                .filter(date -> !nightsWithSleep.contains(date))
                .count();

        return new SleepAnalysisResult<>(
                "Количество бессонных ночей",
                sleeplessNights
        );
    }
}