package ru.yandex.practicum.sleeptracker.analysis;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;

import java.util.List;
import java.util.function.Function;

/**
 * Контракт аналитической функции, вычисляющей одну метрику
 * на основе сессий сна.
 *
 * <p>Реализации не должны изменять исходные данные,
 * выполнять операции ввода-вывода или зависеть от изменяемого
 * состояния предыдущих вычислений.
 *
 * @param <T> тип результата аналитического вычисления
 */
@FunctionalInterface
public interface SleepAnalysis<T>
        extends Function<List<SleepingSession>, SleepAnalysisResult<T>> {

    /**
     * Вычисляет аналитическую метрику.
     *
     * @param sessions исходные сессии сна, не равные {@code null}
     * @return результат вычисления с описанием метрики
     */
    @Override
    SleepAnalysisResult<T> apply(List<SleepingSession> sessions);
}