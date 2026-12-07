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

    Grade(int points) {
        this.points = points;
    }

    int points() {
        return points;
    }

    boolean isNumeric() {
        return points > 0;
    }
}
