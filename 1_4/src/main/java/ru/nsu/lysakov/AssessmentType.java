package ru.nsu.lysakov;

/** Виды контроля из учебного плана. */
public enum AssessmentType {
    /** Задание. */
    ASSIGNMENT,
    /** Контрольная работа. */
    TEST,
    /** Коллоквиум. */
    COLLOQUIUM,
    /** Экзамен. */
    EXAM,
    /** Дифференцированный зачёт с числовой оценкой. */
    GRADED_CREDIT,
    /** Обычный зачёт. */
    CREDIT,
    /** Защита отчёта по практике. */
    PRACTICE_REPORT,
    /** Защита выпускной квалификационной работы. */
    THESIS_DEFENSE;

    /**
     * Определяет, может ли оценка войти в расчёт диплома.
     *
     * @return true для экзамена, дифференцированного зачёта и отчёта по практике
     */
    public boolean countsForDiploma() {
        return this == EXAM || this == GRADED_CREDIT || this == PRACTICE_REPORT;
    }

    /**
     * Определяет, учитывается ли контроль при проверке результатов сессии.
     *
     * @return true для итоговых оценок и обычных зачётов
     */
    public boolean isSessionControl() {
        return countsForDiploma() || this == CREDIT;
    }

    /**
     * Определяет, обязателен ли контроль для завершения обучения.
     *
     * @return true для контролей сессии и защиты ВКР
     */
    public boolean isRequiredForGraduation() {
        return isSessionControl() || this == THESIS_DEFENSE;
    }
}
