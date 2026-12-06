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
     * Группирует сессии по пересекаемым ночным интервалам.
     *
     * @param sessions исходные сессии сна
     * @return неизменяемый список ночей со сном
     *         в хронологическом порядке, без повторения дат
     * @throws NullPointerException если список равен {@code null}
     */
    List<NightSleep> findNightSleeps(List<SleepingSession> sessions) {
        Objects.requireNonNull(sessions, "Список сессий не может быть null");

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

        return sessionsByNight.entrySet().stream()
                .map(entry -> {
                    List<SleepingSession> nightSessions = entry.getValue();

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

        LocalDateTime loggingStart = sessions.get(0).startTime();
        LocalDateTime loggingEnd = sessions.get(sessions.size() - 1).endTime();

        return loggingStart.toLocalDate()
                .datesUntil(loggingEnd.toLocalDate().plusDays(1))
                .filter(date -> !date.atTime(NIGHT_START).isBefore(loggingStart)
                        && !date.atTime(NIGHT_END).isAfter(loggingEnd))
                .toList();
    }

    private boolean overlapsNight(SleepingSession session, LocalDate date) {
        LocalDateTime nightStart = date.atTime(NIGHT_START);
        LocalDateTime nightEnd = date.atTime(NIGHT_END);

        return session.startTime().isBefore(nightEnd)
                && session.endTime().isAfter(nightStart);
    }
}