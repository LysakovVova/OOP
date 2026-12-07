package ru.nsu.lysakov;

import java.util.Objects;

/**
 * Отдельная работа или форма контроля в учебном плане.
 *
 * @param subject название дисциплины
 * @param semester семестр по плану
 * @param type вид контроля
 * @param name название работы, различающее контроли одного вида по дисциплине
 */
public record Assessment(String subject, int semester, AssessmentType type, String name) {
    static final int LAST_SEMESTER = 8;

    /** Проверяет данные учебного плана при создании записи. */
    public Assessment {
        Objects.requireNonNull(subject, "Укажите дисциплину");
        Objects.requireNonNull(type, "Укажите вид контроля");
        Objects.requireNonNull(name, "Укажите название контроля");
        if (semester < 1 || semester > LAST_SEMESTER) {
            throw new IllegalArgumentException("Семестр контроля должен быть от 1 до 8");
        }
    }
}
