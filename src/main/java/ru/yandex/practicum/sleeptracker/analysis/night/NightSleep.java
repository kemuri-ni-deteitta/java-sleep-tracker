package ru.yandex.practicum.sleeptracker.analysis.night;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Представление календарной ночи, пересекаемой одной
 * или несколькими сессиями сна.
 *
 * <p>Границы определяются по наиболее раннему засыпанию
 * и наиболее позднему пробуждению среди этих сессий.
 * Интервал может включать периоды бодрствования.
 *
 * @param date дата ночного интервала с 00:00 до 06:00
 * @param startTime наиболее раннее время засыпания
 * @param endTime наиболее позднее время пробуждения
 */
record NightSleep(
        LocalDate date,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}