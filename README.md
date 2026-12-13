# Sleep Tracker Analyzer

**Консольное Java-приложение для анализа журнала сна**

Учебный проект курса Java-разработки Яндекс Практикума. Приложение обрабатывает данные умных часов, рассчитывает статистику сна и определяет преобладающий хронотип пользователя.

`Java 21` · `Stream API` · `Java Time API` · `JUnit 5` · `GitHub Actions`

---

## Содержание

- [О проекте](#о-проекте)
- [Функциональность](#функциональность)
- [Формат входных данных](#формат-входных-данных)
- [Технологический стек](#технологический-стек)
- [Архитектура](#архитектура)
- [Структура проекта](#структура-проекта)
- [Описание компонентов](#описание-компонентов)
- [Диаграммы классов](#диаграммы-классов)
- [Запуск приложения](#запуск-приложения)
- [Тестирование](#тестирование)
- [Полученные навыки](#полученные-навыки)

## О проекте

Умные часы регистрируют моменты засыпания и пробуждения, а также качество сна. Эти сведения сохраняются в текстовом журнале, где каждая строка представляет отдельную сессию сна.

Задача проекта — разработать расширяемое приложение, которое принимает путь к журналу, самостоятельно считывает данные, преобразует их в доменные объекты и последовательно выполняет набор аналитических функций.

Основной акцент сделан не только на корректности вычислений, но и на проектировании архитектуры: новые метрики должны добавляться без переписывания общего механизма их запуска и вывода.

### Основные требования

- Получение пути к файлу через аргументы командной строки.
- Хранение загруженных сессий в памяти и передача их аналитическим компонентам.
- Реализация семи независимых аналитических функций, каждая из которых возвращает одну метрику или хронотип.
- Весь консольный вывод сосредоточен в методе `main()`.
- Использование декларативного подхода: традиционные циклы `for`, `for-each`, `while` и `do-while` в основном коде запрещены; в тестах они допускаются.
- Возможность независимого тестирования аналитических функций и простого расширения их набора.

## Функциональность

| № | Аналитическая функция | Результат |
|:--:|---|---|
| 01 | Общее количество сессий сна | `Long` |
| 02 | Минимальная продолжительность сессии | `Long`, минуты |
| 03 | Максимальная продолжительность сессии | `Long`, минуты |
| 04 | Средняя продолжительность сессии | `Double`, минуты |
| 05 | Количество сессий плохого качества | `Long` |
| 06 | Количество бессонных ночей | `Long` |
| 07 | Преобладающий хронотип пользователя | `Chronotype` |

### Ночная аналитика

Ночь определяется как календарный интервал **с 00:00 включительно до 06:00 исключительно**. Ночь считается бессонной, если ни одна зарегистрированная сессия сна не пересекает этот интервал с положительной продолжительностью.

При вычислениях учитываются пропущенные календарные ночи, повторные засыпания, переходы через полночь, месяц и год. Дневной сон не исключает бессонную ночь. Несколько сессий, относящихся к одной ночи, объединяются для ночной аналитики.

Для определения хронотипа используются наиболее раннее засыпание и наиболее позднее пробуждение в рамках каждой ночи со сном.

| Хронотип | Засыпание | Пробуждение |
|---|---|---|
| `OWL` — сова | После 23:00 | После 09:00 |
| `LARK` — жаворонок | До 22:00 | До 07:00 |
| `PIGEON` — голубь | Все остальные сочетания | |

Оба условия для совы и жаворонка должны выполняться одновременно. Порог засыпания относится к предыдущему вечеру, поэтому корректно обрабатывается засыпание после полуночи. Итоговый хронотип определяется по количеству ночей каждой категории; при равенстве лидирующих категорий возвращается `PIGEON`.

<details>
<summary><strong>Дополнительные правила текущей реализации</strong></summary>

- Для подсчёта бессонных ночей используются только ночные интервалы, полностью входящие в период логирования — от начала первой сессии до окончания последней.
- При отсутствии ночного сна возвращается `PIGEON` как значение по умолчанию, а не как медицинское заключение.
- Средняя продолжительность выводится без дополнительного округления.
- Для многосуточных сессий учитываются все пересекаемые ночи; отдельная политика определения хронотипа в этом случае не предусмотрена.

</details>

## Формат входных данных

Журнал представляет собой текстовый файл в кодировке UTF-8. Каждая строка содержит три поля, разделённых точкой с запятой:

```text
дата и время засыпания;дата и время пробуждения;качество сна
```

| Параметр | Формат |
|---|---|
| Дата и время | `dd.MM.yy HH:mm` |
| Разделитель | `;` |
| Качество сна | `GOOD`, `NORMAL`, `BAD` |
| Порядок записей | Хронологический |
| Часовой пояс | Не используется (`LocalDateTime`) |

Двузначный год интерпретируется в диапазоне 2000–2099. Некорректные даты, неизвестные значения качества и сессии с неположительной продолжительностью отклоняются.

**Пример журнала:**

```text
01.10.25 22:15;02.10.25 08:00;GOOD
02.10.25 23:00;03.10.25 08:00;NORMAL
03.10.25 14:30;03.10.25 15:20;NORMAL
03.10.25 23:30;04.10.25 06:20;BAD
```

**Результат выполнения для этого примера:**

```text
Общее количество сессий сна: 4
Минимальная продолжительность сна (мин): 50
Максимальная продолжительность сна (мин): 585
Средняя продолжительность сна (мин): 396.25
Количество сессий плохого качества: 1
Количество бессонных ночей: 0
Хронотип пользователя: PIGEON
```

При ошибке чтения или некорректной записи приложение прекращает загрузку и выводит диагностическое сообщение. Для ошибочной записи указывается номер строки. При пустом журнале выводится отдельное сообщение без запуска аналитики.

## Технологический стек

| Технология | Категория | Применение в проекте |
|---|---|---|
| **Java 21** | Язык и JDK | Основная реализация, records, enums, generics, исключения |
| **Stream API** | Стандартная библиотека Java | Декларативная обработка, фильтрация, группировка и агрегация данных |
| **Java Time API** (`java.time`) | Стандартная библиотека Java | Даты, время, длительности и календарные интервалы |
| **Collections Framework** (`java.util`) | Стандартная библиотека Java | `List`, `Set`, `Map`, `TreeMap` |
| **Java NIO.2** (`java.nio.file`) | Стандартная библиотека Java | Работа с путями и чтение текстовых файлов |
| **JUnit Jupiter 5.12.2** | Тестовый фреймворк | Модульное и интеграционное тестирование |
| **IntelliJ IDEA** | IDE | Разработка, отладка и запуск тестов |
| **Git / GitHub** | Контроль версий | Ведение истории проекта и работа с ветками |
| **GitHub Actions** | CI | Конфигурация автопроверки при Pull Request |
| **Mermaid / UML** | Документация | Визуализация архитектуры и связей между классами |

Основное приложение написано на **Core Java**, без Spring и сторонних runtime-фреймворков. JUnit — фреймворк тестирования; Stream API, Time API и Collections Framework входят в стандартную библиотеку Java. В текущей конфигурации Maven и Gradle не используются, тестовые зависимости находятся в каталоге `lib/`.

## Архитектура

Приложение разделено на доменную модель, загрузку данных, аналитику и точку входа. Каждый компонент отвечает за собственную задачу, а аналитические функции используют единый контракт `SleepAnalysis<T>`.

```mermaid
flowchart TD
    A[Аргументы командной строки] --> B[SleepTrackerApp]
    B --> C[SleepLogLoader]
    C --> D[SleepingSessionParser]
    D --> E[Список SleepingSession]
    E --> F[SleepAnalysis]
    F --> G[Basic Analytics: 5 функций]
    F --> H[Night Analytics: 2 функции]
    H --> I[NightSleepAnalyzer]
    I --> H
    G --> J[SleepAnalysisResult]
    H --> J
    J --> K[Вывод результатов в main]
```

### Архитектурные решения

| Принцип / подход | Реализация |
|---|---|
| **SRP (Single Responsibility Principle)** | Парсинг, чтение файлов, вычисление метрик и вывод разделены между компонентами. |
| **OCP (Open/Closed Principle)** | Новые алгоритмы регистрируются в списке `ANALYSES`, не меняя общий конвейер выполнения. |
| **Strategy Pattern** | Каждая аналитическая функция представляет отдельную реализацию общего контракта. |
| **Dependency Injection** | Парсер и общий ночной анализатор передаются через конструкторы. |
| **Composition Root** | `SleepTrackerApp` создаёт и связывает компоненты приложения. |
| **DRY** | Общая логика обработки календарных ночей вынесена в `NightSleepAnalyzer`. |
| **Immutability** | Доменные данные представлены records, результаты загрузки — немодифицируемым списком. |
| **Separation of Concerns** | Аналитика не зависит от файлового и консольного ввода-вывода. |

### Расширяемость

Все аналитические классы реализуют функциональный интерфейс `SleepAnalysis<T>`, который расширяет `Function<List<SleepingSession>, SleepAnalysisResult<T>>`.

Благодаря generics один контракт поддерживает разные типы результатов. Коллекция `List<SleepAnalysis<?>>` объединяет все зарегистрированные алгоритмы, а `main()` запускает их единым конвейером:

```java
ANALYSES.stream()
        .map(analysis -> analysis.apply(sessions))
        .forEachOrdered(result -> System.out.printf(
                "%s: %s%n",
                result.description(),
                result.value()
        ));
```

Для добавления новой метрики достаточно реализовать `SleepAnalysis<T>` и зарегистрировать экземпляр нового класса в `createAnalyses()`. Изменять сам механизм выполнения и вывода не требуется.

## Структура проекта

Корневой пакет: `ru.yandex.practicum.sleeptracker`.

```text
java-sleep-tracker/
├── .github/workflows/                # Конфигурация CI
├── lib/                              # Библиотеки JUnit
├── src/
│   ├── main/
│   │   ├── java/ru/yandex/practicum/sleeptracker/
│   │   │   ├── SleepTrackerApp.java
│   │   │   ├── model/
│   │   │   │   ├── SleepingSession.java
│   │   │   │   ├── SleepQuality.java
│   │   │   │   └── Chronotype.java
│   │   │   ├── loader/
│   │   │   │   ├── SleepLogLoader.java
│   │   │   │   └── SleepingSessionParser.java
│   │   │   └── analysis/
│   │   │       ├── SleepAnalysis.java
│   │   │       ├── SleepAnalysisResult.java
│   │   │       ├── basic/
│   │   │       │   ├── SessionCountAnalysis.java
│   │   │       │   ├── MinDurationAnalysis.java
│   │   │       │   ├── MaxDurationAnalysis.java
│   │   │       │   ├── AverageDurationAnalysis.java
│   │   │       │   └── BadQualityCountAnalysis.java
│   │   │       └── night/
│   │   │           ├── NightSleep.java
│   │   │           ├── NightSleepAnalyzer.java
│   │   │           ├── SleeplessNightsAnalysis.java
│   │   │           └── ChronotypeAnalysis.java
│   │   └── resources/
│   │       └── sleep_log.txt
│   └── test/java/                    # Модульные и интеграционные тесты
└── README.md
```

## Описание компонентов

В основном коде проекта — **17 Java-компонентов**. Ниже приведено их назначение без детализации тестовых классов.

### Application

| Компонент | Назначение |
|---|---|
| [`SleepTrackerApp`](src/main/java/ru/yandex/practicum/sleeptracker/SleepTrackerApp.java) | Точка входа, создание зависимостей, регистрация аналитических функций, обработка ошибок загрузки и вывод результатов. |

### Domain Model — `model`

| Компонент | Тип | Назначение |
|---|---|---|
| [`SleepingSession`](src/main/java/ru/yandex/practicum/sleeptracker/model/SleepingSession.java) | Record | Неизменяемая сессия сна. Хранит начало, окончание и качество, проверяет доменные инварианты и вычисляет `Duration`. |
| [`SleepQuality`](src/main/java/ru/yandex/practicum/sleeptracker/model/SleepQuality.java) | Enum | Допустимые значения качества: `GOOD`, `NORMAL`, `BAD`. |
| [`Chronotype`](src/main/java/ru/yandex/practicum/sleeptracker/model/Chronotype.java) | Enum | Категории хронотипа: `OWL`, `LARK`, `PIGEON`. |

### Data Loading & Parsing — `loader`

| Компонент | Назначение |
|---|---|
| [`SleepingSessionParser`](src/main/java/ru/yandex/practicum/sleeptracker/loader/SleepingSessionParser.java) | Преобразует строку журнала в `SleepingSession`, строго проверяет формат даты и времени. |
| [`SleepLogLoader`](src/main/java/ru/yandex/practicum/sleeptracker/loader/SleepLogLoader.java) | Читает файл UTF-8, вызывает парсер, сохраняет порядок записей и возвращает немодифицируемый список. При ошибке сообщает номер строки. |

### Component Contracts — `analysis`

| Компонент | Тип | Назначение |
|---|---|---|
| [`SleepAnalysis<T>`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/SleepAnalysis.java) | Functional Interface | Общий контракт аналитики: принимает список сессий и возвращает результат одной метрики. |
| [`SleepAnalysisResult<T>`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/SleepAnalysisResult.java) | Generic Record | Объединяет текстовое описание метрики и типизированное значение; проверяет их корректность. |

### Basic Analytics — `analysis.basic`

| Компонент | Назначение |
|---|---|
| [`SessionCountAnalysis`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/basic/SessionCountAnalysis.java) | Подсчитывает все зарегистрированные сессии, включая дневные. |
| [`MinDurationAnalysis`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/basic/MinDurationAnalysis.java) | Находит минимальную продолжительность сессии в минутах. |
| [`MaxDurationAnalysis`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/basic/MaxDurationAnalysis.java) | Находит максимальную продолжительность сессии в минутах. |
| [`AverageDurationAnalysis`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/basic/AverageDurationAnalysis.java) | Вычисляет среднюю арифметическую продолжительность сессий в минутах. |
| [`BadQualityCountAnalysis`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/basic/BadQualityCountAnalysis.java) | Подсчитывает сессии качества `BAD` независимо от времени суток. |

### Night Analytics — `analysis.night`

| Компонент | Назначение |
|---|---|
| [`NightSleep`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/night/NightSleep.java) | Внутренний record календарной ночи, содержащий дату и внешние временные границы её сессий. Интервал может включать периоды бодрствования. |
| [`NightSleepAnalyzer`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/night/NightSleepAnalyzer.java) | Общий компонент: определяет пересечения с ночными интервалами, группирует сессии по датам и формирует список полностью наблюдаемых ночей. |
| [`SleeplessNightsAnalysis`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/night/SleeplessNightsAnalysis.java) | Сравнивает все полностью наблюдаемые ночи с ночами со сном и подсчитывает бессонные. |
| [`ChronotypeAnalysis`](src/main/java/ru/yandex/practicum/sleeptracker/analysis/night/ChronotypeAnalysis.java) | Классифицирует ночи по времени засыпания и пробуждения, подсчитывает категории и определяет итоговый хронотип. |

## Диаграммы классов

UML-диаграммы описывают доменную модель, контракты, зависимости загрузчика и аналитических компонентов. Они представлены в формате Mermaid и отображаются средствами GitHub.

### Общая диаграмма

```mermaid
classDiagram
    direction TB
    class SleepTrackerApp
    class SleepingSession {
        <<record>>
    }
    class SleepQuality {
        <<enumeration>>
    }
    class Chronotype {
        <<enumeration>>
    }
    class SleepAnalysis~T~ {
        <<interface>>
    }
    class SleepAnalysisResult~T~ {
        <<record>>
    }
    class NightSleep {
        <<record>>
    }
    class Function {
        <<interface>>
    }
    class SleepLogLoader
    class SleepingSessionParser
    class SessionCountAnalysis
    class MinDurationAnalysis
    class MaxDurationAnalysis
    class AverageDurationAnalysis
    class BadQualityCountAnalysis
    class SleeplessNightsAnalysis
    class ChronotypeAnalysis
    class NightSleepAnalyzer

    Function <|-- SleepAnalysis
    SleepTrackerApp --> SleepAnalysis : registers
    SleepTrackerApp ..> SleepLogLoader : creates
    SleepTrackerApp ..> SleepingSessionParser : creates
    SleepTrackerApp ..> NightSleepAnalyzer : creates
    SleepTrackerApp ..> SleepAnalysisResult : displays
    SleepLogLoader --> SleepingSessionParser : uses
    SleepLogLoader ..> SleepingSession : returns
    SleepingSessionParser ..> SleepingSession : creates
    SleepingSession --> SleepQuality
    SleepAnalysis ..> SleepingSession : accepts
    SleepAnalysis ..> SleepAnalysisResult : returns
    SleepAnalysis <|.. SessionCountAnalysis
    SleepAnalysis <|.. MinDurationAnalysis
    SleepAnalysis <|.. MaxDurationAnalysis
    SleepAnalysis <|.. AverageDurationAnalysis
    SleepAnalysis <|.. BadQualityCountAnalysis
    SleepAnalysis <|.. SleeplessNightsAnalysis
    SleepAnalysis <|.. ChronotypeAnalysis
    SleeplessNightsAnalysis --> NightSleepAnalyzer
    ChronotypeAnalysis --> NightSleepAnalyzer
    NightSleepAnalyzer ..> NightSleep : creates
    ChronotypeAnalysis ..> Chronotype : returns
```

### Детальные диаграммы по компонентам

`Function` — интерфейс стандартной библиотеки Java, а не собственный класс проекта. Обозначения UML: `+` — public, `-` — private, `~` — package-private, `$` — static. Тип `List<SleepAnalysis<?>>` на диаграммах сокращён до `List<SleepAnalysis>` для читаемости.

<details>
<summary><strong>Domain Model — доменная модель</strong></summary>

```mermaid
classDiagram
    direction TB

    namespace model {
        class SleepingSession {
            <<record>>
            -LocalDateTime startTime
            -LocalDateTime endTime
            -SleepQuality quality

            +SleepingSession(LocalDateTime startTime, LocalDateTime endTime, SleepQuality quality)
            +startTime() LocalDateTime
            +endTime() LocalDateTime
            +quality() SleepQuality
            +duration() Duration
        }

        class SleepQuality {
            <<enumeration>>
            GOOD
            NORMAL
            BAD
        }

        class Chronotype {
            <<enumeration>>
            OWL
            LARK
            PIGEON
        }
    }

    SleepingSession --> "1" SleepQuality : quality
```

</details>

<details>
<summary><strong>Component Contracts — контракты аналитики</strong></summary>

```mermaid
classDiagram
    direction TB

    class Function {
        <<interface>>
        +apply(T input) R
    }

    namespace analysis {
        class SleepAnalysis~T~ {
            <<interface>>
            +apply(List~SleepingSession~ sessions) SleepAnalysisResult~T~
        }

        class SleepAnalysisResult~T~ {
            <<record>>
            -String description
            -T value
            +SleepAnalysisResult(String description, T value)
            +description() String
            +value() T
        }
    }

    namespace model {
        class SleepingSession {
            <<record>>
            -LocalDateTime startTime
            -LocalDateTime endTime
            -SleepQuality quality
            +startTime() LocalDateTime
            +endTime() LocalDateTime
            +quality() SleepQuality
            +duration() Duration
        }

        class SleepQuality {
            <<enumeration>>
            GOOD
            NORMAL
            BAD
        }

        class Chronotype {
            <<enumeration>>
            OWL
            LARK
            PIGEON
        }
    }

    Function <|-- SleepAnalysis : extends
    SleepAnalysis ..> SleepingSession : accepts
    SleepAnalysis ..> SleepAnalysisResult : returns
    SleepingSession --> "1" SleepQuality : quality
```

</details>

<details>
<summary><strong>Data Loading & Parsing — загрузка и парсинг</strong></summary>

```mermaid
classDiagram
    direction TB

    namespace loader {
        class SleepLogLoader {
            -SleepingSessionParser parser
            +SleepLogLoader(SleepingSessionParser parser)
            +load(Path path) List~SleepingSession~
        }

        class SleepingSessionParser {
            -String DELIMITER$
            -DateTimeFormatter DATE_TIME_FORMATTER$
            +parse(String line) SleepingSession
        }
    }

    namespace model {
        class SleepingSession {
            <<record>>
            -LocalDateTime startTime
            -LocalDateTime endTime
            -SleepQuality quality
            +startTime() LocalDateTime
            +endTime() LocalDateTime
            +quality() SleepQuality
            +duration() Duration
        }

        class SleepQuality {
            <<enumeration>>
            GOOD
            NORMAL
            BAD
        }
    }

    SleepLogLoader --> "1" SleepingSessionParser : uses
    SleepLogLoader ..> SleepingSession : returns list
    SleepingSessionParser ..> SleepingSession : creates
    SleepingSessionParser ..> SleepQuality : converts
    SleepingSession --> "1" SleepQuality : quality
```

</details>

<details>
<summary><strong>Analytics Components — аналитические компоненты</strong></summary>

```mermaid
classDiagram
    direction TB

    class SleepAnalysis~T~ {
        <<interface>>
        +apply(List~SleepingSession~ sessions) SleepAnalysisResult~T~
    }

    namespace basic {
        class SessionCountAnalysis {
            +apply(sessions) SleepAnalysisResult~Long~
        }

        class MinDurationAnalysis {
            +apply(sessions) SleepAnalysisResult~Long~
        }

        class MaxDurationAnalysis {
            +apply(sessions) SleepAnalysisResult~Long~
        }

        class AverageDurationAnalysis {
            +apply(sessions) SleepAnalysisResult~Double~
        }

        class BadQualityCountAnalysis {
            +apply(sessions) SleepAnalysisResult~Long~
        }
    }

    namespace night {
        class SleeplessNightsAnalysis {
            -NightSleepAnalyzer nightSleepAnalyzer
            +SleeplessNightsAnalysis(NightSleepAnalyzer analyzer)
            +apply(sessions) SleepAnalysisResult~Long~
        }

        class ChronotypeAnalysis {
            -NightSleepAnalyzer nightSleepAnalyzer
            -LocalTime OWL_BEDTIME$
            -LocalTime OWL_WAKE_TIME$
            -LocalTime LARK_BEDTIME$
            -LocalTime LARK_WAKE_TIME$
            +ChronotypeAnalysis(NightSleepAnalyzer analyzer)
            +apply(sessions) SleepAnalysisResult~Chronotype~
            -classifyNight(NightSleep night) Chronotype
            -determineDominantChronotype(counts) Chronotype
        }

        class NightSleepAnalyzer {
            -LocalTime NIGHT_START$
            -LocalTime NIGHT_END$
            ~findNightSleeps(sessions) List~NightSleep~
            ~findCompleteNightDates(sessions) List~LocalDate~
            -overlapsNight(SleepingSession session, LocalDate date) boolean
        }

        class NightSleep {
            <<record>>
            -LocalDate date
            -LocalDateTime startTime
            -LocalDateTime endTime
            +date() LocalDate
            +startTime() LocalDateTime
            +endTime() LocalDateTime
        }
    }

    SleepAnalysis <|.. SessionCountAnalysis
    SleepAnalysis <|.. MinDurationAnalysis
    SleepAnalysis <|.. MaxDurationAnalysis
    SleepAnalysis <|.. AverageDurationAnalysis
    SleepAnalysis <|.. BadQualityCountAnalysis
    SleepAnalysis <|.. SleeplessNightsAnalysis
    SleepAnalysis <|.. ChronotypeAnalysis

    SleeplessNightsAnalysis --> "1" NightSleepAnalyzer : uses
    ChronotypeAnalysis --> "1" NightSleepAnalyzer : uses
    NightSleepAnalyzer ..> NightSleep : creates
    ChronotypeAnalysis ..> NightSleep : classifies
```

</details>

<details>
<summary><strong>Application — точка входа и зависимости</strong></summary>

```mermaid
classDiagram
    direction TB

    namespace root {
        class SleepTrackerApp {
            -List~SleepAnalysis~ ANALYSES$
            -SleepTrackerApp()
            +main(String[] args) void$
            -createAnalyses() List~SleepAnalysis~$
        }
    }

    namespace loader {
        class SleepLogLoader {
            -SleepingSessionParser parser
            +SleepLogLoader(SleepingSessionParser parser)
            +load(Path path) List~SleepingSession~
        }

        class SleepingSessionParser {
            -String DELIMITER$
            -DateTimeFormatter DATE_TIME_FORMATTER$
            +parse(String line) SleepingSession
        }
    }

    namespace analysis {
        class SleepAnalysis~T~ {
            <<interface>>
            +apply(List~SleepingSession~ sessions) SleepAnalysisResult~T~
        }

        class SleepAnalysisResult~T~ {
            <<record>>
            -String description
            -T value
            +description() String
            +value() T
        }

    }

    namespace night {
        class NightSleepAnalyzer {
            ~findNightSleeps(sessions) List~NightSleep~
            ~findCompleteNightDates(sessions) List~LocalDate~
        }
    }

    namespace model {
        class SleepingSession {
            <<record>>
            -LocalDateTime startTime
            -LocalDateTime endTime
            -SleepQuality quality
            +duration() Duration
        }
    }

    SleepTrackerApp --> "0..*" SleepAnalysis : ANALYSES
    SleepTrackerApp ..> SleepLogLoader : creates
    SleepTrackerApp ..> SleepingSessionParser : creates
    SleepTrackerApp ..> NightSleepAnalyzer : creates
    SleepTrackerApp ..> SleepAnalysisResult : displays
    SleepTrackerApp ..> SleepingSession : passes data

    SleepLogLoader --> "1" SleepingSessionParser : uses
    SleepLogLoader ..> SleepingSession : returns list
    SleepingSessionParser ..> SleepingSession : creates

    SleepAnalysis ..> SleepingSession : accepts
    SleepAnalysis ..> SleepAnalysisResult : returns
```

</details>

## Запуск приложения

### Требования

- JDK 21.
- IntelliJ IDEA или терминал с доступными командами `java` и `javac`.

### IntelliJ IDEA

1. Открыть репозиторий как Java-проект и выбрать JDK 21.
2. При необходимости отметить `src/main/java` как Sources Root, `src/main/resources` как Resources Root, а `src/test/java` как Test Sources Root.
3. Создать конфигурацию запуска типа Application (`Run → Edit Configurations`).
4. Указать параметры и запустить приложение.

| Параметр | Значение |
|---|---|
| Main class | `ru.yandex.practicum.sleeptracker.SleepTrackerApp` |
| Program arguments | `src/main/resources/sleep_log.txt` |
| Working directory | Корень проекта |

### Терминал (Linux / macOS)

Из корневой директории проекта:

```bash
mkdir -p out/main
find src/main/java -name '*.java' -print0 \
  | xargs -0 javac --release 21 -encoding UTF-8 -d out/main

java -cp out/main ru.yandex.practicum.sleeptracker.SleepTrackerApp \
  src/main/resources/sleep_log.txt
```

Вместо встроенного примера можно передать путь к любому журналу соответствующего формата. Путь с пробелами необходимо заключать в кавычки.

## Тестирование

В проекте используется JUnit Jupiter. Подготовлено **113 тестовых методов в 13 тестовых классах**, включая 8 интеграционных тестов приложения. Для базовых аналитических функций соблюдён обязательный минимум — не менее двух тестов на функцию.

Тесты проверяют вычисление метрик, календарные границы, доменные инварианты, ошибки парсинга и загрузки, а также полный сценарий от входного файла до консольного вывода. При работе с файлами применяется `@TempDir`, а при проверке приложения — перехват `System.out` и `System.err`.

Для запуска в IntelliJ IDEA необходимо выбрать `src/test/java` и выполнить **Run Tests**. Если зависимости не подключились автоматически, следует добавить JAR-файлы из `lib/` в библиотеки модуля для тестирования.

В репозитории также присутствует workflow GitHub Actions, вызывающий автопроверку Яндекс Практикума при создании или обновлении Pull Request. Количество тестов здесь обозначает их наличие в исходном коде, а не результат последнего запуска CI.

## Полученные навыки

В процессе работы над проектом были закреплены следующие практические навыки Java-разработки:

| Направление | Что отрабатывалось |
|---|---|
| **Функциональное программирование** | Лямбда-выражения, ссылки на методы, функциональные интерфейсы `Function`, `Predicate`, `Consumer`, замыкания и декларативный стиль. |
| **Stream API** | `map`, `flatMap`, `filter`, `collect`, `groupingBy`, `mapping`, `counting`, `mapToLong`, `forEachOrdered`, ленивые операции. |
| **Объектно-ориентированное программирование** | Инкапсуляция, абстракция, полиморфизм, реализация интерфейсов, композиция объектов и разделение ответственности. |
| **Generics и Wildcards** | Параметризация типов, generic records, единый контракт для разнородных результатов, `SleepAnalysis<?>`. |
| **Моделирование предметной области** | Records, enums, доменные инварианты и неизменяемость данных. |
| **Collections Framework** | Выбор структур данных по назначению: списки, множества, отображения и сортированная группировка. |
| **Java Time API** | `LocalDate`, `LocalDateTime`, `LocalTime`, `Duration`, `DateTimeFormatter`, строгий парсинг и обработка календарных переходов. |
| **Работа с файлами и исключениями** | `Path`, `Files`, UTF-8, валидация данных, multi-catch, цепочки исключений, диагностические сообщения. |
| **Проектирование архитектуры** | Применение SRP, OCP, Strategy, Dependency Injection, Composition Root, UML и проектирование расширяемых компонентов. |
| **Тестирование** | JUnit 5, Arrange–Act–Assert, Test Fixtures, позитивные и негативные сценарии, анализ граничных значений и интеграционное тестирование. |
| **Инженерный процесс** | Анализ требований, декомпозиция, поэтапная реализация, Code Review, Git, ветвление и знакомство с CI. |

---

Учебный проект Яндекс Практикума · Core Java · Sleep Tracker Analyzer
