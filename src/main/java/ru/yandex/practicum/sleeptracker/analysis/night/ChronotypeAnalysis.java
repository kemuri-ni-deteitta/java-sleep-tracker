package ru.yandex.practicum.sleeptracker.analysis.night;

import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysis;
import ru.yandex.practicum.sleeptracker.analysis.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.model.Chronotype;
import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Определяет преобладающий хронотип пользователя
 * по временным характеристикам ночного сна.
 *
 * <p>Каждая календарная ночь со сном классифицируется
 * независимо от количества относящихся к ней сессий.
 * Дневные сессии и бессонные ночи не участвуют
 * в определении хронотипа.
 *
 * <p>При отсутствии ночного сна или равенстве максимального
 * количества ночей нескольких категорий возвращается
 * {@link Chronotype#PIGEON}.
 */
public final class ChronotypeAnalysis
        implements SleepAnalysis<Chronotype> {

    private static final LocalTime OWL_BEDTIME = LocalTime.of(23, 0);
    private static final LocalTime OWL_WAKE_TIME = LocalTime.of(9, 0);

    private static final LocalTime LARK_BEDTIME = LocalTime.of(22, 0);
    private static final LocalTime LARK_WAKE_TIME = LocalTime.of(7, 0);

    private final NightSleepAnalyzer nightSleepAnalyzer;

    public ChronotypeAnalysis(NightSleepAnalyzer nightSleepAnalyzer) {
        this.nightSleepAnalyzer = Objects.requireNonNull(
                nightSleepAnalyzer, "Анализатор ночного сна не может быть null"
        );
    }

    @Override
    public SleepAnalysisResult<Chronotype> apply(
            List<SleepingSession> sessions
    ) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        // Классифицируем каждую календарную ночь и подсчитываем
        // количество ночей каждой категории хронотипа.
        Map<Chronotype, Long> counts = nightSleepAnalyzer
                .findNightSleeps(sessions)
                .stream()
                .map(this::classifyNight)
                .collect(Collectors.groupingBy(
                        chronotype -> chronotype,
                        Collectors.counting()
                ));

        Chronotype chronotype = determineDominantChronotype(counts);

        return new SleepAnalysisResult<>(
                "Хронотип пользователя",
                chronotype
        );
    }

    /**
     * Классифицирует отдельную ночь по наиболее раннему
     * засыпанию и наиболее позднему пробуждению.
     *
     * <p>Временные пороги засыпания относятся к предыдущей
     * календарной дате, а пороги пробуждения — к дате ночи.
     * Граничные значения не включаются в категории
     * совы и жаворонка.
     *
     * @param night временные характеристики ночного сна
     * @return хронотип отдельной ночи
     */
    private Chronotype classifyNight(NightSleep night) {
        LocalDate date = night.date();
        LocalDate previousDate = date.minusDays(1);

        // Сравниваем полные даты и время, чтобы корректно
        // классифицировать засыпание после полуночи.
        if (night.startTime().isAfter(previousDate.atTime(OWL_BEDTIME))
                && night.endTime().isAfter(date.atTime(OWL_WAKE_TIME))) {
            return Chronotype.OWL;
        }

        if (night.startTime().isBefore(previousDate.atTime(LARK_BEDTIME))
                && night.endTime().isBefore(date.atTime(LARK_WAKE_TIME))) {
            return Chronotype.LARK;
        }

        return Chronotype.PIGEON;
    }

    /**
     * Определяет итоговый хронотип по количеству ночей
     * каждой категории.
     *
     * <p>Сова или жаворонок выбираются только при строгом
     * количественном превосходстве над обеими остальными
     * категориями. При равенстве лидирующих категорий
     * результатом считается голубь.
     *
     * @param counts количество ночей по категориям хронотипа
     * @return итоговый хронотип пользователя
     */
    private Chronotype determineDominantChronotype(
            Map<Chronotype, Long> counts
    ) {
        long owls = counts.getOrDefault(Chronotype.OWL, 0L);
        long larks = counts.getOrDefault(Chronotype.LARK, 0L);
        long pigeons = counts.getOrDefault(Chronotype.PIGEON, 0L);

        if (owls > larks && owls > pigeons) {
            return Chronotype.OWL;
        }

        if (larks > owls && larks > pigeons) {
            return Chronotype.LARK;
        }

        return Chronotype.PIGEON;
    }
}