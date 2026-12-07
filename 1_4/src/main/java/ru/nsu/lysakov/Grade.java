package ru.nsu.lysakov;

/** Результат контроля по пятибалльной шкале или по системе зачёт / незачёт. */
public enum Grade {
    /** Неудовлетворительно. */
    UNSATISFACTORY(2),
    /** Удовлетворительно. */
    SATISFACTORY(3),
    /** Хорошо. */
    GOOD(4),
    /** Отлично. */
    EXCELLENT(5),
    /** Зачтено. */
    PASSED(0),
    /** Не зачтено. */
    FAILED(0);

    private final int points;

    private Grade(int points) {
        this.points = points;
    }

    /**
     * Возвращает числовое значение оценки.
     *
     * @return число баллов, либо ноль для результата обычного зачёта
     */
    public int points() {
        return points;
    }

    /**
     * Определяет, можно ли использовать результат в расчёте среднего балла.
     *
     * @return true для оценок от 2 до 5
     */
    public boolean isNumeric() {
        return points > 0;
    }

    /**
     * Проверяет, считается ли контроль сданным с этой оценкой.
     *
     * @return true для оценок от 3 до 5 и результата «зачтено»
     */
    public boolean isPassing() {
        return this != UNSATISFACTORY && this != FAILED;
    }
}
