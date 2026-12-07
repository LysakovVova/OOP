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

    boolean countsForDiploma() {
        return this == EXAM || this == GRADED_CREDIT || this == PRACTICE_REPORT;
    }

    boolean countsForScholarship() {
        return countsForDiploma() || this == CREDIT;
    }
}
