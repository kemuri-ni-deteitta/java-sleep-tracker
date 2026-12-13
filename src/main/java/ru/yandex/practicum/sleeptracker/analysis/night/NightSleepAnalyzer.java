package ru.yandex.practicum.sleeptracker.analysis.night;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Подготавливает данные о календарных ночах
 * для анализа бессонных ночей и хронотипа.
 *
 * <p>Ночным считается интервал с 00:00 включительно
 * до 06:00 исключительно. Сессии относятся к ночи
 * при наличии пересечения положительной продолжительности.
 */
public final class NightSleepAnalyzer {

    private static final LocalTime NIGHT_START = LocalTime.MIDNIGHT;
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);

    /**
     * Группирует сессии сна по календарным ночам.
     *
     * <p>Каждая сессия относится ко всем ночным интервалам,
     * с которыми она пересекается. Дневные сессии,
     * не пересекающие ночные интервалы, исключаются.
     *
     * <p>Несколько сессий одной ночи объединяются в один
     * объект {@link NightSleep}. Его временные границы
     * определяются по наиболее раннему засыпанию и наиболее
     * позднему пробуждению независимо от промежуточных
     * периодов бодрствования.
     *
     * @param sessions исходные сессии сна
     * @return неизменяемый список ночей со сном
     *         в хронологическом порядке, без повторения дат
     * @throws NullPointerException если список равен {@code null}
     */
    List<NightSleep> findNightSleeps(List<SleepingSession> sessions) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        // Формируем пары «дата ночи — сессия сна».
        // Перебор всех календарных дат позволяет учитывать сессии,
        // пересекающие несколько ночных интервалов.
        // TreeMap обеспечивает хронологический порядок групп.
        Map<LocalDate, List<SleepingSession>> sessionsByNight = sessions.stream()
                .flatMap(session -> session.startTime().toLocalDate()
                        .datesUntil(session.endTime().toLocalDate().plusDays(1))
                        .filter(date -> overlapsNight(session, date))
                        .map(date -> Map.entry(date, session)))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        TreeMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())
                ));

        // Объединяем сессии каждой ночи в единое представление,
        // чтобы повторные засыпания не учитывались как отдельные ночи.
        return sessionsByNight.entrySet().stream()
                .map(entry -> {
                    List<SleepingSession> nightSessions = entry.getValue();

                    // Определяем внешние границы ночного сна.
                    // Интервал между ними может включать периоды
                    // бодрствования и не равен фактической длительности сна.
                    // Каждая группа содержит хотя бы одну сессию,
                    // поэтому результаты min() и max() не могут быть пустыми.
                    LocalDateTime startTime = nightSessions.stream()
                            .map(SleepingSession::startTime)
                            .min(Comparator.naturalOrder())
                            .orElseThrow();

                    LocalDateTime endTime = nightSessions.stream()
                            .map(SleepingSession::endTime)
                            .max(Comparator.naturalOrder())
                            .orElseThrow();

                    return new NightSleep(entry.getKey(), startTime, endTime);
                })
                .toList();
    }

    /**
     * Определяет даты ночных интервалов, полностью входящих
     * в период логирования.
     *
     * <p>Период логирования ограничен временем засыпания первой
     * сессии и временем пробуждения последней сессии.
     *
     * <p>Учитываются только ночи, интервал которых с 00:00 до 06:00
     * полностью входит в период наблюдения. Неполные пограничные
     * ночи исключаются, поскольку данных для их достоверного
     * анализа недостаточно.
     *
     * <p>Результат включает все полностью наблюдаемые ночи
     * независимо от наличия зарегистрированных сессий сна.
     * Используется для последующего определения бессонных ночей.
     *
     * @param sessions сессии в исходном хронологическом порядке
     * @return неизменяемый список дат в хронологическом порядке;
     *         пустой список при отсутствии сессий
     * @throws NullPointerException если список равен {@code null}
     */
    List<LocalDate> findCompleteNightDates(List<SleepingSession> sessions) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

        if (sessions.isEmpty()) {
            return List.of();
        }

        // Границы периода наблюдения определяются первой и последней
        // записями, поскольку исходный журнал хронологически упорядочен.
        LocalDateTime loggingStart = sessions.get(0).startTime();
        LocalDateTime loggingEnd = sessions.get(sessions.size() - 1).endTime();

        // Генерируем все календарные даты периода наблюдения,
        // включая даты без зарегистрированных сессий сна.
        // Смещение конечной даты на один день компенсирует
        // исключающую правую границу datesUntil().
        return loggingStart.toLocalDate()
                .datesUntil(loggingEnd.toLocalDate().plusDays(1))

                // Исключаем неполные пограничные ночи:
                // начало ночи не должно предшествовать началу наблюдения,
                // а окончание — выходить за его пределы.
                .filter(date -> !date.atTime(NIGHT_START).isBefore(loggingStart)
                        && !date.atTime(NIGHT_END).isAfter(loggingEnd))
                .toList();
    }

    /**
     * Проверяет, пересекается ли сессия сна с ночным интервалом
     * указанной календарной даты.
     *
     * <p>Пересечение должно иметь положительную продолжительность.
     * Совпадение только граничных моментов не считается ночным сном.
     *
     * @param session проверяемая сессия сна
     * @param date календарная дата ночного интервала
     * @return {@code true} при наличии пересечения, иначе {@code false}
     */
    private boolean overlapsNight(SleepingSession session, LocalDate date) {
        LocalDateTime nightStart = date.atTime(NIGHT_START);
        LocalDateTime nightEnd = date.atTime(NIGHT_END);

        return session.startTime().isBefore(nightEnd)
                && session.endTime().isAfter(nightStart);
    }
}