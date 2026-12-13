package ru.yandex.practicum.sleeptracker.analysis;

import org.junit.jupiter.api.Test;

import ru.yandex.practicum.sleeptracker.model.Chronotype;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SleepAnalysisResultTest {

    // Проверка хранения результатов различных типов.

    @Test
    void shouldStoreLongResultIncludingZero() {
        String description = "Количество сессий сна";

        SleepAnalysisResult<Long> result =
                new SleepAnalysisResult<>(description, 0L);

        assertEquals(description, result.description());
        assertEquals(0L, result.value());
    }

    @Test
    void shouldStoreDoubleResult() {
        String description = "Средняя продолжительность сна";

        SleepAnalysisResult<Double> result =
                new SleepAnalysisResult<>(description, 396.25);

        assertEquals(description, result.description());
        assertEquals(396.25, result.value(), 0.000001);
    }

    @Test
    void shouldStoreChronotypeResult() {
        String description = "Хронотип пользователя";

        SleepAnalysisResult<Chronotype> result =
                new SleepAnalysisResult<>(
                        description,
                        Chronotype.OWL
                );

        assertEquals(description, result.description());
        assertEquals(Chronotype.OWL, result.value());
    }

    // Проверка обязательных компонентов результата.

    @Test
    void shouldRejectNullDescription() {
        assertThrows(
                NullPointerException.class,
                () -> new SleepAnalysisResult<>(null, 10L)
        );
    }

    @Test
    void shouldRejectNullValue() {
        assertThrows(
                NullPointerException.class,
                () -> new SleepAnalysisResult<Long>(
                        "Количество сессий сна",
                        null
                )
        );
    }

    // Проверка содержимого описания метрики.

    @Test
    void shouldRejectEmptyDescription() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SleepAnalysisResult<>("", 10L)
        );
    }

    @Test
    void shouldRejectBlankDescription() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SleepAnalysisResult<>(" \t\n ", 10L)
        );
    }
}